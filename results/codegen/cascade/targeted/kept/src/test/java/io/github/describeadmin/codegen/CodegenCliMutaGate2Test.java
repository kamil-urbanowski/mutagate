package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class CodegenCliMutaGate2Test {

    @Test
    void display_withOutsideTargetReturnsAbsolutePath() throws Exception {
        // outDir is a subpath of the target's parent
        Path outDir = Path.of("a/b");
        Path target = Path.of("a/file.txt");  // starts with "../" relative to outDir

        Method method = CodegenCli.class.getDeclaredMethod("display", Path.class, Path.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, outDir, target);

        String expected = target.toString().replace('\\', '/');
        assertEquals(expected, result,
                "display should return the target's path when it's outside outDir");
    }
}
