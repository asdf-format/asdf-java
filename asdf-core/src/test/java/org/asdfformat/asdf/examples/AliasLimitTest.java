package org.asdfformat.asdf.examples;

import org.asdfformat.asdf.Asdf;
import org.asdfformat.asdf.AsdfFile;
import org.asdfformat.asdf.testing.CoreReferenceFileType;
import org.asdfformat.asdf.testing.ReferenceFileUtils;
import org.asdfformat.asdf.util.Version;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.asdfformat.asdf.testing.TestCategories.REFERENCE_TESTS;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag(REFERENCE_TESTS)
public class AliasLimitTest {
    @Test
    public void testAliasLimit() throws IOException {
        final Path path = ReferenceFileUtils.getPath(CoreReferenceFileType.ALIAS_100, new Version(1, 6, 0));
        try (final AsdfFile asdfFile = Asdf.open(path)) {
            assertEquals(asdfFile.getTree().get(50).get(0).get(0).asString(), "50");
        }
    }
}
