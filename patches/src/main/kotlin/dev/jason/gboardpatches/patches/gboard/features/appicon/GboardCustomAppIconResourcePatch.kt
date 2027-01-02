package dev.jason.gboardpatches.patches.gboard.features.appicon

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.PublicXmlManager
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import java.io.File
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val CUSTOM_APP_ICON_MIPMAP_NAME = "ic_gboardsamsung_app"
internal const val CUSTOM_APP_ICON_MIPMAP_REF = "@mipmap/$CUSTOM_APP_ICON_MIPMAP_NAME"
internal const val CUSTOM_APP_ICON_ROUND_NAME = "${CUSTOM_APP_ICON_MIPMAP_NAME}_round"
internal const val CUSTOM_APP_ICON_ROUND_REF = "@mipmap/$CUSTOM_APP_ICON_ROUND_NAME"

// Source files keep the names of the icon pack; APK names are prefixed to avoid Gboard's own.
private const val PACK = "/gboard/appicon/gboarsung/res"
private val DENSITIES = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val LAYERS = listOf("background", "foreground", "monochrome")

/** Foreground and monochrome are inset so launcher masks do not cut the keys. */
private fun adaptiveIconXml() =
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
        "<adaptive-icon xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
        "    <background android:drawable=\"@drawable/ic_gboarsung_background\"/>\n" +
        "    <foreground android:drawable=\"@drawable/ic_gboarsung_foreground_inset\"/>\n" +
        "    <monochrome android:drawable=\"@drawable/ic_gboarsung_monochrome_inset\"/>\n" +
        "</adaptive-icon>\n"

private fun insetXml(layer: String) =
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
        "<inset xmlns:android=\"http://schemas.android.com/apk/res/android\"\n" +
        "    android:drawable=\"@drawable/ic_gboarsung_$layer\"\n" +
        "    android:inset=\"10%\"/>\n"

internal val gboardCustomAppIconResourcePatch = resourcePatch(
    description =
        "Replace Gboard's launcher icon with the G-Boarsung icon: adaptive on Android 12+, " +
            "fixed artwork on Android 11 and older.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyCustomAppIcon()
    }
}

context(context: ResourcePatchContext)
private fun applyCustomAppIcon() = with(context) {
    fun write(path: String, bytes: ByteArray) = writeResourceFile(this[path, false], bytes)

    val drawables = mutableListOf<String>()
    for (layer in LAYERS) {
        val name = "ic_gboarsung_$layer"
        write("res/drawable/$name.xml", loadBundledIconBytes("$PACK/drawable/ic_launcher_$layer.xml"))
        drawables += name
    }
    for (layer in listOf("foreground", "monochrome")) {
        val name = "ic_gboarsung_${layer}_inset"
        write("res/drawable/$name.xml", insetXml(layer).toByteArray(Charsets.UTF_8))
        drawables += name
    }

    val icons = listOf(
        CUSTOM_APP_ICON_MIPMAP_NAME to "ic_launcher",
        CUSTOM_APP_ICON_ROUND_NAME to "ic_launcher_round",
    )
    for ((target, source) in icons) {
        // Density PNGs serve Android 11 and older; the v31 XML wins from Android 12.
        for (density in DENSITIES) {
            write("res/mipmap-$density/$target.png", loadBundledIconBytes("$PACK/mipmap-$density/$source.png"))
        }
        write("res/mipmap-anydpi-v31/$target.xml", adaptiveIconXml().toByteArray(Charsets.UTF_8))
    }

    PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
        drawables.forEach { publicIds.createPublicId("drawable", it) }
        icons.forEach { (target, _) -> publicIds.createPublicId("mipmap", target) }
        document("AndroidManifest.xml").use { manifest ->
            applyCustomAppIconToManifest(manifest)
        }
    }
}

internal fun applyCustomAppIconToManifest(manifestDocument: Document) {
    val applications = manifestDocument.documentElement.childElements("application").toList()
    check(applications.size == 1) {
        "Expected exactly one application element, found ${applications.size}"
    }
    val application = applications.single()
    application.setAttributeNS(ANDROID_NS, "android:icon", CUSTOM_APP_ICON_MIPMAP_REF)
    application.setAttributeNS(ANDROID_NS, "android:roundIcon", CUSTOM_APP_ICON_ROUND_REF)

    for (tag in listOf("activity", "activity-alias")) {
        for (node in application.childElements(tag).toList()) {
            if (node.hasAndroidAttr("icon")) {
                node.setAttributeNS(ANDROID_NS, "android:icon", CUSTOM_APP_ICON_MIPMAP_REF)
            }
            if (node.hasAndroidAttr("roundIcon")) {
                node.setAttributeNS(ANDROID_NS, "android:roundIcon", CUSTOM_APP_ICON_ROUND_REF)
            }
        }
    }
}

internal fun loadBundledIconBytes(classpathLocation: String): ByteArray {
    val stream = GboardCustomAppIconResourceMarker::class.java.getResourceAsStream(classpathLocation)
        ?: error("Missing bundled G-Boarsung icon resource: $classpathLocation")
    return stream.use { it.readBytes() }
}

private fun writeResourceFile(target: File, bytes: ByteArray) {
    val parent = target.parentFile
    check(parent != null && (parent.isDirectory || parent.mkdirs())) {
        "Could not create resource directory for ${target.path}"
    }
    target.writeBytes(bytes)
}

private fun Element.hasAndroidAttr(localName: String): Boolean {
    if (hasAttributeNS(ANDROID_NS, localName)) return true
    return hasAttribute("android:$localName")
}

private object GboardCustomAppIconResourceMarker
