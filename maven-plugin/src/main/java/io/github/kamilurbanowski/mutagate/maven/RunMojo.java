package io.github.kamilurbanowski.mutagate.maven;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * `mutagate run` on one class of this project, targeted or control. Options left
 * unset are not passed, so the CLI's own defaults and checks apply.
 */
@Mojo(name = "run", threadSafe = true)
public class RunMojo extends MutaGateMojo {

    /** The class to work on, e.g. com.example.Pricing. */
    @Parameter(property = "mutagate.target")
    String target;

    /** An untargeted control run. */
    @Parameter(property = "mutagate.control", defaultValue = "false")
    boolean control;

    /** claude-code, local, cascade, api, or offline. */
    @Parameter(property = "mutagate.provider")
    String provider;

    @Parameter(property = "mutagate.claudeModel")
    String claudeModel;

    @Parameter(property = "mutagate.apiUrl")
    String apiUrl;

    @Parameter(property = "mutagate.apiModel")
    String apiModel;

    @Override
    List<String> arguments() throws MojoExecutionException {
        if (target == null || target.isBlank()) {
            throw new MojoExecutionException("give the class to work on: -Dmutagate.target=com.example.Pricing");
        }
        List<String> args = new ArrayList<>(List.of("run", "--repo", basedir.getAbsolutePath(), "--target", target));
        if (control) {
            args.add("--control");
        }
        add(args, "--provider", provider);
        add(args, "--claude-model", claudeModel);
        add(args, "--api-url", apiUrl);
        add(args, "--api-model", apiModel);
        return args;
    }

    @Override
    boolean needsLocalModel() {
        return provider != null && Set.of("local", "cascade").contains(provider);
    }

    static void add(List<String> args, String option, String value) {
        if (value != null && !value.isBlank()) {
            args.add(option);
            args.add(value);
        }
    }
}
