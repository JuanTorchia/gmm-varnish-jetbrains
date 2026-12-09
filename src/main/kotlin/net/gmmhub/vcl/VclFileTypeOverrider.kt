package net.gmmhub.vcl

import com.intellij.openapi.fileTypes.FileType
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.fileTypes.impl.FileTypeOverrider
import com.intellij.openapi.vfs.VirtualFile

class VclFileTypeOverrider : FileTypeOverrider {
    override fun getOverriddenFileType(file: VirtualFile): FileType? {
        if (!VclFiles.isVclConfig(file) || VclFiles.nameBasedFileTypeName(file) == TEXTMATE_FILE_TYPE) return null
        return FileTypeManager.getInstance().findFileTypeByName(TEXTMATE_FILE_TYPE)
    }
}
