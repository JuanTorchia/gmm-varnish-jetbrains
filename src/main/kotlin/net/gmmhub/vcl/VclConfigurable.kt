package net.gmmhub.vcl

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.BoundConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer

class VclConfigurable(private val project: Project) : BoundConfigurable("VCL Config") {
    private val settings = VclSettings.getInstance()
    private val projectSettings = VclProjectSettings.getInstance(project)

    override fun createPanel(): DialogPanel = panel {
        if (!project.isDefault) group("This Project") {
            row("Target runtime:") {
                comboBox(listOf(USE_DEFAULT) + VclSettings.SUPPORTED_VERSIONS.keys, textListCellRenderer {
                    if (it == USE_DEFAULT) "Same as all projects" else VclSettings.SUPPORTED_VERSIONS[it] ?: it
                }).bindItem({ projectSettings.version ?: USE_DEFAULT }, { projectSettings.version = it?.takeIf { value -> value != USE_DEFAULT } })
            }
        }
        group("All Projects") {
            row("Target runtime:") {
                comboBox(VclSettings.SUPPORTED_VERSIONS.keys, textListCellRenderer { VclSettings.SUPPORTED_VERSIONS[it] ?: it })
                    .bindItem({ settings.version }, { settings.version = it ?: VclSettings.DEFAULT_VERSION })
            }
            row("Node.js executable:") {
                textFieldWithBrowseButton(FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor().withTitle("Select Node.js Executable"))
                    .bindText(settings::nodePath).align(AlignX.FILL)
            }
            row { checkBox("Validate VCL files").bindSelected(settings::validationEnabled) }
            row { checkBox("Check Varnish Cache 9.x and Vinyl Cache 9.x upgrades").bindSelected(settings::upgradeChecks) }
            row { checkBox("Complete variables, VMOD functions, and return actions").bindSelected(settings::completionEnabled) }
        }
    }

    override fun apply() {
        super.apply()
        VclLspIntegrationProvider.resetNodeWarnings()
        ProjectManager.getInstance().openProjects.forEach(VclLspIntegrationProvider::restart)
    }

    companion object { private const val USE_DEFAULT = "" }
}
