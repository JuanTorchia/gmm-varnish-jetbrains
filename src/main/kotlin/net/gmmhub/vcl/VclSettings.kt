package net.gmmhub.vcl

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

@Service(Service.Level.APP)
@State(name = "VclSettings", storages = [Storage("vcl.xml")])
class VclSettings : SimplePersistentStateComponent<VclSettings.SettingsState>(SettingsState()) {
    class SettingsState : BaseState() {
        var version by string(DEFAULT_VERSION)
        var nodePath by string()
        var validationEnabled by property(true)
        var completionEnabled by property(true)
        var upgradeChecks by property(true)
    }
    var version: String
        get() = state.version?.takeIf { it in SUPPORTED_VERSIONS } ?: DEFAULT_VERSION
        set(value) { state.version = value }
    var nodePath: String
        get() = state.nodePath.orEmpty()
        set(value) { state.nodePath = value.trim().ifEmpty { null } }
    var validationEnabled: Boolean
        get() = state.validationEnabled
        set(value) { state.validationEnabled = value }
    var completionEnabled: Boolean
        get() = state.completionEnabled
        set(value) { state.completionEnabled = value }
    var upgradeChecks: Boolean
        get() = state.upgradeChecks
        set(value) { state.upgradeChecks = value }

    fun asLspConfiguration(version: String = this.version): Map<String, Any> = mapOf(
        "target" to version,
        "validate" to mapOf("enable" to validationEnabled),
        "completion" to mapOf("enable" to completionEnabled),
        "upgradeChecks" to upgradeChecks,
    )

    companion object {
        const val DEFAULT_VERSION = "vinyl-9.0"
        val SUPPORTED_VERSIONS: Map<String, String> = linkedMapOf(
            "varnish-4.0" to "Varnish VCL 4.0",
            "varnish-4.1" to "Varnish VCL 4.1",
            "varnish-7.7" to "Varnish Cache 7.7",
            "varnish-8.0" to "Varnish Cache 8.0",
            "varnish-9.0" to "Varnish Cache 9.0",
            "varnish-9.1" to "Varnish Cache 9.1",
            "vinyl-9.0" to "Vinyl Cache 9.0 (recommended)",
            "vinyl-9.1" to "Vinyl Cache 9.1",
        )
        fun getInstance(): VclSettings = service()
    }
}
