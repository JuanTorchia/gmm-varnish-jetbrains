package net.gmmhub.vcl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VclSettingsTest {
    @Test fun `publishes supported runtimes`() {
        assertEquals(listOf("varnish-4.0", "varnish-4.1", "varnish-7.7", "varnish-8.0", "varnish-9.0", "varnish-9.1", "vinyl-9.0", "vinyl-9.1"), VclSettings.SUPPORTED_VERSIONS.keys.toList())
        assertEquals("vinyl-9.0", VclSettings.DEFAULT_VERSION)
    }

    @Test fun `sends LSP settings`() {
        val settings = VclSettings()
        val configuration = settings.asLspConfiguration("varnish-4.1")
        assertEquals("varnish-4.1", configuration["target"])
        assertTrue(configuration.containsKey("upgradeChecks"))
    }
}
