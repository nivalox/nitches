import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // Fails the build if patch code uses JDK APIs that do not exist on Android.
    alias(libs.plugins.animalsniffer)
}

group = "app.nitches"

patches {
    about {
        name = providers.gradleProperty("patchesName").getOrElse("Nitches")
        description = "Custom multi-app patches by Nivalos"
        source = "git@github.com:nivalox/nitches.git"
        author = "Nivalos"
        contact = "na"
        website = "https://github.com/nivalox/nitches"
        license = "GNU General Public License v3.0, with additional GPL section 7 requirements"
    }
}

// Resolve local composite build projects to jars for compilation, same as the runtime classpath.
// Otherwise D8 fails with "Classpath type already present".
configurations.compileClasspath {
    attributes {
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // Required due to smali, or build fails.
    implementation(libs.guava)

    implementation(libs.morphe.patches.library)

    // Android API stubs defined here.
    compileOnly(project(":patches:stub"))

    // Android API level 26 is the minimum API the patches are compiled for (see buildAndroid).
    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    sourceSets = listOf(project.sourceSets["main"])
}

tasks {
    // The check task already runs it, but buildAndroid does not depend on check.
    named("buildAndroid") {
        dependsOn("animalsnifferMain")
    }
}
