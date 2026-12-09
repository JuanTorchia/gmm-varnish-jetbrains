package net.gmmhub.vcl

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class VclProjectSettingsTest : BasePlatformTestCase() {
    private lateinit var projectSettings: VclProjectSettings

    override fun setUp() {
        super.setUp()
        projectSettings = VclProjectSettings.getInstance(project)
        projectSettings.version = null
    }

    fun `test uses the application version until the project sets one`() {
        assertEquals(VclSettings.getInstance().version, projectSettings.effectiveVersion())

        projectSettings.version = "varnish-4.1"
        assertEquals("varnish-4.1", projectSettings.effectiveVersion())
    }

    fun `test ignores unsupported versions`() {
        projectSettings.version = "varnish-3.0"
        assertNull(projectSettings.version)
        assertEquals(VclSettings.getInstance().version, projectSettings.effectiveVersion())
    }

    override fun tearDown() {
        try {
            projectSettings.version = null
        } finally {
            super.tearDown()
        }
    }
}
