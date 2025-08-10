plugins {
    `kotlin-dsl`
    id("com.gradle.plugin-publish") version "1.3.1"
}

group = "com.devport"
version = "0.1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.apache.sshd:sshd-core:2.15.0")
    implementation("org.apache.sshd:sshd-sftp:2.15.0")
}

kotlin {
    jvmToolchain(21)
}

gradlePlugin {
    plugins {
        create("ssh-deploy") {
            id = "com.devport.ssh-deploy"
            implementationClass = "com.devport.deploy.SshDeployPlugin"
            displayName = "SSH Deploy"
            description = "SSH-Based Deployment Plugin for Gradle Using Apache SSHD"
            website = "https://github.com/zinc-doiche/ssh-deploy"
            vcsUrl = "https://github.com/zinc-doiche/ssh-deploy.git"
            tags = listOf("ssh", "apache sshd", "deployment", "deploy")
        }
    }
}

