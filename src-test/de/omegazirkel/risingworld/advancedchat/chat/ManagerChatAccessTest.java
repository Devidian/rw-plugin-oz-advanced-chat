package de.omegazirkel.risingworld.advancedchat.chat;

import org.junit.Test;
import static org.junit.Assert.*;
import static de.omegazirkel.risingworld.advancedchat.chat.AdvancedChatService.webAccess;

public class ManagerChatAccessTest {
    private final ChatIdentity member = new ChatIdentity(7, "Ada", "", "und");

    @Test
    public void verifiedOfflineMemberNeedsOnlyManagerConsent() {
        var access = webAccess(member, id -> id == 7, false, false);
        assertNull(access.denial());
        assertTrue(access.canSend());
    }

    @Test
    public void membershipAndConsentAreRecheckedOnSend() {
        assertEquals("membership", webAccess(null, id -> true, false, false).denial());
        assertEquals("membership", webAccess(new ChatIdentity(0, "Ada", "", ""), id -> true, false, false).denial());
        assertTrue(webAccess(member, id -> true, false, false).canSend());
        var revoked = webAccess(member, id -> false, false, false);
        assertEquals("manager_consent", revoked.denial());
        assertFalse(revoked.canSend());
        assertFalse(webAccess(member, id -> false, true, true).canSend());
    }

    @Test
    public void managerOnlyDoesNotExposeGroupOrLanguage() {
        var profile = new ChatIdentity(7, "Ada", "Builders", "de");
        assertEquals(member, profile.forManager(false));
        assertEquals(profile, profile.forManager(true));
    }

    @Test
    public void liveRestrictionsStillApply() {
        assertFalse(webAccess(member, id -> true, true, false).canSend());
        assertTrue(webAccess(member, id -> true, true, true).canSend());
    }
}
