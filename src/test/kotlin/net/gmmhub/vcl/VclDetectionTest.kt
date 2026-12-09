package net.gmmhub.vcl

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VclDetectionTest {
    @Test fun `recognizes vcl files`() {
        assertTrue(VclDetection.matchesByName("default.vcl"))
        assertTrue(VclDetection.matchesByName("EDGE.VCL"))
        assertFalse(VclDetection.matchesByName("varnish.conf"))
    }

    @Test fun `recognizes VCL 4 headers`() {
        assertTrue(VclDetection.looksLikeVclConfig("vcl 4.1;\nsub vcl_recv {}"))
        assertTrue(VclDetection.looksLikeVclConfig("  vcl 4.0;"))
        assertFalse(VclDetection.looksLikeVclConfig("sub vcl_recv {}"))
    }
}
