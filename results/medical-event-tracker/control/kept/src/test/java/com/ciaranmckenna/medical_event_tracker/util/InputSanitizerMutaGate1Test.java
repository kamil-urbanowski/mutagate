package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InputSanitizerMutaGate1Test {

    @Test
    void sanitizeTextRemovesDangerousContentAndNormalizesWhitespace() {
        InputSanitizer sanitizer = new InputSanitizer();

        // null / blank inputs are returned unchanged
        assertNull(sanitizer.sanitizeText(null));
        assertEquals("", sanitizer.sanitizeText(""));
        assertEquals("   ", sanitizer.sanitizeText("   "));

        // script tags and their content are removed
        assertEquals("Hello World", sanitizer.sanitizeText("Hello <script>alert(1)</script>World"));
        assertEquals("xy", sanitizer.sanitizeText("x<SCRIPT type='a'>\nfoo\n</SCRIPT>y"));

        // unclosed script tag: only the tag itself is stripped
        assertEquals("alert(1)", sanitizer.sanitizeText("<script>alert(1)"));

        // protocols, case-insensitive
        assertEquals("alert(1)", sanitizer.sanitizeText("javascript:alert(1)"));
        assertEquals("foo", sanitizer.sanitizeText("JaVaScRiPt:foo"));
        assertEquals("msgbox", sanitizer.sanitizeText("vbscript:msgbox"));
        assertEquals("msgbox", sanitizer.sanitizeText("VBScript:msgbox"));

        // event handlers
        assertEquals("a x", sanitizer.sanitizeText("a onload=x"));
        assertEquals("img bad", sanitizer.sanitizeText("img onerror=bad"));
        assertEquals("btn go", sanitizer.sanitizeText("btn onclick = go"));
        assertEquals("a x", sanitizer.sanitizeText("a ONLOAD=x"));

        // html tags are stripped, text content kept
        assertEquals("bold text", sanitizer.sanitizeText("<b>bold</b> text"));
        assertEquals("link", sanitizer.sanitizeText("<a href=\"x\">link</a>"));
        assertEquals("", sanitizer.sanitizeText("<img src=x onerror=alert(1)>"));

        // whitespace collapsed and trimmed
        assertEquals("a b", sanitizer.sanitizeText("  a \t\n  b  "));

        // plain text, quotes, ampersands and comparison operators are preserved
        assertEquals("Patient has 5 > 3 & fine", sanitizer.sanitizeText("Patient has 5 > 3 & fine"));
        assertEquals("It's \"ok\"", sanitizer.sanitizeText("It's \"ok\""));
    }
}
