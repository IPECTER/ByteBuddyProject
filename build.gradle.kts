import org.gradle.jvm.tasks.Jar

plugins {
    java
    id("io.freefair.lombok") version "8.14.2"
    id("com.gradleup.shadow") version "9.0.2"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.18"
}

val project_version: String by project
val project_group: String by project
val project_author: String by project
val minecraft_version: String by project
val plugin_main: String by project
val api_version: String by project
val paper_plugin: String by project

version = project_version
group = project_group

tasks.runServer {
    minecraftVersion(minecraft_version)
}

repositories {
    mavenCentral()
    maven("https://jitpack.io")

    maven {
        name = "SpigotMC"
        url = uri("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    }
    maven {
        name = "PaperMC"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven {
        name = "Sonatype"
        url = uri("https://oss.sonatype.org/content/groups/public/")
    }
}

dependencies {
    // Plugin API
    val plugin_api = if (paper_plugin.toBoolean()) {
        "io.papermc.paper:paper-api:${api_version}-R0.1-SNAPSHOT"
    } else {
        "org.spigotmc:spigot-api:${api_version}-R0.1-SNAPSHOT"
    }
    compileOnly(plugin_api)
    paperweight.paperDevBundle("1.21.4-R0.1-SNAPSHOT")

    // RSFramework
    compileOnly(fileTree("libs") { include("*.jar") })

    // Kyori Adventure
    compileOnly("net.kyori:adventure-platform-bukkit:4.4.1")
    compileOnly("net.kyori:adventure-text-minimessage:4.16.0")

    // Google/Apache
    compileOnly("com.google.code.gson:gson:2.13.1")
    compileOnly("com.google.guava:guava:33.4.8-jre")
    compileOnly("org.apache.commons:commons-lang3:3.18.0")

    // ByteBuddy
    implementation("net.bytebuddy:byte-buddy:1.17.6")
    implementation("net.bytebuddy:byte-buddy-agent:1.17.6")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.38")
    annotationProcessor("org.projectlombok:lombok:1.18.38")
}

tasks.jar {
    finalizedBy("shadowJar")
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveBaseName.set(rootProject.name)
    doLast {
        copy {
            from(archiveFile.get().asFile)
            into(file("$rootDir/builds"))
            System.out.println(rootDir)
        }
    }
}

tasks.processResources {
    val agentJar = project(":agent").tasks.named<Jar>("jar")
    dependsOn(agentJar)
    from(agentJar) {
        rename { "agent.jar" }
    }

    val props = mapOf(
        "version" to version,
        "name" to rootProject.name,
        "main" to plugin_main,
        "api_version" to api_version.substringBeforeLast("."),
        "author" to project_author
    )
    inputs.properties(props)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(props)
    }
}
