plugins {
    // This plugin applies the correct loom variant based on the Minecraft version
    id("dev.kikugie.loom-back-compat")
}

// DO NOT set group = ...!
version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = sc.properties["mod.id"]

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

repositories {
    maven("https://maven.terraformersmc.com/releases") { name = "TerraformersMC" }
    // placeholder-api, a transitive dependency of newer Mod Menu versions
    maven("https://maven.nucleoid.xyz/") { name = "Nucleoid" }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Applies Mojang Mappings on obfuscated versions (no-op on 26.1+)
    loomx.applyMojangMappings()

    // Fetches only the required Fabric API modules (the aggregate fabric-api
    // artifact is a thin shim on older versions and does not launch in dev).
    fun fapi(vararg modules: String) {
        for (module in modules) {
            modImplementation(fabricApi.module(module, sc.properties["deps.fabric_api"]))
        }
    }

    fapi("fabric-lifecycle-events-v1")
    if (sc.current.parsed >= "26.1") {
        fapi("fabric-key-mapping-api-v1")
    } else {
        fapi("fabric-key-binding-api-v1")
    }
    if (sc.current.parsed >= "1.19.2") {
        fapi("fabric-command-api-v2")
    } else {
        fapi("fabric-command-api-v1")
    }

    // Use `mod{dependency type}` even on 26.1+ - loom-back-compat converts them.
    // ModMenu is optional at runtime: it is only used through the "modmenu" entrypoint,
    // and this mod works fine when Mod Menu is not installed.
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val props = buildMap {
            register("id", sc.properties["mod.id"])
            register("name", sc.properties["mod.name"])
            register("version", sc.properties["mod.version"])
            register("minecraft", sc.properties["mod.mc_compat"])
            register("loader", Regex("\\d+\\.\\d+").find(sc.properties["deps.fabric_loader"])!!.value)
            register("java", requiredJava.majorVersion)
            register("commandMod", if (sc.current.parsed >= "1.19.2") "fabric-command-api-v2" else "fabric-command-api-v1")
            register("keyMod", if (sc.current.parsed >= "26.1") "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1")
        }

        filesMatching("fabric.mod.json") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
    }

    // Includes the license file in the built mod
    withType<Jar> {
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from("../../LICENSE") { rename { "$it-$name" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", sc.properties["mod.version"])
        // loomx.mod(Sources)Jar returns the jar task for the applied loom variant
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}
