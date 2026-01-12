plugins {
    java
}

tasks.jar {
    manifest.attributes(
        "Agent-Class" to "kr.rtustudio.bbp.agent.Installer",
        "Premain-Class" to "kr.rtustudio.bbp.agent.Installer",
        "Can-Redefine-Classes" to true,
        "Can-Retransform-Classes" to true
    )
}