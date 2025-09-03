# Keep Trident provider classes
-keep class io.hyperswitch.modular_3ds.trident.** { *; }

# Keep Trident SDK classes
-keep class in.juspay.trident.** { *; }
-keep class in.juspay.hypersmshandler.** { *; }

# Keep provider factory for reflection
-keep class io.hyperswitch.modular_3ds.trident.TridentProviderFactory { *; }

# Keep provider implementation
-keep class io.hyperswitch.modular_3ds.trident.TridentThreeDSProvider { *; }
