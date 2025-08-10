package com.devport.deploy

import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import javax.inject.Inject


abstract class DeployTarget @Inject constructor(val name: String) {

    @get:Input
    abstract val remotePath: Property<String>

    @get:Input
    abstract val remoteJarName: Property<String>
}
