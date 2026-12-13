package net.gmmhub.vcl

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.extensions.PluginAware
import com.intellij.openapi.extensions.PluginDescriptor
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspClientManager
import com.intellij.platform.lsp.api.LspIntegrationProvider
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor
import com.intellij.platform.lsp.api.customization.LspCustomization
import com.intellij.platform.lsp.api.customization.LspDiagnosticsCustomizer
import com.intellij.platform.lsp.api.customization.LspDiagnosticsSupport
import com.intellij.platform.lsp.api.customization.LspFormattingCustomizer
import com.intellij.platform.lsp.api.customization.LspFormattingSupport
import net.gmmhub.vcl.rating.RatingPrompt
import org.eclipse.lsp4j.ConfigurationItem
import org.eclipse.lsp4j.Diagnostic
import java.io.File
import java.nio.file.Path

class VclLspIntegrationProvider : LspIntegrationProvider, PluginAware {
    private lateinit var plugin: PluginDescriptor

    override fun setPluginDescriptor(pluginDescriptor: PluginDescriptor) {
        plugin = pluginDescriptor
    }

    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        clientStarter: LspIntegrationProvider.LspClientStarter,
    ) {
        if (!VclFiles.isSupportedDocument(file)) return
        when (val node = VclNode.resolve(VclSettings.getInstance().nodePath)) {
            is NodeLookup.Found -> {
                val serverScript = VclPlugin.serverScript(plugin.pluginPath)
                clientStarter.ensureClientStarted(VclLspClientDescriptor(project, node.executable, serverScript))
                RatingPrompt.getInstance().onSuccessfulUse(project)
            }
            is NodeLookup.ConfiguredPathInvalid -> notifyNodeUnavailable(
                project,
                "The configured Node.js executable <code>${node.path}</code> does not exist or is not executable.",
            )
            NodeLookup.NotOnPath -> notifyNodeUnavailable(
                project,
                "Node.js 22 or newer was not found on PATH. Install Node.js or set its path in the VCL settings.",
            )
        }
    }

    private fun notifyNodeUnavailable(project: Project, reason: String) {
        if (project.getUserData(NODE_WARNING_SHOWN) == true) return
        project.putUserData(NODE_WARNING_SHOWN, true)
        NotificationGroupManager.getInstance()
            .getNotificationGroup("VCL Language Support")
            .createNotification(
                "VCL language server unavailable",
                "$reason Validation, completion, hover, and navigation need it. Syntax highlighting still works.",
                NotificationType.WARNING,
            )
            .addAction(NotificationAction.createSimpleExpiring("Configure Node.js…") {
                ShowSettingsUtil.getInstance().showSettingsDialog(project, VclConfigurable::class.java)
            })
            .notify(project)
    }

    companion object {
        private val NODE_WARNING_SHOWN = Key.create<Boolean>("vcl.node.warning.shown")

        /** Lets a settings change report a still-missing Node.js again. */
        fun resetNodeWarnings() {
            ProjectManager.getInstance().openProjects.forEach { it.putUserData(NODE_WARNING_SHOWN, null) }
        }

        /** Restarts the server so it reads the settings again; files still open start it if it was not running. */
        fun restart(project: Project) {
            project.putUserData(NODE_WARNING_SHOWN, null)
            LspClientManager.getInstance(project).stopAndRestartClientsIfNeeded(VclLspIntegrationProvider::class.java)
        }
    }
}

private class VclLspClientDescriptor(
    project: Project,
    private val node: File,
    private val serverScript: Path,
) : ProjectWideLspClientDescriptor(project, "VCL") {

    override fun isSupportedFile(file: VirtualFile): Boolean = VclFiles.isSupportedDocument(file)

    override fun createCommandLine(): GeneralCommandLine =
        GeneralCommandLine(node.path, serverScript.toString(), "--stdio")

    override fun getLanguageId(file: VirtualFile): String = "vcl"

    override fun getWorkspaceConfiguration(item: ConfigurationItem): Any? =
        if (item.section == "vcl") {
            VclSettings.getInstance().asLspConfiguration(VclProjectSettings.getInstance(project).effectiveVersion())
        } else {
            null
        }

    override val lspCustomization: LspCustomization = object : LspCustomization() {
        // The default only formats through the server when it registers formatting dynamically and the IDE
        // has no formatter; this server declares it statically and TextMate files have the plain-text one.
        // The platform checks the server's formatting capability before asking.
        override val formattingCustomizer: LspFormattingCustomizer = object : LspFormattingSupport() {
            override fun shouldFormatThisFileExclusivelyByServer(
                file: VirtualFile,
                ideCanFormatThisFileItself: Boolean,
                serverExplicitlyWantsToFormatThisFile: Boolean,
            ): Boolean = VclFiles.isVclConfig(file)
        }

        override val diagnosticsCustomizer: LspDiagnosticsCustomizer = object : LspDiagnosticsSupport() {
            override fun getMessage(diagnostic: Diagnostic): String = VclMessages.forJetBrains(super.getMessage(diagnostic))

            override fun getTooltip(diagnostic: Diagnostic): String = VclMessages.forJetBrains(super.getTooltip(diagnostic))
        }
    }
}

/** Server messages name VS Code settings; point to the JetBrains settings page instead. */
internal object VclMessages { fun forJetBrains(message: String): String = message }
