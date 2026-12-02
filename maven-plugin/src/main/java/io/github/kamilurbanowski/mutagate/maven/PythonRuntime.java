package io.github.kamilurbanowski.mutagate.maven;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.logging.Log;

/**
 * The pinned Python and the MutaGate install the plugin runs, both kept under one
 * folder outside the project and made on first use. Design: docs/design/maven-plugin.md.
 */
final class PythonRuntime {

    // Pinned, like PIT and the JDK: a newer Python could change what MutaGate does.
    // CPython 3.12.16, python-build-standalone release 20261124, install_only builds;
    // checksums from that release's SHA256SUMS.
    static final String RELEASE = "20261124";
    static final String PYTHON = "3.12.16";
    static final Map<String, String> SHA256 = Map.of(
            "aarch64-apple-darwin", "431b99a9c2cdd37ad9b06e425be0e520d2dbce0552abe454257abef592fe3634",
            "x86_64-apple-darwin", "ccce24cfd3f56f62561d2c9480fcc567ca3a9bac68450cd73e11aeb631befa1f",
            "aarch64-unknown-linux-gnu", "2e6b3576f96d5b8861e4c265ea6db3d19eb24027bbd6c22f044544989444b20b",
            "x86_64-unknown-linux-gnu", "6774c7f49ee21c1723f7ac91961a5bf9f3ee3ae6e4d82ff58bd358958b546461");

    // Where the build puts the repo's Python package in the plugin (pom.xml, resources).
    static final String BUNDLE = "mutagate-python/";

    private static final String DONE = ".complete";
    private static final String LOCAL_DONE = ".local-complete";

    private final Path home;
    private final Log log;

    PythonRuntime(Path home, Log log) {
        this.home = home;
        this.log = log;
    }

    /** The `mutagate` command, installing Python and MutaGate first if needed. */
    Path mutagate(boolean localModel) throws MojoExecutionException {
        Map<String, byte[]> bundle = readBundle();
        // Keyed by the bundled code, not the plugin's version, so a rebuilt plugin
        // with changed code never runs an older install.
        Path venv = home.resolve("mutagate-" + digest(bundle).substring(0, 16));
        // One install at a time: in this JVM (parallel builds) and across Maven processes.
        synchronized (PythonRuntime.class) {
            try {
                Files.createDirectories(home);
                try (FileChannel channel = FileChannel.open(home.resolve(".lock"),
                                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                        FileLock ignored = channel.lock()) {
                    if (!Files.exists(venv.resolve(DONE))) {
                        install(python(), venv, bundle);
                    }
                    if (localModel && !Files.exists(venv.resolve(LOCAL_DONE))) {
                        log.info("Installing the local model's runtime into " + venv);
                        exec(List.of(venv.resolve("bin/python").toString(), "-m", "pip", "install",
                                "--quiet", "--disable-pip-version-check", venv.resolve("src") + "[local]"));
                        Files.createFile(venv.resolve(LOCAL_DONE));
                    }
                }
            } catch (IOException e) {
                throw new MojoExecutionException("could not install MutaGate in " + home + ": " + e, e);
            }
        }
        return venv.resolve("bin/mutagate");
    }

    /** The pinned Python's interpreter, downloaded and checked on first use. */
    private Path python() throws IOException, MojoExecutionException {
        String platform = platform(System.getProperty("os.name"), System.getProperty("os.arch"));
        Path dir = home.resolve("cpython-" + PYTHON + "+" + RELEASE + "-" + platform);
        Path interpreter = dir.resolve("python/bin/python3");
        if (Files.isExecutable(interpreter)) {
            return interpreter;
        }
        URI url = url(platform);
        log.info("Downloading Python " + PYTHON + " from " + url);
        Path tmp = Files.createTempDirectory(home, ".download-");
        try {
            Path archive = tmp.resolve(archiveName(platform));
            download(url, archive);
            verify(archive, SHA256.get(platform));
            exec(List.of("tar", "-xzf", archive.toString(), "-C", tmp.toString()));
            Files.delete(archive);
            // The install_only builds are relocatable, so the folder can be moved into place.
            Files.move(tmp, dir, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            deleteTree(tmp);
        }
        return interpreter;
    }

    /** A fresh virtual environment at `venv` holding the bundled MutaGate. */
    private void install(Path python, Path venv, Map<String, byte[]> bundle)
            throws IOException, MojoExecutionException {
        log.info("Installing MutaGate into " + venv);
        deleteTree(venv); // left by an install that stopped partway
        exec(List.of(python.toString(), "-m", "venv", venv.toString()));
        // The source stays beside the install: the local model's runtime is added from it later.
        Path src = venv.resolve("src");
        for (Map.Entry<String, byte[]> file : bundle.entrySet()) {
            Path target = src.resolve(file.getKey());
            Files.createDirectories(target.getParent());
            Files.write(target, file.getValue());
        }
        exec(List.of(venv.resolve("bin/python").toString(), "-m", "pip", "install",
                "--quiet", "--disable-pip-version-check", src.toString()));
        Files.createFile(venv.resolve(DONE));
    }

    // ------------------------------------------------------------------------
    // Pure parts, tested on their own
    // ------------------------------------------------------------------------

    /** python-build-standalone's name for this machine; only the pinned ones are allowed. */
    static String platform(String osName, String osArch) throws MojoExecutionException {
        String os = osName.toLowerCase(Locale.ROOT);
        String arch = osArch.toLowerCase(Locale.ROOT);
        String cpu = switch (arch) {
            case "aarch64", "arm64" -> "aarch64";
            case "amd64", "x86_64" -> "x86_64";
            default -> null;
        };
        String system = os.startsWith("mac") ? "apple-darwin" : os.equals("linux") ? "unknown-linux-gnu" : null;
        String platform = cpu + "-" + system;
        if (cpu == null || system == null || !SHA256.containsKey(platform)) {
            throw new MojoExecutionException("no pinned Python build for " + osName + " on " + osArch
                    + "; the plugin supports " + String.join(", ", new TreeMap<>(SHA256).keySet()));
        }
        return platform;
    }

    static String archiveName(String platform) {
        return "cpython-" + PYTHON + "+" + RELEASE + "-" + platform + "-install_only.tar.gz";
    }

    static URI url(String platform) {
        return URI.create("https://github.com/astral-sh/python-build-standalone/releases/download/"
                + RELEASE + "/" + archiveName(platform).replace("+", "%2B"));
    }

    /** Refuses a download whose SHA-256 is not the pinned one. */
    static void verify(Path archive, String expected) throws IOException, MojoExecutionException {
        MessageDigest sha = sha256();
        try (InputStream in = Files.newInputStream(archive)) {
            byte[] buffer = new byte[1 << 16];
            for (int n; (n = in.read(buffer)) > 0; ) {
                sha.update(buffer, 0, n);
            }
        }
        String actual = HexFormat.of().formatHex(sha.digest());
        if (!actual.equals(expected)) {
            throw new MojoExecutionException("downloaded " + archive.getFileName() + " has SHA-256 "
                    + actual + ", not the pinned " + expected + "; nothing was installed");
        }
    }

    /** One digest of every bundled file's path and bytes. */
    static String digest(Map<String, byte[]> bundle) {
        MessageDigest sha = sha256();
        for (Map.Entry<String, byte[]> file : bundle.entrySet()) { // sorted: a TreeMap
            sha.update(file.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            sha.update((byte) 0);
            sha.update(Long.toString(file.getValue().length).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            sha.update((byte) 0);
            sha.update(file.getValue());
        }
        return HexFormat.of().formatHex(sha.digest());
    }

    /** The bundled Python package, path (below BUNDLE) to bytes, from the plugin's jar or classes. */
    static Map<String, byte[]> readBundle() throws MojoExecutionException {
        Map<String, byte[]> files = new TreeMap<>();
        try {
            Path location = Path.of(PythonRuntime.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isDirectory(location)) { // the build's classes folder, in the plugin's own tests
                Path root = location.resolve(BUNDLE);
                try (Stream<Path> walk = Files.walk(root)) {
                    for (Path p : (Iterable<Path>) walk.filter(Files::isRegularFile)::iterator) {
                        files.put(root.relativize(p).toString().replace('\\', '/'), Files.readAllBytes(p));
                    }
                }
            } else {
                try (JarFile jar = new JarFile(location.toFile())) {
                    for (JarEntry entry : (Iterable<JarEntry>) jar.stream()::iterator) {
                        if (!entry.isDirectory() && entry.getName().startsWith(BUNDLE)) {
                            try (InputStream in = jar.getInputStream(entry)) {
                                files.put(entry.getName().substring(BUNDLE.length()), in.readAllBytes());
                            }
                        }
                    }
                }
            }
        } catch (IOException | URISyntaxException e) {
            throw new MojoExecutionException("could not read the bundled MutaGate: " + e, e);
        }
        if (!files.containsKey("pyproject.toml") || !files.containsKey("src/mutagate/cli.py")) {
            throw new MojoExecutionException("the plugin holds no bundled MutaGate; rebuild it from the repo");
        }
        return files;
    }

    // ------------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------------

    private static void download(URI url, Path to) throws IOException, MojoExecutionException {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
        HttpResponse<Path> response;
        try {
            response = client.send(HttpRequest.newBuilder(url).build(), HttpResponse.BodyHandlers.ofFile(to));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MojoExecutionException("download of " + url + " interrupted", e);
        }
        if (response.statusCode() != 200) {
            throw new MojoExecutionException("download of " + url + " failed: HTTP " + response.statusCode());
        }
    }

    /** Runs a command with its output shown in Maven's; stops the build if it fails. */
    private static void exec(List<String> command) throws IOException, MojoExecutionException {
        Process process = new ProcessBuilder(new ArrayList<>(command)).inheritIO().start();
        try {
            int exit = process.waitFor();
            if (exit != 0) {
                throw new MojoExecutionException("`" + String.join(" ", command) + "` failed with exit code " + exit);
            }
        } catch (InterruptedException e) {
            process.destroy();
            Thread.currentThread().interrupt();
            throw new MojoExecutionException("interrupted: " + String.join(" ", command), e);
        }
    }

    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path p : (Iterable<Path>) walk.sorted(Comparator.reverseOrder())::iterator) {
                Files.delete(p);
            }
        }
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // every JDK has SHA-256
        }
    }
}
