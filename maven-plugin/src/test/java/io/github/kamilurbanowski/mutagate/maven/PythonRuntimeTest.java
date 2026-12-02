package io.github.kamilurbanowski.mutagate.maven;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import org.apache.maven.plugin.MojoExecutionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PythonRuntimeTest {

    @Test
    void namesThePinnedBuildForEachSupportedMachine() throws Exception {
        assertEquals("aarch64-apple-darwin", PythonRuntime.platform("Mac OS X", "aarch64"));
        assertEquals("x86_64-apple-darwin", PythonRuntime.platform("Mac OS X", "x86_64"));
        assertEquals("x86_64-unknown-linux-gnu", PythonRuntime.platform("Linux", "amd64"));
        assertEquals("aarch64-unknown-linux-gnu", PythonRuntime.platform("Linux", "aarch64"));
    }

    @Test
    void refusesAMachineWithNoPinnedBuild() {
        assertThrows(MojoExecutionException.class, () -> PythonRuntime.platform("Windows 11", "amd64"));
        assertThrows(MojoExecutionException.class, () -> PythonRuntime.platform("Linux", "riscv64"));
    }

    @Test
    void everyPinnedBuildHasAFullChecksum() {
        assertEquals(4, PythonRuntime.SHA256.size());
        PythonRuntime.SHA256.values().forEach(sha -> assertTrue(sha.matches("[0-9a-f]{64}"), sha));
    }

    @Test
    void downloadsFromTheReleaseWithThePlusEscaped() {
        assertEquals("https://github.com/astral-sh/python-build-standalone/releases/download/20261124/"
                        + "cpython-3.12.16%2B20261124-aarch64-apple-darwin-install_only.tar.gz",
                PythonRuntime.url("aarch64-apple-darwin").toString());
    }

    @Test
    void acceptsOnlyThePinnedChecksum(@TempDir Path dir) throws Exception {
        Path archive = dir.resolve("a.tar.gz");
        Files.writeString(archive, "abc");
        // SHA-256 of "abc"
        PythonRuntime.verify(archive, "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
        assertThrows(MojoExecutionException.class, () -> PythonRuntime.verify(archive, "0".repeat(64)));
    }

    @Test
    void anyChangeToTheBundleChangesItsDigest() {
        Map<String, byte[]> bundle = new TreeMap<>(Map.of("a.py", bytes("x"), "b.py", bytes("y")));
        String before = PythonRuntime.digest(bundle);
        assertEquals(before, PythonRuntime.digest(new TreeMap<>(bundle)));
        bundle.put("b.py", bytes("z"));
        assertNotEquals(before, PythonRuntime.digest(bundle));
        // The same bytes split across files another way are another bundle.
        assertNotEquals(PythonRuntime.digest(new TreeMap<>(Map.of("a.py", bytes("xy")))),
                PythonRuntime.digest(new TreeMap<>(Map.of("a.py", bytes("x"), "b.py", bytes("y")))));
    }

    @Test
    void theBuildBundlesTheRepoPackageAndItsCommit() throws Exception {
        Map<String, byte[]> bundle = PythonRuntime.readBundle();
        assertTrue(bundle.containsKey("pyproject.toml"));
        assertTrue(bundle.containsKey("README.md"));
        assertTrue(bundle.containsKey("src/mutagate/cli.py"));
        assertTrue(bundle.containsKey("src/mutagate/providers/claude_code.py"));
        String commit = new String(bundle.get("src/mutagate/_commit.py"), StandardCharsets.UTF_8);
        assertTrue(commit.matches("COMMIT = \"[0-9a-f]{40}(-dirty)?\"\n"), commit);
        assertTrue(bundle.keySet().stream().noneMatch(name -> name.contains("__pycache__")));
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }
}
