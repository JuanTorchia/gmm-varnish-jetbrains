package net.gmmhub.vcl

import java.nio.file.Path

/** Layout of the files that prepareSandbox copies next to the plugin jar. */
internal object VclPlugin {
    fun serverScript(pluginHome: Path): Path = pluginHome.resolve("language-server/server.js")

    fun textMateBundle(pluginHome: Path): Path = pluginHome.resolve("textmate/vcl")
}
