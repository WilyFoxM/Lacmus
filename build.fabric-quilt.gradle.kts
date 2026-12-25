plugins {
    id("net.fabricmc.fabric-loom")
}

// The metrics core is a plain Java project; its classes ship inside the mod jar.
evaluationDependsOn(":core")
val coreMain = project(":core").the<SourceSetContainer>()["main"]

fun prop(key: String): String = sc.properties.get<String>(key)

val modId = prop("mod.id")
// The Minecraft part of the version names the releases the jar covers, such as 26.1.x.
version = "${prop("mod.version")}+${prop("mod.mc_label")}"
group = prop("mod.group")
base.archivesName = "$modId-fabric-quilt"

// The other loaders' adapters and metadata are not part of this node.
sourceSets.main {
    java.exclude("ru/wilyfox/lacmus/neoforge/**", "ru/wilyfox/lacmus/forge/**")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    implementation("net.fabricmc:fabric-loader:${prop("deps.fabric_loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric_api")}")
    implementation(project(":core"))
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25
    options.encoding = "UTF-8"
}

loom {
    runConfigs.matching { it.name == "client" || it.name == "server" }.configureEach {
        // One run directory for every node; other run configurations keep their own.
        runDirectory = rootProject.file("run")
    }
}

// Optional local build additions, kept outside Git.
rootProject.file("local.fabric.gradle").takeIf { it.exists() }?.let { apply(from = it) }

tasks.processResources {
    val props =
        mapOf(
            "id" to modId,
            "name" to prop("mod.name"),
            "version" to version.toString(),
            "minecraft" to prop("mod.mc_compat"),
            "loader" to prop("deps.fabric_loader"),
        )
    inputs.properties(props)
    inputs.property("mixin_level", "JAVA_25")
    filesMatching("fabric.mod.json") { expand(props) }
    filesMatching("lacmus.mixins.json") { expand("mixin_level" to "JAVA_25") }
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "pack.mcmeta")
}

tasks.jar {
    from(coreMain.output)
    from(rootProject.file("LICENSE")) { rename { "${it}_$modId" } }
}

tasks.named<Jar>("sourcesJar") {
    from(coreMain.allSource)
    from(rootProject.file("LICENSE")) { rename { "${it}_$modId" } }
}

// The dedicated server ships separately. Share only the wire payload with the HUD.
val serverVersion = "${prop("server.version")}+${prop("mod.mc_label")}"
val server by sourceSets.creating {
    java.setSrcDirs(listOf(rootProject.file("src/server/java"), rootProject.file("src/main/java")))
    java.include("**/LacmusFabricServer.java", "**/ServerReportPayload.java")
    resources.setSrcDirs(listOf(rootProject.file("src/server/resources")))
    compileClasspath = sourceSets.main.get().compileClasspath
}

tasks.named<ProcessResources>(server.processResourcesTaskName) {
    val props = mapOf(
        "version" to serverVersion,
        "minecraft" to prop("server.mc_compat"),
        "loader" to prop("deps.fabric_loader"),
    )
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
    from(rootProject.file("src/main/resources")) { include("assets/lacmus/icon.png") }
}

val serverJar by tasks.registering(Jar::class) {
    archiveBaseName = "$modId-server-fabric"
    archiveVersion = serverVersion
    from(server.output)
    from(coreMain.output) { include("**/ServerReport.class", "**/ServerTickLog.class") }
    from(rootProject.file("LICENSE")) { rename { "${it}_$modId" } }
}

val serverSourcesJar by tasks.registering(Jar::class) {
    archiveBaseName = "$modId-server-fabric"
    archiveVersion = serverVersion
    archiveClassifier = "sources"
    from(server.allSource)
    from(coreMain.allSource) { include("**/ServerReport.java", "**/ServerTickLog.java") }
    from(rootProject.file("LICENSE")) { rename { "${it}_$modId" } }
}

tasks.assemble { dependsOn(serverJar, serverSourcesJar) }
