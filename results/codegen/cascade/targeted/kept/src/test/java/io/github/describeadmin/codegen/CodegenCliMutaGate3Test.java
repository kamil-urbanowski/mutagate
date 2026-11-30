package io.github.describeadmin.codegen;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

final class CodegenCliMutaGate3Test {

    @Test
    void displayReturnsFormattedTargetWhenRelativizeFails() throws Exception {
        // Arrange: choose two paths that belong to different FileSystem providers
        Path outDir = Paths.get("file://tmp");                  // standard FileSystem
        Path target = Paths.get(URI.create("jrt:/org/foo"));   // JRT file system – causes IllegalArgumentException

        // Use reflection to invoke the private static method
        Method displayMethod = CodegenCli.class.getDeclaredMethod(
                "display", Path.class, Path.class);
        displayMethod.setAccessible(true);
        String result = (String) displayMethod.invoke(null, outDir, target);

        // The catch block should return target.toString() with backslashes replaced by '/'
        String expected = target.toString().replace('\\', '/');
        assertEquals(expected, result,
                "display() should return the formatted target path when relativize throws");
    }
}
