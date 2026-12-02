package io.github.kamilurbanowski.mutagate.maven;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * What every goal shares: installs MutaGate if needed, then runs one of its commands
 * on this project, from the data folder. The logic stays in the Python tool; a goal
 * only turns its parameters into the command's options. Design: docs/design/maven-plugin.md.
 */
abstract class MutaGateMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.basedir}", readonly = true, required = true)
    File basedir;

    /** MutaGate's own files for this project: corpus/ and results/, as in MutaGate's repo. */
    @Parameter(property = "mutagate.dataDir", defaultValue = "${project.basedir}/mutagate", required = true)
    File dataDir;

    /** Where the pinned Python and MutaGate are installed, shared by every project. */
    @Parameter(property = "mutagate.runtimeDir", defaultValue = "${user.home}/.mutagate/runtime", required = true)
    File runtimeDir;

    @Parameter(defaultValue = "${maven.home}", readonly = true)
    File mavenHome;

    /** The command and its options, after `mutagate`. */
    abstract List<String> arguments() throws MojoExecutionException;

    /** Whether the command needs the local model's runtime installed. */
    boolean needsLocalModel() {
        return false;
    }

    /** This project's name in corpus/ and results/: its folder's name, as the CLI takes it. */
    String repoName() throws MojoExecutionException {
        try {
            return basedir.toPath().toRealPath().getFileName().toString();
        } catch (IOException e) {
            throw new MojoExecutionException("could not resolve " + basedir + ": " + e, e);
        }
    }

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        List<String> arguments = arguments(); // a usage error stops before any install
        Path mutagate = new PythonRuntime(runtimeDir.toPath(), getLog()).mutagate(needsLocalModel());
        List<String> command = new ArrayList<>();
        command.add(mutagate.toString());
        command.addAll(arguments);
        int exit;
        try {
            Files.createDirectories(dataDir.toPath());
            ProcessBuilder builder = new ProcessBuilder(command).directory(dataDir).inheritIO();
            environment(builder.environment(), System.getProperty("java.home"), mavenHome);
            getLog().info("Running " + String.join(" ", command) + " in " + dataDir);
            Process process = builder.start();
            try {
                exit = process.waitFor();
            } catch (InterruptedException e) {
                process.destroy();
                Thread.currentThread().interrupt();
                throw new MojoExecutionException("interrupted", e);
            }
        } catch (IOException e) {
            throw new MojoExecutionException("could not run MutaGate: " + e, e);
        }
        if (exit != 0) {
            throw new MojoFailureException("MutaGate stopped with exit code " + exit + "; its message is above");
        }
    }

    /**
     * MutaGate starts `mvn` itself. Pointing it at this Maven and the JDK this build
     * runs on keeps every build of a run on one toolchain, and MutaGate's own JDK
     * check then checks the JDK this build uses.
     */
    static void environment(Map<String, String> env, String javaHome, File mavenHome) {
        env.put("JAVA_HOME", javaHome);
        if (mavenHome != null) {
            String path = env.get("PATH");
            String bin = new File(mavenHome, "bin").getPath();
            env.put("PATH", path == null || path.isEmpty() ? bin : bin + File.pathSeparator + path);
        }
        // The installed tool runs on its own Python only.
        env.remove("PYTHONPATH");
        env.remove("PYTHONHOME");
    }
}
