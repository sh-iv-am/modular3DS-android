# Keep all classes in the Netcetera provider package
-keep class io.hyperswitch.modular_3ds.netcetera.** { *; }

# Keep Netcetera SDK classes (adjust package name based on actual Netcetera SDK)
-keep class io.hyperswitch.netcetra_3ds.** { *; }

# Keep classes with @Keep annotation
-keep @androidx.annotation.Keep class * { *; }

# Keep provider factory for reflection-based discovery
-keep class * implements io.hyperswitch.modular_3ds.provider.ProviderFactory { *; }

# Keep provider implementations
-keep class * implements io.hyperswitch.modular_3ds.provider.ThreeDSProvider { *; }
