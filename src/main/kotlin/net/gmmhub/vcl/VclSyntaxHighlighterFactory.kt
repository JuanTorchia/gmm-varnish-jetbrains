package net.gmmhub.vcl

import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.testFramework.LightVirtualFile
import org.jetbrains.plugins.textmate.language.syntax.highlighting.TextMateSyntaxHighlighterFactory

/**
 * Forces the bundled TextMate grammar for every .vcl file.
 */
class VclSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    private val textMate = TextMateSyntaxHighlighterFactory()

    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter =
        textMate.getSyntaxHighlighter(project, grammarFile(virtualFile))

    companion object {
        private val GRAMMAR_FILE = LightVirtualFile("default.vcl")

        internal fun grammarFile(file: VirtualFile?): VirtualFile? =
            if (file != null && VclFiles.isVclConfig(file)) GRAMMAR_FILE else file
    }
}
