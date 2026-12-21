package org.example;

import java.lang.foreign.Arena;
import java.lang.foreign.SymbolLookup;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.function.Function;

public final class Native {

    private Native() {
    }

    public static <T> T load(Path path, Class<T> interfaceType) {
        return loadLibrary(
                interfaceType,
                arena -> SymbolLookup.libraryLookup(path, arena),
                path.toString()
        );
    }

    public static <T> T load(String libraryName, Class<T> interfaceType) {
        return loadLibrary(
                interfaceType,
                arena -> SymbolLookup.libraryLookup(libraryName, arena),
                libraryName
        );
    }

    private static <T> T loadLibrary(
            Class<T> interfaceType,
            Function<Arena, SymbolLookup> loader,
            String libraryName
    ) {
        if (!interfaceType.isInterface()) {
            throw new IllegalArgumentException("Expected an interface: " + interfaceType.getName());
        }

        Arena arena = Arena.ofAuto();

        SymbolLookup library;

        try {
            library = loader.apply(arena);
        } catch (IllegalArgumentException e) {
            throw new NativeException("Failed to load library: " + libraryName, e);
        }

        InvocationHandler handler = new NativeInvocationHandler(interfaceType, library);

        Object proxy = Proxy.newProxyInstance(
                interfaceType.getClassLoader(),
                new Class<?>[]{interfaceType},
                handler
        );

        return interfaceType.cast(proxy);
    }
}
