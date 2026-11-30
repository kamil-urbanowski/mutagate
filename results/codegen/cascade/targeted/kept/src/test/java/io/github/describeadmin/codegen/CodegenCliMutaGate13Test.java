package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.junit.jupiter.api.Test;

class CodegenCliMutaGate13Test {

    @Test
    void testOutOptionParsingDoesNotLoopInfinitely() throws IOException {
        // Create a temporary spec file; its content is irrelevant because the
        // argument list contains `-h` which causes an early return before loading.
        Path specFile = Files.createTempFile("spec", ".yaml");
        try (PrintStream dummyOut = new PrintStream(new ByteArrayOutputStream())) {
            String[] args = new String[]{specFile.toString(), "--out", "irrelevant", "-h"};
            // The run() method should finish quickly. If the mutation changes the
            // increment to --1, the loop would never terminate for this argument
            // list and the timeout would fail.
            assertTimeoutPreemptively(Duration.ofSeconds(1), () -> {
                int exitCode = CodegenCli.run(args, dummyOut);
                // exitCode is not important for the test, we just ensure it returns.
            });
        } finally {
            Files.deleteIfExists(specFile);
        }
    }
}
