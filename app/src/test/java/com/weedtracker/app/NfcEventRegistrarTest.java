package com.weedtracker.app;

import org.junit.Test;
import static org.junit.Assert.*;

public class NfcEventRegistrarTest {

    @Test
    public void testNormalizeUidNull() {
        assertNull(NfcEventRegistrar.normalizeUid(null));
    }

    @Test
    public void testNormalizeUidRemovesColons() {
        assertEquals("AABBCCDD", NfcEventRegistrar.normalizeUid("aa:bb:cc:dd"));
    }

    @Test
    public void testNormalizeUidRemovesDashes() {
        assertEquals("AABBCCDD", NfcEventRegistrar.normalizeUid("aa-bb-cc-dd"));
    }

    @Test
    public void testNormalizeUidRemovesSpaces() {
        assertEquals("AABBCCDD", NfcEventRegistrar.normalizeUid("aa bb cc dd"));
    }

    @Test
    public void testNormalizeUidMixedSeparators() {
        assertEquals("A1B2C3D4", NfcEventRegistrar.normalizeUid("a1:b2-c3 d4"));
    }

    @Test
    public void testNormalizeUidAlreadyClean() {
        assertEquals("AABBCCDD", NfcEventRegistrar.normalizeUid("AABBCCDD"));
    }

    @Test
    public void testNormalizeUidLowercase() {
        assertEquals("AABBCCDD", NfcEventRegistrar.normalizeUid("aabbccdd"));
    }

    @Test
    public void testNormalizeUidEmptyString() {
        assertEquals("", NfcEventRegistrar.normalizeUid(""));
    }
}