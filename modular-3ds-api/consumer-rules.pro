# Modular 3DS Library - Consumer ProGuard Rules
# These rules are automatically applied to apps that use this library

# Keep all public API classes and interfaces
-keep public class io.hyperswitch.modular_3ds.** { *; }
-keep public interface io.hyperswitch.modular_3ds.** { *; }

# Keep provider factories and implementations
-keep class * implements io.hyperswitch.modular_3ds.provider.ProviderFactory { *; }
-keep class * implements io.hyperswitch.modular_3ds.provider.ThreeDSProvider { *; }

# Keep classes annotated with @Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep callback interfaces
-keep interface io.hyperswitch.modular_3ds.callbacks.** { *; }

# Keep data models (EMVCo compliance)
-keep class io.hyperswitch.modular_3ds.models.** { *; }

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep provider annotations
-keep @io.hyperswitch.modular_3ds.annotations.ThreeDSProvider class * { *; }

# Prevent obfuscation of provider detection
-keep class io.hyperswitch.modular_3ds.provider.ProviderRegistry { *; }
