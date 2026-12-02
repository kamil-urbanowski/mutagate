package com.ciaranmckenna.medical_event_tracker.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputSanitizerMutaGate2Test {

    @Test
    void isSafeInputDetectsEachDangerousPatternAndAcceptsBenignInput() {
        InputSanitizer sanitizer = new InputSanitizer();

        // null / empty / blank are safe
        assertTrue(sanitizer.isSafeInput(null));
        assertTrue(sanitizer.isSafeInput(""));
        assertTrue(sanitizer.isSafeInput("   \t\n "));

        // benign text, including plain HTML tag that is not matched by any checked pattern
        assertTrue(sanitizer.isSafeInput("Patient reports mild headache"));
        assertTrue(sanitizer.isSafeInput("<b>bold</b>"));
        assertTrue(sanitizer.isSafeInput("onload without equals"));

        // script tag, case-insensitive, multi-line
        assertFalse(sanitizer.isSafeInput("<script>alert(1)</script>"));
        assertFalse(sanitizer.isSafeInput("<SCRIPT type=\"x\">alert(1)</SCRIPT>"));
        assertFalse(sanitizer.isSafeInput("hi <script>\nalert(1)\n</script> there"));
        // unclosed script tag is not matched by script pattern
        assertTrue(sanitizer.isSafeInput("<script>alert(1)"));

        // protocols
        assertFalse(sanitizer.isSafeInput("javascript:alert(1)"));
        assertFalse(sanitizer.isSafeInput("JaVaScRiPt:alert(1)"));
        assertFalse(sanitizer.isSafeInput("vbscript:msgbox(1)"));
        assertFalse(sanitizer.isSafeInput("VBScript:msgbox(1)"));

        // event handlers
        assertFalse(sanitizer.isSafeInput("<body onload=foo()>"));
        assertFalse(sanitizer.isSafeInput("ONLOAD = x"));
        assertFalse(sanitizer.isSafeInput("<img src=x onerror=alert(1)>"));
        assertFalse(sanitizer.isSafeInput("OnError=1"));
        assertFalse(sanitizer.isSafeInput("<div onclick=doIt()>"));
        assertFalse(sanitizer.isSafeInput("OnClick = 1"));
    }
}
