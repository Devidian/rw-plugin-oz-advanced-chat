package de.omegazirkel.risingworld.advancedchat;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PluginSettingsTest {
    @Test
    public void normalizesOptionalHexChatColors() {
        assertEquals("", PluginSettings.normalizeChatColor(" "));
        assertEquals("#34ABEF", PluginSettings.normalizeChatColor(" 34abef "));
        assertEquals("#00AAFF", PluginSettings.normalizeChatColor("#0af"));
    }

    @Test
    public void rejectsInvalidColorsAndInjectedMarkup() {
        assertNull(PluginSettings.normalizeChatColor("#12345"));
        assertNull(PluginSettings.normalizeChatColor("#112233></color>"));
    }

    @Test
    public void validatesRoutingPrefixesBeforeSaving() {
        assertTrue(PluginSettings.validPrefix("§"));
        assertTrue(PluginSettings.validPrefix("$!"));
        assertFalse(PluginSettings.validPrefix("#%reset"));
        assertFalse(PluginSettings.validPrefix("# #"));
        assertFalse(PluginSettings.validPrefix("<b>"));
        assertFalse(PluginSettings.validPrefix("/"));
        assertFalse(PluginSettings.validPrefix(""));
    }
}
