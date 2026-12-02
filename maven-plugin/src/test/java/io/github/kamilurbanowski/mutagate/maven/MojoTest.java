package io.github.kamilurbanowski.mutagate.maven;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.maven.plugin.MojoExecutionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MojoTest {

    @TempDir
    Path project;

    @Test
    void baselineRunsOnThisProject() {
        BaselineMojo mojo = new BaselineMojo();
        mojo.basedir = project.toFile();
        assertEquals(List.of("baseline", "--repo", project.toFile().getAbsolutePath()), mojo.arguments());
    }

    @Test
    void runPassesOnlyTheOptionsGiven() throws Exception {
        RunMojo mojo = new RunMojo();
        mojo.basedir = project.toFile();
        mojo.target = "com.example.Pricing";
        assertEquals(List.of("run", "--repo", project.toFile().getAbsolutePath(), "--target", "com.example.Pricing"),
                mojo.arguments());
        assertFalse(mojo.needsLocalModel());
    }

    @Test
    void runPassesEveryOptionGiven() throws Exception {
        RunMojo mojo = new RunMojo();
        mojo.basedir = project.toFile();
        mojo.target = "com.example.Pricing";
        mojo.control = true;
        mojo.provider = "api";
        mojo.apiUrl = "http://127.0.0.1:8080";
        mojo.apiModel = "m";
        assertEquals(List.of("run", "--repo", project.toFile().getAbsolutePath(), "--target", "com.example.Pricing",
                "--control", "--provider", "api", "--api-url", "http://127.0.0.1:8080", "--api-model", "m"),
                mojo.arguments());
    }

    @Test
    void runWithoutATargetStopsBeforeAnyInstall() {
        RunMojo mojo = new RunMojo();
        mojo.basedir = project.toFile();
        assertThrows(MojoExecutionException.class, mojo::arguments);
    }

    @Test
    void onlyTheLocalModelAndTheCascadeNeedTheLocalRuntime() {
        RunMojo mojo = new RunMojo();
        for (String provider : List.of("local", "cascade")) {
            mojo.provider = provider;
            assertTrue(mojo.needsLocalModel(), provider);
        }
        for (String provider : List.of("claude-code", "api", "offline")) {
            mojo.provider = provider;
            assertFalse(mojo.needsLocalModel(), provider);
        }
    }

    @Test
    void summarizeNamesTheProjectByItsFolder() throws Exception {
        SummarizeMojo mojo = new SummarizeMojo();
        mojo.basedir = project.toFile();
        mojo.provider = "cascade";
        String name = project.toRealPath().getFileName().toString();
        assertEquals(List.of("summarize", name, "--provider", "cascade"), mojo.arguments());
    }

    @Test
    void mutagateUsesThisBuildsMavenAndJdk() {
        Map<String, String> env = new HashMap<>(Map.of("PATH", "/usr/bin", "PYTHONPATH", "/x", "PYTHONHOME", "/y"));
        MutaGateMojo.environment(env, "/jdk21", new File("/maven"));
        assertEquals("/jdk21", env.get("JAVA_HOME"));
        assertEquals("/maven/bin" + File.pathSeparator + "/usr/bin", env.get("PATH"));
        assertFalse(env.containsKey("PYTHONPATH"));
        assertFalse(env.containsKey("PYTHONHOME"));
    }
}
