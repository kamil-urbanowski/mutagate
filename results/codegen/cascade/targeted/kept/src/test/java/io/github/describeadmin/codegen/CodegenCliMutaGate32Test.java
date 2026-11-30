package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodegenCliMutaGate32Test {

    @Test
    void usageIsPrintedWhenArgsAreEmptyOrHelp() throws IOException {
        // case 1: no arguments – should return exit code 1 and print usage
        String[] emptyArgs = {};
        ByteArrayOutputStream emptyOut = new ByteArrayOutputStream();
        int exitEmpty = CodegenCli.run(emptyArgs, new PrintStream(emptyOut, true, StandardCharsets.UTF_8));
        String outContentEmpty = emptyOut.toString(StandardCharsets.UTF_8);
        assertEquals(1, exitEmpty);
        assertTrue(outContentEmpty.contains("describeadmin codegen"),
                "Expected usage to be printed for empty arguments");

        // case 2: help argument – should return exit code 0 and print usage
        String[] helpArgs = {"-h"};
        ByteArrayOutputStream helpOut = new ByteArrayOutputStream();
        int exitHelp = CodegenCli.run(helpArgs, new PrintStream(helpOut, true, StandardCharsets.UTF_8));
        String outContentHelp = helpOut.toString(StandardCharsets.UTF_8);
        assertEquals(0, exitHelp);
        assertTrue(outContentHelp.contains("describeadmin codegen"),
                "Expected usage to be printed for '-h' argument");
    }
}
