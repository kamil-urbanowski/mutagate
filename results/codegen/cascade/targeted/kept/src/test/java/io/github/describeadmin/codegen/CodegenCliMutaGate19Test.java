package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CodegenCliMutaGate19Test {

    @Test
    void testHelpUsageReturnsZero() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos);

        int exitCode = CodegenCli.run(new String[]{"-h"}, out);

        assertEquals(0, exitCode, "Help should exit with code 0");
    }
}
