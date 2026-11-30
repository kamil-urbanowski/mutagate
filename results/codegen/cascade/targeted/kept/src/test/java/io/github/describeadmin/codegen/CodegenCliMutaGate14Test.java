package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static java.time.Duration.ofMillis;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;

/**
 * Verify that the --frontend-out argument is parsed correctly and does not lead to
 * an infinite loop even when the spec file is missing. If the argument parsing
 * mistakenly decrements the index (as in the mutated code), the loop will not
 * terminate and the test will time out.
 */
class CodegenCliMutaGate14Test {

    @Test
    void testFrontendOutArgumentDoesNotCauseInfiniteLoop() throws IOException {
        // Capture the output but we don't care about its content for this test.
        PrintStream out = new PrintStream(new ByteArrayOutputStream());

        // Provide a non‑existent spec file and the --frontend-out option.
        String[] args = {"nonexistent.yaml", "--frontend-out", "foo"};

        assertTimeoutPreemptively(
                ofMillis(500),
                () -> {
                    int exitCode = CodegenCli.run(args, out);
                    // When the spec file does not exist, the normal (unmutated) code
                    // returns 1 after parsing the arguments correctly.
                    assertEquals(1, exitCode, "Expected exit code 1 for missing spec");
                });
    }
}
