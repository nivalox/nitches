package app.nitches.patches.all.misc.marker

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Universal patch with no compatibleWith, so it applies to any app.
 * It only adds a meta-data tag to the manifest. Use it to confirm the bundle loads,
 * patches an app and installs, before real patches exist.
 */
val nitchesMarkerPatch = patch(
    name = "Nitches marker",
    description = "Tags the app as patched with Nitches. Used to verify the install works.",
    default = true
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("meta-data") {
                setAttribute("android:name", "app.nitches.PATCHED")
                setAttribute("android:value", "true")
            }
        }
    }
}
