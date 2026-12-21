package org.example;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Path path = Path.of(System.getProperty("example.library"));

        ExampleLibrary example = Native.load(path, ExampleLibrary.class);

        String mathLibraryName = System.getProperty("os.name").startsWith("Mac")
                ? "libSystem.B.dylib"
                : "libm.so.6";

        MathLibrary math = Native.load(mathLibraryName, MathLibrary.class);

        System.out.println("=== Example Library ===");

        System.out.println("calculate: " + example.calculate(2, 3.5, 4.0f));
        System.out.println("identity64: " + example.identity64(5_000_000_000L));
        System.out.println("half: " + example.half(-2.5f));

        example.storeValue(42);

        System.out.println("readValue: " + example.readValue() + "\n");

        System.out.println("=== Math Library ===");

        System.out.println("sqrt: " + math.sqrt(16));
        System.out.println("pow: " + math.pow(2, 10));
    }
}
