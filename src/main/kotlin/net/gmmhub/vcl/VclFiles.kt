package net.gmmhub.vcl

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.vfs.VirtualFile

internal object VclFiles {
    fun isVclConfig(file: VirtualFile): Boolean = !file.isDirectory && VclDetection.matchesByName(file.name)
    fun isSupportedDocument(file: VirtualFile): Boolean = isVclConfig(file)
    fun nameBasedFileTypeName(file: VirtualFile): String =
        FileTypeManager.getInstance().getFileTypeByFileName(file.nameSequence).name
}

internal const val TEXTMATE_FILE_TYPE = "textmate"
