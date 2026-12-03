package org.asdfformat.asdf;

import lombok.Getter;
import org.asdfformat.asdf.impl.AsdfFileImpl;
import org.asdfformat.asdf.io.LowLevelFormat;
import org.asdfformat.asdf.io.LowLevelFormats;
import org.asdfformat.asdf.io.util.IOUtils;
import org.asdfformat.asdf.metadata.AsdfMetadata;
import org.asdfformat.asdf.node.AsdfNode;
import org.asdfformat.asdf.node.impl.constructor.AsdfNodeConstructor;
import org.asdfformat.asdf.standard.AsdfStandard;
import org.asdfformat.asdf.standard.AsdfStandards;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.resolver.Resolver;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Main entry into this ASDF library.
 */
public class Asdf {
    @Getter
    private static volatile AsdfConfig config = AsdfConfig.DEFAULT;

    /**
     * Read an ASDF file from the specified filesystem path.
     * @param path path to a .asdf file
     * @return open ASDF file
     */
    public static AsdfFile open(final Path path) throws IOException {
        final RandomAccessFile file = new RandomAccessFile(path.toFile(), "r");
        try {
            final LowLevelFormat lowLevelFormat = LowLevelFormats.fromFile(file);
            final AsdfStandard asdfStandard = AsdfStandards.of(lowLevelFormat.getAsdfStandardVersion());

            final LoaderOptions options = new LoaderOptions();
            options.setAllowRecursiveKeys(true);
            options.setMaxAliasesForCollections(config.getMaxAliasesForCollections());
            final Yaml yaml = new Yaml(new AsdfNodeConstructor(options, new Resolver(), lowLevelFormat, asdfStandard));

            final AsdfNode rawTree = yaml.load(new InputStreamReader(new ByteArrayInputStream(lowLevelFormat.getTreeBytes())));
            final AsdfMetadata metadata = asdfStandard.getAsdfMetadata(lowLevelFormat, rawTree);
            final AsdfNode tree = asdfStandard.getTree(rawTree);

            return new AsdfFileImpl(path, file, metadata, tree);
        } catch (final Exception e) {
            IOUtils.closeQuietly(file);
            throw e;
        }
    }

    /**
     * Customize global ASDF configuration properties.
     * @param customizer consumer that accepts a config builder
     */
    public static synchronized void configure(final Consumer<AsdfConfig.AsdfConfigBuilder> customizer) {
        final AsdfConfig.AsdfConfigBuilder builder = config.toBuilder();
        customizer.accept(builder);
        config = builder.build();
    }
}
