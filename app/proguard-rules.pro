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

# Lottie 依赖的 okio 引用了 javax.annotation.Nullable（仅编译期注解）
-dontwarn javax.annotation.**
