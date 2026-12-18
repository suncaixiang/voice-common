package com.voice.common.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 文本整理。
 *
 * @author scx
 */
class TextsTest {
    @Test
    void cleanDropsBlankAndLineBreaks() {
        assertNull(Texts.clean(null));
        assertNull(Texts.clean(" \n\r "));
        assertEquals("敏感词", Texts.clean(" 敏\r\n感词 "));
        assertEquals("a b", Texts.clean(" a b "));
    }

    @Test
    void blankToNullStripsOrDropsEmpty() {
        assertNull(Texts.blankToNull(null));
        assertNull(Texts.blankToNull("  "));
        assertEquals("admin", Texts.blankToNull(" admin "));
    }

    @Test
    void likeDropsWildcardsAndEmptyResidue() {
        assertNull(Texts.like(null));
        assertNull(Texts.like("  "));
        assertNull(Texts.like("%"));
        assertNull(Texts.like(" _ "));
        assertEquals("admin", Texts.like(" %admin_ "));
    }
}
