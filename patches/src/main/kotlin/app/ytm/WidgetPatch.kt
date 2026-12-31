package app.ytm

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml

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
        listOf("layout/ytw_widget.xml", "xml/ytw_widget_info.xml").forEach { path ->
            val target = resourceFile("res/$path", copy = false)
            target.parentFile.mkdirs()
            val source = object {}.javaClass.classLoader.getResourceAsStream("ytm/$path")!!
            source.use { target.writeBytes(it.readBytes()) }
        }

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
