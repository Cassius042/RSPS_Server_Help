package org.jetbrains.kotlin.gradle.plugin.statistics

import org.gradle.api.Project
import org.gradle.api.provider.Provider

/**
 * Workaround needed to support Gradle Isolated Projects executed via IntelliJ
 */
abstract class BuildFusService {

    companion object {

        internal val serviceName = "BuildFusService_NOOP"

        @Suppress("UNUSED_PARAMETER")
        fun registerIfAbsent(project: Project, pluginVersion: String): Provider<BuildFusService?> =
            project.provider { null }

    }

}
