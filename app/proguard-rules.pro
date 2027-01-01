# Add project specific ProGuard rules here.
-keep class io.github.haperwu.modernqq.data.model.** { *; }

# Keep Compose runtime metadata for reflection-free runtime (safety).
-keepclassmembers class androidx.compose.runtime.** { *; }

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep navigation route classes (miuix nav saves them).
-keep class io.github.haperwu.modernqq.ui.navigation3.** { *; }

# LSPosed 通过 META-INF/xposed/java_init.list 按名字加载入口类，必须保留
-keep class io.github.haperwu.modernqq.xposed.** { *; }
-keep class io.github.libxposed.** { *; }
-dontwarn io.github.libxposed.**

# Zygisk payload 入口、JNI 桥与 LSPlant 回调方法由 native/反射按名字查找，必须保留
-keep class io.github.haperwu.modernqq.zygisk.** { *; }
-keep class io.github.haperwu.modernqq.hook.** { *; }

# 热更新插件：插件 dex 由未混淆的 xposed 包编译而来，运行时通过原始类名/方法名访问
# 下面这些 APK 内的类；它们被 R8 改名后插件会找不到符号，因此保留原名（不影响其他 UI 类的混淆）。
-keep class io.github.haperwu.modernqq.data.source.** { *; }
-keep class io.github.haperwu.modernqq.data.repository.** { *; }
-keep class io.github.haperwu.modernqq.AppEnvironment { *; }
-keep class io.github.haperwu.modernqq.sync.** { *; }
-keep class io.github.haperwu.modernqq.ui.ModernQQRootKt { *; }
-keep class io.github.haperwu.modernqq.ui.viewmodel.MainActivityViewModel { *; }
-keep class io.github.haperwu.modernqq.ui.component.ime.HostImeInsets { *; }
-keep class io.github.haperwu.modernqq.ModernQQApplication { *; }
-keep class io.github.haperwu.modernqq.R { *; }
-keep class io.github.haperwu.modernqq.R$* { *; }

# 插件里的 Kotlin 代码直接引用 Kotlin 标准库与 AndroidX 原始类名/方法名（插件不做 R8 重映射），
# 这些库类在 APK 内被混淆/裁剪后插件会 NoClassDefFoundError / NoSuchMethodError。
# 保留插件实际用到的库（以及它们被插件调用方法的签名类型）原名与原成员。
-keep class kotlin.** { *; }
-keep class androidx.activity.** { *; }
-keep class androidx.lifecycle.** { *; }
-keep class androidx.savedstate.** { *; }
-keep class androidx.navigationevent.** { *; }
-keep class androidx.compose.ui.platform.ComposeView { *; }
-keep class androidx.compose.runtime.Composer { *; }
-keep class androidx.compose.runtime.Composer$Companion { *; }
-keep class androidx.compose.runtime.ComposerKt { *; }
-keep class androidx.compose.runtime.RecomposeScopeImplKt { *; }
-keep class androidx.compose.runtime.ScopeUpdateScope { *; }
-keep class androidx.compose.runtime.internal.ComposableLambdaKt { *; }
-keep class androidx.compose.runtime.internal.ComposableLambda { *; }
-keep class androidx.core.app.ActivityOptionsCompat { *; }
-keep class androidx.core.content.FileProvider { *; }
-keep class androidx.core.view.WindowCompat { *; }
-keep class androidx.core.view.WindowInsetsControllerCompat { *; }

# Lottie 依赖的 okio 引用了 javax.annotation.Nullable（仅编译期注解）
-dontwarn javax.annotation.**
