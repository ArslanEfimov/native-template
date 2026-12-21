package org.example;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class NativeTest {
    private final Path path = Path.of(System.getProperty("example.library"));
    private final ExampleLibrary example = Native.load(path, ExampleLibrary.class);

    @Test
    void bindsMixedArgumentsByMethodName() {
        assertEquals(16.0, example.calculate(2, 3.5, 4.0f));
        assertEquals(-4.0, example.calculate(1, 2.5, -2.0f));
    }

    @Test
    void preservesLongOutsideIntRange() {
        assertEquals(5_000_000_000L, example.identity64(5_000_000_000L));
        assertEquals(Long.MIN_VALUE, example.identity64(Long.MIN_VALUE));
    }

    @Test
    void passesAndReturnsFloat() {
        assertEquals(-1.25f, example.half(-2.5f));
    }

    @Test
    void bindsAnnotatedVoidAndNoArgumentMethods() {
        example.storeValue(42);
        assertEquals(42, example.readValue());
        example.storeValue(-7);
        assertEquals(-7, example.readValue());
    }

    @Test
    void alternatesCallsBetweenTwoLibraries() {
        String name = System.getProperty("os.name").startsWith("Mac")
                ? "libSystem.B.dylib" : "libm.so.6";
        MathLibrary math = Native.load(name, MathLibrary.class);

        assertEquals(4.0, math.sqrt(16));
        assertEquals(3.0f, example.half(6.0f));
        assertEquals(1024.0, math.pow(2, 10), 1e-10);
        assertEquals(9L, example.identity64(9L));
        assertEquals(5.0, math.sqrt(25));
    }

    interface ExtendedLibrary extends ExampleLibrary {
        default float quarter(float value) {
            return half(half(value));
        }
    }

    @Test
    void executesDefaultMethodUsingInheritedNativeMethod() {
        ExtendedLibrary extended = Native.load(path, ExtendedLibrary.class);
        assertEquals(2.0f, extended.quarter(8.0f));
    }

    @Test
    void handlesObjectMethodsLocally() {
        assertEquals(example, example);
        assertNotEquals(null, example);
        assertNotEquals(example, Native.load(path, ExampleLibrary.class));
        assertEquals(System.identityHashCode(example), example.hashCode());
        assertTrue(example.toString().contains("ExampleLibrary"));
    }
}
