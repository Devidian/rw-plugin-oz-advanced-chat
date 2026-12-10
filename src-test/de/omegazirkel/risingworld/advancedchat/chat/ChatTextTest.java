package de.omegazirkel.risingworld.advancedchat.chat;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ChatTextTest {
    @Test
    public void preservesUnicodeAndApprovedBalancedMarkup() {
        assertEquals("<b>Hello 👋</b>", ChatText.content("<b>Hello 👋</b>", true));
        assertEquals("Hello 👋", ChatText.content("<b>Hello 👋</b>", false));
        assertEquals("Hello", ChatText.content("<b>Hello</i>", true));
        assertEquals("‹sprite index=0›Hello", ChatText.content("<sprite index=0>Hello", true));
    }

    @Test
    public void rejectsOversizeEmptyAndControlInput() {
        assertNull(ChatText.content("x".repeat(401), true));
        assertNull(ChatText.content("<b></b>", true));
        assertNull(ChatText.content("Hello\nWorld", true));
        assertEquals("Ada", ChatText.identity("<b>Ada</b>"));
    }
}
