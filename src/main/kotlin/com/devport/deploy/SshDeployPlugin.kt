package com.devport.deploy

import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.support.uppercaseFirstChar

class SshDeployPlugin: Plugin<Project> {

    override fun apply(project: Project) {
        val deployTargets = project.container(DeployTarget::class.java)

        project.extensions.add("deploy", deployTargets)

        project.afterEvaluate {
            val targets = extensions.getByType<NamedDomainObjectContainer<DeployTarget>>()

            if(targets.isEmpty()) {
                return@afterEvaluate
            }

            val deployAllTargetsTask = project.tasks.register("deployAll") {
                group = "deploy"
                description = "executes every deployment task of [${project.name}]."
            }

            targets.forEach { target ->
                val deployTask = registerTask(target)

                deployAllTargetsTask.get().dependsOn(deployTask)
            }
        }
    }

    private fun Project.registerTask(target: DeployTarget): TaskProvider<DeployTask> {
        val deployTaskName = "deploy${target.name.uppercaseFirstChar()}"

        return project.tasks.register<DeployTask>(deployTaskName) {
            group = "deploy"
            description = "Executes deploy task from '$name' to '${target.name}'"

            projectName.set(project.name)
            targetName.set(target.name)
            identities.set(project.identities())
            deploySpec.set(project.deploySpec(target))

            onlyIf {
                target.remotePath.isPresent && target.remoteJarName.isPresent
            }
        }
    }
}