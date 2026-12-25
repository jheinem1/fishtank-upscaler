plugins {
    `java-library`
    id("net.neoforged.moddev") version "2.0.147"
}

val modVersion = property("mod_version") as String
val lwjglVersion = property("lwjgl_version") as String
val common = "modules/common/src"
val commonParts = listOf("main", "shadercompat", "irisapi", "shared").map { "$common/$it" }
val nativeLibDir = file("modules/native/cpp/output/lib")
val nativeLibs = listOf("libSuperResolution+linux64+release.so", "libSuperResolutionFSR+linux64+release.so")

group = "io.homo.superresolution"
version = modVersion
base.archivesName = "fishtank-upscaler-neoforge-${property("minecraft_version")}"

java.toolchain.languageVersion = JavaLanguageVersion.of(21)

repositories {
    mavenCentral()
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

sourceSets {
    main {
        java.setSrcDirs(commonParts.map { "$it/java" } + "modules/neoforge/src/main/java")
        resources.setSrcDirs(commonParts.map { "$it/resources" } + "modules/neoforge/src/main/resources")
    }
    test {
        java.setSrcDirs(listOf("$common/test/java"))
        resources.setSrcDirs(listOf("$common/test/resources"))
    }
}

neoForge {
    version = property("neoforge_version") as String
    parchment {
        minecraftVersion = property("parchment_minecraft") as String
        mappingsVersion = property("parchment_mappings") as String
    }
    mods {
        create("super_resolution") { sourceSet(sourceSets.main.get()) }
    }
    runs {
        create("client") { client() }
    }
    addModdingDependenciesTo(sourceSets.test.get())
}

// The VMA classes and their Linux library have to be in one jar for NeoForge's module class loader.
val vma = configurations.detachedConfiguration(
    dependencies.create("org.lwjgl:lwjgl-vma:$lwjglVersion"),
    dependencies.create("org.lwjgl:lwjgl-vma:$lwjglVersion:natives-linux"),
).apply { isTransitive = false }
val mergedVma = tasks.register<Jar>("mergeVma") {
    archiveFileName = "lwjgl-vma-$lwjglVersion-merged.jar"
    destinationDirectory = layout.buildDirectory.dir("mergedVma")
    from(provider { vma.files.map(::zipTree) })
    manifest.attributes("Automatic-Module-Name" to "org.lwjgl.vma")
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

dependencies {
    compileOnly("maven.modrinth:iris:${property("iris_version")}")
    compileOnly("maven.modrinth:sodium:${property("sodium_version")}")

    implementation("org.lwjgl:lwjgl-vulkan:$lwjglVersion")
    jarJar("org.lwjgl:lwjgl-vulkan:$lwjglVersion")
    "additionalRuntimeClasspath"("org.lwjgl:lwjgl-vulkan:$lwjglVersion")
    val vmaFiles = files(mergedVma.flatMap { it.archiveFile })
    implementation(vmaFiles)
    jarJar(vmaFiles)
    "additionalRuntimeClasspath"(vmaFiles)

    testImplementation("junit:junit:4.13.2")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 21
}

tasks.processResources {
    inputs.property("version", modVersion)
    filesMatching("META-INF/neoforge.mods.toml") { expand("version" to modVersion) }
}

tasks.jar {
    // The native libraries are built separately; see docs/BUILDING.md. A jar without them cannot upscale.
    from(nativeLibDir) {
        include(nativeLibs)
        into("lib")
    }
    from("LICENSE") { into("licenses") }
    from("modules/native/LICENSE_NATIVE") { into("licenses") }
    from("modules/native/cpp/LICENSE-FFXSDK.txt") { into("licenses") }
    from("NOTICE.md")
    doFirst {
        val missing = nativeLibs.filterNot { nativeLibDir.resolve(it).isFile }
        check(missing.isEmpty()) { "Build the native libraries first (docs/BUILDING.md). Missing: $missing" }
    }
}

tasks.test {
    useJUnit()
    workingDir = projectDir
    // Without the loader's own resources: the tests register a stand-in for the platform service.
    classpath = sourceSets.test.get().output + sourceSets.main.get().output.classesDirs +
        files(commonParts.map { "$it/resources" }) + configurations.testRuntimeClasspath.get()
}
