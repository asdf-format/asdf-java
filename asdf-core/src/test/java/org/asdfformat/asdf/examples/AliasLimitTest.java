package org.asdfformat.asdf.examples;

import org.asdfformat.asdf.Asdf;
import org.asdfformat.asdf.AsdfFile;
import org.asdfformat.asdf.node.AsdfNode;
import org.asdfformat.asdf.standard.AsdfStandardType;
import org.asdfformat.asdf.testing.CoreReferenceFileType;
import org.asdfformat.asdf.testing.ReferenceFileUtils;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junitpioneer.jupiter.cartesian.CartesianTest;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.asdfformat.asdf.testing.TestCategories.REFERENCE_TESTS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag(REFERENCE_TESTS)
public class AliasLimitTest {
    @CartesianTest
    public void testAliasLimit(
            @CartesianTest.Enum(value = CoreReferenceFileType.class, names = {"ALIAS_100"}) final CoreReferenceFileType coreTestFileType,
            @CartesianTest.Enum(AsdfStandardType.class) final AsdfStandardType asdfStandardType
    ) throws IOException {
        final Path path = ReferenceFileUtils.getPath(coreTestFileType, asdfStandardType.getVersion());
        try (final AsdfFile asdfFile = Asdf.open(path)) {
            assertEquals(asdfFile.getTree().get(50).get(0).get(0).asString(), "50");
        }
    }
}
