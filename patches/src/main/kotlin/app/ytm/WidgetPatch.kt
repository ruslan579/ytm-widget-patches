package app.ytm

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private val YTM = Compatibility(
    name = "YouTube Music",
    packageName = "com.google.android.apps.youtube.music",
    targets = listOf(AppTarget(version = "9.40.51"))
)

@Suppress("unused")
val lyricsWidgetPatch = patch(
    name = "Lyrics widget",
    description = "Adds a home screen widget."
) {
    compatibleWith(YTM)

    execute {
        copyResources("ytm", ResourceGroup("layout", "ytw_widget.xml"))
        copyResources("ytm", ResourceGroup("xml", "ytw_widget_info.xml"))

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("receiver") {
                setAttribute("android:name", "android.appwidget.AppWidgetProvider")
                setAttribute("android:label", "YTM текст")
                setAttribute("android:exported", "true")
                appendChild("intent-filter") {
                    appendChild("action") {
                        setAttribute("android:name", "android.appwidget.action.APPWIDGET_UPDATE")
                    }
                }
                appendChild("meta-data") {
                    setAttribute("android:name", "android.appwidget.provider")
                    setAttribute("android:resource", "@xml/ytw_widget_info")
                }
            }
        }
    }
}
