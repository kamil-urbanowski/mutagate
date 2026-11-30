package io.github.describeadmin.codegen;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CodegenCliMutaGate1Test {

    @Test
    void testDisplayResolvedPath() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method display = CodegenCli.class.getDeclaredMethod("display", Path.class, Path.class);
        display.setAccessible(true);

        // Case 1: target is inside outDir – should return relative path
        Path outDir = Path.of("test", "out");
        Path insideTarget = outDir.resolve("c/d.txt");
        String insideResult = (String) display.invoke(null, outDir, insideTarget);
        assertEquals("c/d.txt", insideResult,
                "display should return relative path when target is under outDir");

        // Case 2: target is on a sibling directory – relativity starts with '../'
        Path otherTarget = Path.of("test", "other", "file.txt");
        String otherResult = (String) display.invoke(null, outDir, otherTarget);
        assertEquals(otherTarget.toString(),
                otherResult,
                "display should return the original path string when relative begins with '../'");
    }
}
