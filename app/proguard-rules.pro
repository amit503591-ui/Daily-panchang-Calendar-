# Surya Panchang R8 / ProGuard Configuration

# Preserve readable crash line numbers without leaking local file paths.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Android entry points, widgets, and broadcast receivers referenced by manifest XML.
-keep public class com.example.MainActivity { *; }
-keep public class com.example.widget.** extends android.appwidget.AppWidgetProvider { *; }
-keep public class com.example.notifications.** extends android.content.BroadcastReceiver { *; }

# Keep enum names/values used in DataStore preference serialization and JSON backups.
-keepclassmembers enum com.example.data.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.example.ui.theme.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# OkHttp / Okio optional platform warnings
-dontwarn javax.annotation.**
-dontwarn okhttp3.internal.platform.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**

# Preserve WebViewClient / WebChromeClient overrides cleanly
-keepclassmembers class * extends android.webkit.WebViewClient { *; }
-keepclassmembers class * extends android.webkit.WebChromeClient { *; }
