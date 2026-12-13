package net.gmmhub.vcl

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.ui.dsl.listCellRenderer.textListCellRenderer
import net.gmmhub.vcl.rating.RatingPrompt

abstract class VclProjectAction : DumbAwareAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }
}

class VclRestartServerAction : VclProjectAction() {
    override fun actionPerformed(e: AnActionEvent) {
        VclLspIntegrationProvider.restart(e.project ?: return)
    }
}

/** Sets this project's VCL version, like the VS Code status bar item and command. */
class VclSelectVersionAction : VclProjectAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val projectSettings = VclProjectSettings.getInstance(project)
        val current = projectSettings.effectiveVersion()
        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(VclSettings.SUPPORTED_VERSIONS.keys.toList())
            .setTitle("VCL Version for This Project")
            .setRenderer(textListCellRenderer { version ->
                val label = VclSettings.SUPPORTED_VERSIONS[version] ?: version
                if (version == current) "$label (active)" else label
            })
            .setSelectedValue(current, true)
            .setItemChosenCallback { version ->
                projectSettings.version = version
                VclLspIntegrationProvider.restart(project)
            }
            .createPopup()
            .showInBestPositionFor(e.dataContext)
    }
}

class VclGitHubLinksAction : DumbAwareAction() {
    private val links = linkedMapOf(
        "Star on GitHub" to RatingPrompt.REPO_URL,
        "Report an issue" to "${RatingPrompt.REPO_URL}/issues/new/choose",
        "Ask in Discussions" to "${RatingPrompt.REPO_URL}/discussions",
    )

    override fun getActionUpdateThread() = ActionUpdateThread.BGT

    override fun actionPerformed(e: AnActionEvent) {
        JBPopupFactory.getInstance()
            .createPopupChooserBuilder(links.keys.toList())
            .setTitle("VCL Config on GitHub")
            .setItemChosenCallback { BrowserUtil.browse(links.getValue(it)) }
            .createPopup()
            .showInBestPositionFor(e.dataContext)
    }
}
