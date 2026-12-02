package io.github.kamilurbanowski.mutagate.maven;

import java.util.ArrayList;
import java.util.List;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/** `mutagate summarize` for this project: the headline scores from every saved run. */
@Mojo(name = "summarize", threadSafe = true)
public class SummarizeMojo extends MutaGateMojo {

    /** Whose runs: claude-code, local, or cascade. */
    @Parameter(property = "mutagate.provider")
    String provider;

    @Override
    List<String> arguments() throws MojoExecutionException {
        List<String> args = new ArrayList<>(List.of("summarize", repoName()));
        RunMojo.add(args, "--provider", provider);
        return args;
    }
}
