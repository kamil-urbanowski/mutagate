package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

class CodegenCliMutaGate17Test {

    @Test
    void testHelpAndEmptyArgs() {
        // Test with empty arguments – should print usage and exit with code 1
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();
        try {
            int code = CodegenCli.run(new String[]{}, new PrintStream(emptyOut, true, StandardCharsets.UTF_8));
            Assertions.assertEquals(1, code, "Empty args should return exit code 1");
        } catch (Exception e) {
            Assertions.fail("Calling run with empty args threw an exception: " + e);
        }
        String emptyOutput = emptyOut.toString(StandardCharsets.UTF_8);
        Assertions.assertTrue(emptyOutput.contains("用法:"), "Usage text should be printed for empty args");

        // Test with help flag – should print usage and exit with code 0
        ByteArrayOutputStream helpOut = new ByteArrayOutputStream();
        try {
            int code = CodegenCli.run(new String[]{"-h"}, new PrintStream(helpOut, true, StandardCharsets.UTF_8));
            Assertions.assertEquals(0, code, "Help flag should return exit code 0");
        } catch (Exception e) {
            Assertions.fail("Calling run with help flag threw an exception: " + e);
        }
        String helpOutput = helpOut.toString(StandardCharsets.UTF_8);
        Assertions.assertTrue(helpOutput.contains("用法:"), "Usage text should be printed for help flag");
    }
}
