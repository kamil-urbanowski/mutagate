package io.github.kamilurbanowski.mutagate.maven;

import java.util.List;
import org.apache.maven.plugins.annotations.Mojo;

/** `mutagate baseline` on this project: the whole-module PIT run and the baseline ledger. */
@Mojo(name = "baseline", threadSafe = true)
public class BaselineMojo extends MutaGateMojo {

    @Override
    List<String> arguments() {
        return List.of("baseline", "--repo", basedir.getAbsolutePath());
    }
}
