package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class NativeErrorTest {
    private final Path path = Path.of(System.getProperty("example.library"));

    @Test
    void reportsMissingLibrary(@TempDir Path directory) {
        Path missing = directory.resolve(System.mapLibraryName("missing"));
        NativeException error = assertThrows(NativeException.class,
                () -> Native.load(missing, ExampleLibrary.class));
        assertTrue(error.getMessage().contains(missing.toString()));
        assertNotNull(error.getCause());
    }

    @Test
    void rejectsInvalidLibraryFile(@TempDir Path directory) throws IOException {
        Path invalid = Files.writeString(directory.resolve(System.mapLibraryName("invalid")), "text");
        NativeException error = assertThrows(NativeException.class,
                () -> Native.load(invalid, ExampleLibrary.class));
        assertTrue(error.getMessage().contains(invalid.toString()));
    }

    interface MissingFunction {
        @NativeName("missing_function")
        int missing();
    }

    @Test
    void reportsMissingSymbolDuringLoad() {
        NativeException error = assertThrows(NativeException.class,
                () -> Native.load(path, MissingFunction.class));
        assertTrue(error.getMessage().contains("missing_function"));
    }

    interface UnsupportedArgument {
        long identity64(String value);
    }

    @Test
    void rejectsUnsupportedArgument() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> Native.load(path, UnsupportedArgument.class));
        assertTrue(error.getMessage().contains("String"));
    }

    interface UnsupportedResult {
        boolean read_value();
    }

    @Test
    void rejectsUnsupportedResult() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> Native.load(path, UnsupportedResult.class));
        assertTrue(error.getMessage().contains("boolean"));
    }

    interface BlankName {
        @NativeName(" ")
        int readValue();
    }

    @Test
    void rejectsBlankNativeName() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> Native.load(path, BlankName.class));
        assertTrue(error.getMessage().contains("readValue"));
    }

    @Test
    void rejectsNonInterface() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> Native.load(path, String.class));
        assertTrue(error.getMessage().contains("java.lang.String"));
    }
}
