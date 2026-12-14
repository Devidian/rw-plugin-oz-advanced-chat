package de.omegazirkel.risingworld.advancedchat.chat;

import org.junit.Test;
import de.omegazirkel.risingworld.advancedchat.PluginSettings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ChatChannelsTest {
    @Test
    public void intercomButtonHasALabelEvenWithoutAPersonalDefault() {
        assertEquals("Global Intercom", ChatChannelBar.intercomLabel(null));
        assertEquals("GI · Lobby", ChatChannelBar.intercomLabel("GI · Lobby"));
    }

    @Test
    public void channelHintsUseSendPrefixesAndConfiguredIndicators() {
        var settings = PluginSettings.getInstance();
        assertEquals("!text", ChatChannelBar.row(settings, "local", "Local").hint());
        assertEquals("$text", ChatChannelBar.row(settings, "faction", "Faction").hint());
        assertEquals("§text", ChatChannelBar.row(settings, "discord", "Discord").hint());
        assertEquals("##Kanal", ChatChannelBar.selectionHint(settings, "Kanal"));
        assertEquals("#text", ChatChannelBar.row(settings, "gi", "GI").hint());
        assertEquals(settings.discordOriginIndicator, ChatChannelBar.row(settings, "discord", "Discord").icon());
    }

    @Test
    public void routingProbesDoNotConsumeTheNextButtonSelection() {
        var channels = new ChatChannels(null, PluginSettings.getInstance(), null, null);
        channels.choose(null, "discord", false);
        channels.choose(null, "faction", false);
        assertEquals("faction", channels.selected(null));
        assertEquals("faction", channels.selected(null));
        channels.clearPending(null);
        org.junit.Assert.assertFalse(channels.hasPending(null));
    }

    @Test
    public void gameSenderUsesChatLanguageSettings() {
        var settings = PluginSettings.getInstance();
        var display = new InGameChat(settings);
        var sender = new ChatIdentity(1, "Ada", "", "de");
        boolean previous = settings.languagePrefix;
        try {
            settings.languagePrefix = true;
            assertEquals("[de] Ada", display.displayName(sender));
            settings.languagePrefix = false;
            assertEquals("Ada", display.displayName(sender));
        } finally {
            settings.languagePrefix = previous;
        }
    }

    @Test
    public void longestPrefixWinsAcrossLocalAndIntegratedChannels() {
        assertEquals("##", ChatChannels.longestPrefix("##channel hello", "!", "#", "##"));
        assertEquals("!", ChatChannels.longestPrefix("!hello", "!", "$", null));
        assertEquals("!!", ChatChannels.longestPrefix("!!hello", "!", "$", "!!"));
        assertEquals("§!", ChatChannels.longestPrefix("§!hello", "§!", "§"));
        assertNull(ChatChannels.longestPrefix("hello", "!", "$", "#"));
    }

    @Test
    public void stripsOnlyTheMatchedPrefixAndPreservesPayload() {
        assertEquals("## hello", ChatChannels.withoutPrefix("  ! ## hello", "!"));
        assertEquals("channel", ChatChannels.withoutPrefix("<color=#AABBCC>##</color> channel", "##"));
        assertEquals("<b>Hello</b>", ChatChannels.withoutPrefix("$ <b>Hello</b>", "$"));
        assertEquals("", ChatChannels.withoutPrefix("!", "!"));
    }

    @Test
    public void intercomSelectionRemembersSendChannel() {
        assertEquals("gi", ChatChannels.rememberedKey("gi-select"));
        assertEquals("gi", ChatChannels.rememberedKey("gi"));
        assertEquals("discord", ChatChannels.rememberedKey("discord"));
        assertEquals("faction", ChatChannels.rememberedKey("faction"));
    }
}
