package app.nitches.patches.all.misc.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/** Manifest-only patches that change activity and feature declarations. */

val orientationUnlockerPatch = patch(
    name = "Unlock orientation",
    description = "Resets every activity that locks its orientation in the manifest so it follows the " +
        "device rotation. Apps that lock orientation in code are not affected.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("activity").forEach { activity ->
                if (activity.attribute("android:screenOrientation") != null) {
                    activity.setAttribute("android:screenOrientation", "unspecified")
                }
            }
        }
    }
}

val multiWindowPatch = patch(
    name = "Enable multi-window",
    description = "Sets resizeableActivity so the app can run in split screen and freeform windows. " +
        "The app may still look wrong when resized.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().setAttribute("android:resizeableActivity", "true")

            manifest.elements("activity").forEach { activity ->
                if (activity.attribute("android:resizeableActivity") != null) {
                    activity.setAttribute("android:resizeableActivity", "true")
                }
            }
        }
    }
}

val pictureInPicturePatch = patch(
    name = "Declare picture-in-picture support",
    description = "Sets supportsPictureInPicture on every activity. The app code still has to " +
        "enter picture-in-picture, so this only helps apps that already try to.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("activity").forEach { activity ->
                activity.setAttribute("android:supportsPictureInPicture", "true")
            }
        }
    }
}

val optionalHardwareFeaturesPatch = patch(
    name = "Make hardware features optional",
    description = "Sets required to false on every declared hardware feature, so the app can be " +
        "installed on devices that lack them (for example no camera or touchscreen). " +
        "The app may misbehave if it really needs the feature.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-feature").forEach { feature ->
                // OpenGL ES version entries use glEsVersion and have no required flag.
                if (feature.attribute("android:glEsVersion") == null) {
                    feature.setAttribute("android:required", "false")
                }
            }
        }
    }
}
