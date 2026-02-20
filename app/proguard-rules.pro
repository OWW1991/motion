# Add project specific ProGuard rules here.
-keep class com.google.api.** { *; }
-keep class com.google.apis.** { *; }
-keep class com.motion.planner.data.** { *; }
-dontwarn org.apache.http.**
-dontwarn com.google.api.client.extensions.android.**
