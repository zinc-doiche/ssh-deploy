package com.devport.deploy

import org.gradle.api.Project
import java.io.File
import java.lang.System
import kotlin.text.toInt


fun sshDirectoryPath(): String {
    val userHome = System.getProperty("user.home")
    return "$userHome${File.separator}.ssh${File.separator}"
}


fun Project.identities() = Identities(
    property("user") as String,
    property("host") as String,
    (property("port") as String).toInt(),
    sshDirectoryPath() + property("key") as String,
)


fun Project.deploySpec(deployTarget: DeployTarget): DeploySpec {
    return deploySpec(deployTarget.remotePath.get(), deployTarget.remoteJarName.get())
}

fun Project.deploySpec(remotePath: String, remoteJarName: String): DeploySpec {
    val localJarName = "${project.name}-${project.version}-all.jar"
    val localJarPath = "${buildLibsPath()}$localJarName"

    return DeploySpec(
        localJarPath, "$remotePath/$remoteJarName"
    )
}

fun Project.buildLibsPath(): String {
    return "$projectDir${File.separator}build${File.separator}libs${File.separator}"
}