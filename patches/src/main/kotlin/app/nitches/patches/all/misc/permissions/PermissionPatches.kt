package app.nitches.patches.all.misc.permissions

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Builds a universal patch that declares the given permissions in the manifest.
 * Permissions the app already declares are skipped.
 *
 * Declaring a permission does not make an app use it. Dangerous permissions
 * (camera, microphone, notifications, storage) must still be granted at runtime.
 */
private fun addPermissionsPatch(
    name: String,
    description: String,
    vararg permissions: String
) = patch(
    name = name,
    description = description,
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val declared = manifest.elements("uses-permission")
                .mapNotNull { it.attribute("android:name") }
                .toSet()

            permissions.filterNot { it in declared }.forEach { permission ->
                manifest.root.appendChild("uses-permission") {
                    setAttribute("android:name", permission)
                }
            }
        }
    }
}

val addOverlayPermissionPatch = addPermissionsPatch(
    "Add overlay permission",
    "Declares SYSTEM_ALERT_WINDOW so the app can be allowed to draw over other apps.",
    "android.permission.SYSTEM_ALERT_WINDOW"
)

val addInternetPermissionPatch = addPermissionsPatch(
    "Add internet permission",
    "Declares INTERNET and ACCESS_NETWORK_STATE.",
    "android.permission.INTERNET",
    "android.permission.ACCESS_NETWORK_STATE"
)

val addStoragePermissionsPatch = addPermissionsPatch(
    "Add storage permissions",
    "Declares the legacy and media read/write storage permissions. " +
        "On newer Android versions the user still has to grant them.",
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.READ_MEDIA_IMAGES",
    "android.permission.READ_MEDIA_VIDEO",
    "android.permission.READ_MEDIA_AUDIO"
)

val addAllFilesAccessPermissionPatch = addPermissionsPatch(
    "Add all files access permission",
    "Declares MANAGE_EXTERNAL_STORAGE so the app can be allowed to manage all files.",
    "android.permission.MANAGE_EXTERNAL_STORAGE"
)

val addNotificationPermissionPatch = addPermissionsPatch(
    "Add notification permission",
    "Declares POST_NOTIFICATIONS, needed to show notifications on Android 13 and newer.",
    "android.permission.POST_NOTIFICATIONS"
)

val addVibratePermissionPatch = addPermissionsPatch(
    "Add vibrate permission",
    "Declares VIBRATE.",
    "android.permission.VIBRATE"
)

val addCameraPermissionPatch = addPermissionsPatch(
    "Add camera permission",
    "Declares CAMERA.",
    "android.permission.CAMERA"
)

val addMicrophonePermissionPatch = addPermissionsPatch(
    "Add microphone permission",
    "Declares RECORD_AUDIO.",
    "android.permission.RECORD_AUDIO"
)

val addWakeLockPermissionPatch = addPermissionsPatch(
    "Add wake lock permission",
    "Declares WAKE_LOCK.",
    "android.permission.WAKE_LOCK"
)

val addInstallPackagesPermissionPatch = addPermissionsPatch(
    "Add install packages permission",
    "Declares REQUEST_INSTALL_PACKAGES so the app can be allowed to install APKs.",
    "android.permission.REQUEST_INSTALL_PACKAGES"
)
