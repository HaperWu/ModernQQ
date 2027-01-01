package io.github.haperwu.modernqq.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import io.github.haperwu.modernqq.xposed.UiHost

/**
 * 打开聊天气泡里的链接：
 * - 非 QQ 域名：优先用 **Chrome Custom Tabs**（和 Telegram 一样：页面在应用内打开，
 *   多任务里仍显示 QQ，右上角菜单有「在 Chrome 浏览器中打开 / 正在 Chrome 应用内运行」）；
 *   没有任何 Custom Tabs 提供者时退回系统 ACTION_VIEW。
 * - QQ/腾讯自家域名：交给 QQ 自己的 QQBrowserActivity。
 * - [forceExternal]=true 跳到外部浏览器（微信互通小程序卡片专用：模块容器里没有 lua
 *   运行时，中转页在 QQ 浏览器容器内只会显示「请到最新版 QQ 使用」降级页）。
 */
internal object ExternalLink {

    private const val TAG = "ModernQQ"

    private val qqDomains = listOf(
        "qq.com",
        "tencent.com",
        "tencent.cn",
        "url.cn",
        "qqurl.cn",
        "qapp.com",
        "qcloud.com",
        "gtimg.cn",
        "weixin.qq.com",
    )

    /** 常见的 Custom Tabs 提供者（默认浏览器不支持时按顺序尝试）。 */
    private val browserPackages = listOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
        "org.chromium.chrome",
        "com.brave.browser",
        "com.microsoft.emmx",
        "org.mozilla.firefox",
        "com.google.android.apps.chrome",
    )

    /**
     * 用完整版 QQ 打开链接（mqqapi forward/url schema，QQ 的 JumpActivity 外跳通道）。
     *
     * 微信互通小程序卡片（com.tencent.miniapp.lua）专用：模块内没有 lua 小程序运行时，
     * 中转页在宿主容器里只会显示「请到最新版QQ使用」；装了完整版 QQ 的设备把链接交给 QQ，
     * 用它的 runtime 正常拉起（QQ 未登录时会先进登录页，属预期）。
     * 返回 false 表示 QQ 未安装/无法处理，调用方回退外部浏览器。
     */
    fun openInQq(context: Context, url: String): Boolean {
        // 模块跑在 QQ 宿主本体里时，setPackage("com.tencent.mobileqq") 就是自己：
        // 再发 mqqapi://forward/url 只会回到宿主自己的 JumpActivity，卡片点了没反应。
        // 这种情况返回 false，交给调用方走 QQ 原生 JumpAction / JumpActivity。
        if (context.packageName == "com.tencent.mobileqq") return false
        val schema = "mqqapi://forward/url?url=${Uri.encode(url)}&src=${context.packageName}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(schema)).apply {
            setPackage("com.tencent.mobileqq")
            addCategory(Intent.CATEGORY_BROWSABLE)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            UiHost.expectExternalLaunch()
            context.startActivity(intent)
            Log.i(TAG, "opened in QQ: ${url.take(120)}")
            true
        }.getOrElse {
            Log.w(TAG, "open in QQ failed: ${it.javaClass.simpleName} ${it.message}")
            false
        }
    }

    fun open(context: Context, url: String, forceExternal: Boolean = false): Boolean {
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.lowercase().orEmpty()
        val isQqLink = !forceExternal && host.isNotEmpty() && qqDomains.any { domain ->
            host == domain || host.endsWith(".$domain")
        }
        if (isQqLink) {
            val internal = Intent().apply {
                setClassName(
                    context.packageName,
                    "com.tencent.mobileqq.activity.QQBrowserActivity",
                )
                putExtra("url", url)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val opened = runCatching { context.startActivity(internal) }
                .onFailure { Log.w(TAG, "open qq link in QQ failed: ${it.message}") }
                .isSuccess
            if (opened) return true
        }
        if (openCustomTab(context, uri)) return true
        return openWithSystemBrowser(context, uri)
    }

    /** 默认浏览器优先：系统里解析到的「默认浏览器」如果是 Custom Tabs 提供者就用它。 */
    private fun preferredProvider(context: Context): String? = runCatching {
        CustomTabsClient.getPackageName(context, null)
    }.getOrNull()

    private fun openCustomTab(context: Context, uri: Uri): Boolean {
        val candidates = buildList {
            preferredProvider(context)?.let(::add)
            addAll(browserPackages)
        }.distinct()
        for (pkg in candidates) {
            if (launchCustomTab(context, uri, pkg)) return true
        }
        // 没显式包名时也试一次（让系统按默认处理）。
        return launchCustomTab(context, uri, null)
    }

    private fun launchCustomTab(context: Context, uri: Uri, forcePackage: String?): Boolean {
        return runCatching {
            val customTabsIntent = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setUrlBarHidingEnabled(false)
                .build()
            if (forcePackage != null) {
                customTabsIntent.intent.setPackage(forcePackage)
            }
            // QQ 的 startActivityForResult 有「即将离开 QQ」外跳确认框，标记后由 hook 直接放行；
            // 不加 NEW_TASK，让 Custom Tab 和 QQ 处在同一个任务（多任务里显示 QQ）。
            UiHost.expectExternalLaunch()
            customTabsIntent.launchUrl(context, uri)
            Log.i(TAG, "opened custom tab via ${forcePackage ?: "system default"}")
            true
        }.getOrElse {
            Log.w(TAG, "custom tab failed (${forcePackage ?: "default"}): ${it.javaClass.simpleName} ${it.message}")
            false
        }
    }

    private fun openWithSystemBrowser(context: Context, uri: Uri): Boolean {
        val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }
        UiHost.expectExternalLaunch()
        return runCatching { context.startActivity(browserIntent) }
            .onFailure { Log.w(TAG, "open browser failed: ${it.message}") }
            .isSuccess
    }
}
