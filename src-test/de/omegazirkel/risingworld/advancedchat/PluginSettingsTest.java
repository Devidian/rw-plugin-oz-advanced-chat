package de.omegazirkel.risingworld.advancedchat;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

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
}
