package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the mutation on the {@code for} loop in {@link CodegenCli#run(String[], PrintStream)}.
 * The mutation changes the loop condition from {@code i < args.length}
 * to {@code i <= args.length}, which would cause an {@link ArrayIndexOutOfBoundsException}
 * when the command line contains more than one argument (i.e. a flag).
 *
 * This test passes with the current implementation because the loop works correctly
 * and does not throw. If the mutation were applied, the test would fail with an
 * exception.
 */
class CodegenCliMutaGate12Test {

    @Test
    void testDryRunWithNonexistentSpec() {
        // Prepare arguments: a nonexistent spec file and an option flag
        String[] args = new String[] {"nonexistent.yaml", "--dry-run"};

        // Capture the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(baos);

        // The run method should not throw an exception even though the spec file
        // does not exist; it should return exit code 1.
        int exitCode = assertDoesNotThrow(() -> CodegenCli.run(args, out));

        assertEquals(1, exitCode, "Expected exit code 1 for nonexistent spec file");
    }
}
