package com.devport.deploy

import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import javax.inject.Inject
import kotlin.io.path.Path

abstract class DeployTask @Inject constructor() : DefaultTask() {

    @get:Input
    abstract val projectName: Property<String>

    @get:Input
    abstract val targetName: Property<String>

    @get:Input
    abstract val identities: Property<Identities>

    @get:Input
    abstract val deploySpec: Property<DeploySpec>

    @TaskAction
    fun execute() {
        val ids = identities.get()
        val spec = deploySpec.get()

        connectToSsh(ids, logger) { session ->
            session.useSftp { sftp ->
                logger.lifecycle("🚀 [Deploy] '${projectName.get()}' -> '${targetName.get()}'")
                logger.lifecycle("   - Local: ${spec.localJarPath}")
                logger.lifecycle("   - Remote: ${spec.remoteJarPath}")

                sftp.put(Path(spec.localJarPath), spec.remoteJarPath)

                logger.lifecycle("✅ [Deploy] '${targetName.get()}' Finished.")
            }
        }
    }
}