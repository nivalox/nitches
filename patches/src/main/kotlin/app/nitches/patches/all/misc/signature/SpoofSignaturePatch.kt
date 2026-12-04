package app.nitches.patches.all.misc.signature

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch as librarySpoofSignaturePatch

@Suppress("unused")
val spoofSignaturePatch = patch(
    name = "Spoof signature",
    description = "Spoofs the package signature of the original APK.",
    default = false
) {
    dependsOn(librarySpoofSignaturePatch)
}
