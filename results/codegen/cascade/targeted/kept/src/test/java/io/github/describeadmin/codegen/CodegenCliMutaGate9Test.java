package io.github.describeadmin.codegen;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class CodegenCliMutaGate9Test {

    @Test
    void pkgPathTransformsDotsToSlashes() throws Exception {
        Method pkgPathMethod = CodegenCli.class.getDeclaredMethod("pkgPath", String.class);
        pkgPathMethod.setAccessible(true);

        String input = "com.example.project";
        String expected = "com/example/project";
        String actual = (String) pkgPathMethod.invoke(null, input);

        assertEquals(expected, actual,
                "pkgPath should replace '.' with '/'");
    }
}
