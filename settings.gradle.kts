pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.canvasmc.io/repository/maven-public/")
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://oss.sonatype.org/content/groups/public/")
    }
}

rootProject.name = "ByteBuddyProject"

include(":agent")
