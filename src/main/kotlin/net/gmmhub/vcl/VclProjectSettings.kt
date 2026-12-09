package net.gmmhub.vcl

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

/** Per-project VCL version, stored in `.idea/vcl.xml` like a VS Code workspace setting. */
@Service(Service.Level.PROJECT)
@State(name = "VclProjectSettings", storages = [Storage("vcl.xml")])
class VclProjectSettings : SimplePersistentStateComponent<VclProjectSettings.ProjectState>(ProjectState()) {

    class ProjectState : BaseState() {
        var version by string()
    }

    /** VCL version for this project; null means the application-wide version. */
    var version: String?
        get() = state.version?.takeIf { it in VclSettings.SUPPORTED_VERSIONS }
        set(value) {
            state.version = value?.takeIf { it in VclSettings.SUPPORTED_VERSIONS }
        }

    fun effectiveVersion(): String = version ?: VclSettings.getInstance().version

    companion object {
        fun getInstance(project: Project): VclProjectSettings = project.service()
    }
}
