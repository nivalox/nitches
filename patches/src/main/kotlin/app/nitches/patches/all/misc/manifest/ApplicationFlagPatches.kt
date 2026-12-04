package app.nitches.patches.all.misc.manifest

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/** Manifest-only patches that set one flag on the <application> element. */

val backupTogglePatch = patch(
    name = "Set app backup",
    description = "Sets android:allowBackup. Enabled by default, which lets the app be backed up and restored.",
    default = false
) {
    val allowBackup = booleanOption(
        key = "allowBackup",
        default = true,
        title = "Allow backup",
        description = "Turn off to disallow backups instead."
    )

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:allowBackup", allowBackup.value!!.toString())
        }
    }
}

val cleartextTrafficPatch = patch(
    name = "Set cleartext traffic",
    description = "Sets android:usesCleartextTraffic. Enabled by default, which allows plain HTTP. " +
        "A network security config in the app can still override this.",
    default = false
) {
    val allowCleartext = booleanOption(
        key = "allowCleartext",
        default = true,
        title = "Allow cleartext traffic",
        description = "Turn off to block plain HTTP instead."
    )

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:usesCleartextTraffic", allowCleartext.value!!.toString())
        }
    }
}

val largeHeapPatch = patch(
    name = "Request large heap",
    description = "Sets android:largeHeap so the app can use more memory. May help with out of memory crashes.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().setAttribute("android:largeHeap", "true")
        }
    }
}

val rtlSupportPatch = patch(
    name = "Set RTL support",
    description = "Sets android:supportsRtl. Enabled by default, which lets the layout mirror for right-to-left languages.",
    default = false
) {
    val supportsRtl = booleanOption(
        key = "supportsRtl",
        default = true,
        title = "Support RTL",
        description = "Turn off to force left-to-right layouts instead."
    )

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:supportsRtl", supportsRtl.value!!.toString())
        }
    }
}

val legacyStoragePatch = patch(
    name = "Request legacy storage",
    description = "Sets android:requestLegacyExternalStorage, which opts out of scoped storage " +
        "on Android 10. Has no effect on Android 11 and newer for apps targeting those versions.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:requestLegacyExternalStorage", "true")
        }
    }
}

val enableDebuggingPatch = patch(
    name = "Enable debugging",
    description = "Marks the app as debuggable so it can be inspected with developer tools. " +
        "Can slow the app down. Use on apps you are allowed to test.",
    default = false
) {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().setAttribute("android:debuggable", "true")
        }
    }
}
