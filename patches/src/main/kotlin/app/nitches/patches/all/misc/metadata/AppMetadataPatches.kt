package app.nitches.patches.all.misc.metadata

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

/** Option value that means "leave this unchanged". */
private const val UNCHANGED = "Default"

val customAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the app name shown under the launcher icon.",
    default = false
) {
    val appName = stringOption(
        key = "appName",
        default = UNCHANGED,
        values = mapOf(UNCHANGED to UNCHANGED),
        title = "App name",
        description = "The new app name.",
        required = true
    ) {
        it!!.isNotBlank()
    }

    execute {
        val name = appName.value!!
        if (name == UNCHANGED) return@execute

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().setAttribute("android:label", name)

            // Launcher activities can carry their own label.
            manifest.elements("activity").forEach { activity ->
                if (activity.attribute("android:label") != null) {
                    activity.setAttribute("android:label", name)
                }
            }
        }
    }
}

val changeVersionInfoPatch = patch(
    name = "Change version info",
    description = "Changes the version name and version code declared in the manifest.",
    default = false
) {
    val versionName = stringOption(
        key = "versionName",
        default = UNCHANGED,
        values = mapOf(UNCHANGED to UNCHANGED),
        title = "Version name",
        description = "The new version name, for example 1.2.3."
    ) {
        it!!.isNotBlank()
    }

    val versionCode = stringOption(
        key = "versionCode",
        default = UNCHANGED,
        values = mapOf(UNCHANGED to UNCHANGED),
        title = "Version code",
        description = "The new version code, a whole number."
    ) {
        it == UNCHANGED || it!!.toIntOrNull() != null
    }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            if (versionName.value != UNCHANGED) {
                manifest.root.setAttribute("android:versionName", versionName.value!!)
            }
            if (versionCode.value != UNCHANGED) {
                manifest.root.setAttribute("android:versionCode", versionCode.value!!)
            }
        }
    }
}
