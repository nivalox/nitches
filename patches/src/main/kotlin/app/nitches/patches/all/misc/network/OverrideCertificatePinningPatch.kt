package app.nitches.patches.all.misc.network

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull
import java.io.File

private const val NETWORK_SECURITY_CONFIG_ATTRIBUTE_NAME = "android:networkSecurityConfig"

private val DEFAULT_NETWORK_SECURITY_CONFIG = """
    <?xml version="1.0" encoding="utf-8"?>
    <network-security-config>
        <base-config cleartextTrafficPermitted="true">
            <trust-anchors>
                <certificates src="system" />
                <certificates
                    src="user"
                    overridePins="true" />
            </trust-anchors>
        </base-config>
        <debug-overrides>
            <trust-anchors>
                <certificates src="system" />
                <certificates
                    src="user"
                    overridePins="true" />
            </trust-anchors>
        </debug-overrides>
    </network-security-config>
""".trimIndent() + "\n"

@Suppress("unused")
val overrideCertificatePinningPatch = patch(
    name = "Override certificate pinning",
    description = "Overrides certificate pinning, allowing to inspect traffic via a proxy.",
    default = false
) {
    execute {
        val resXmlDirectory = resourceFile("res/xml")
        var networkSecurityFileName = "network_security_config.xml"

        // Add android:networkSecurityConfig="@xml/network_security_config"
        // if the attribute does not exist.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            val config = application.attribute(NETWORK_SECURITY_CONFIG_ATTRIBUTE_NAME)

            if (config != null) {
                networkSecurityFileName = config.split("/")[1] + ".xml"
            } else {
                application.setAttribute(NETWORK_SECURITY_CONFIG_ATTRIBUTE_NAME, "@xml/network_security_config")
            }
        }

        val networkSecurityConfig = resourceXmlOrNull("res/xml/$networkSecurityFileName")
        if (networkSecurityConfig != null) {
            networkSecurityConfig.use { config ->
                arrayOf(
                    "base-config",
                    "debug-overrides"
                ).forEach { tagName ->
                    val configElement = config.elements(tagName).firstOrNull()
                        ?: config.elements("network-security-config").first().appendChild(tagName) {
                            if (tagName == "base-config") {
                                setAttribute("cleartextTrafficPermitted", "true")
                            }
                        }

                    configElement.children("trust-anchors").forEach { anchor ->
                        var injected = false
                        anchor.children("certificates").forEach { certificates ->
                            if (certificates.attribute("src") == "user") {
                                certificates.setAttribute("overridePins", "true")
                                injected = true
                            }
                        }
                        if (!injected) {
                            anchor.appendChild("certificates") {
                                setAttribute("src", "user")
                                setAttribute("overridePins", "true")
                            }
                        }
                    }
                }
            }
        } else {
            // The file does not exist, so create it.
            File(resXmlDirectory, networkSecurityFileName).writeText(DEFAULT_NETWORK_SECURITY_CONFIG)
        }
    }
}
