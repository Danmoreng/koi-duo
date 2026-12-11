plugins { id("com.android.application") }

// Desktop-only artwork tools. No Java bytecode or animation decoder ships in the dial.
val compileArtwork by tasks.registering(JavaCompile::class) {
    source(rootProject.file("artwork/src/main/java"))
    classpath = files()
    options.release.set(17)
    options.encoding = "UTF-8"
    destinationDirectory.set(layout.buildDirectory.dir("dial-tools"))
}

val dialRes = layout.buildDirectory.dir("generated/dial/res")
val dialPreviews = layout.buildDirectory.dir("dial-previews")
val generateArtwork by tasks.registering(JavaExec::class) {
    val template = file("src/main/dial/watchface.xml")
    inputs.dir(template.parentFile)
    outputs.dirs(dialRes, dialPreviews)
    classpath = files(compileArtwork.flatMap { it.destinationDirectory })
    mainClass.set("de.koipond.watch.DialArt")
    jvmArgs("-Djava.awt.headless=true", "-Xmx512m")
    args(dialRes.get().asFile, dialPreviews.get().asFile, template)
}

tasks.named("preBuild") { dependsOn(generateArtwork) }

tasks.register<JavaExec>("renderLoop") {
    group = "documentation"
    description = "Render a full 60-second digital watch face loop at 15 fps."
    val output = layout.buildDirectory.dir("loop")
    outputs.dir(output)
    classpath = files(compileArtwork.flatMap { it.destinationDirectory })
    mainClass.set("de.koipond.watch.DialArt")
    jvmArgs("-Djava.awt.headless=true", "-Xmx512m")
    args("--loop", output.get().asFile)
}

android {
    namespace = "de.koipond.dial"
    compileSdk = 36
    defaultConfig {
        applicationId = "de.koipond.dial"
        // Per-style complication slots were added in Watch Face Format 5.
        minSdk = 37
        targetSdk = 37
        versionCode = 8
        versionName = "1.6"
    }
    buildFeatures { buildConfig = false }
    sourceSets.getByName("main").res.directories.add(dialRes.get().asFile.absolutePath)
    // Drop AGP's generated R classes. Wear OS reads the resources directly by name.
    buildTypes.configureEach {
        isDebuggable = false
        isMinifyEnabled = true
        isShrinkResources = false
    }
}

// AGP 9 otherwise bundles the Kotlin runtime even for a resource-only module.
configurations.configureEach {
    exclude(group = "org.jetbrains.kotlin", module = "kotlin-stdlib")
}
