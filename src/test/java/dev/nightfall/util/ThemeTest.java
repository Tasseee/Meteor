package dev.nightfall.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ThemeTest {
    @Test
    void withAlphaReplacesExistingAlphaAndPreservesRgb() {
        assertEquals(0x7F123456, Theme.withAlpha(0xAA123456, 0x7F));
    }

    @Test
    void lerpClampsInterpolationAmount() {
        assertEquals(0x000000, Theme.lerp(0x000000, 0xFFFFFF, -1.0F));
        assertEquals(0xFFFFFF, Theme.lerp(0x000000, 0xFFFFFF, 2.0F));
    }

    @Test
    void lerpInterpolatesRgbChannels() {
        assertEquals(0x7F7F7F, Theme.lerp(0x000000, 0xFFFFFF, 0.5F));
    }
}
