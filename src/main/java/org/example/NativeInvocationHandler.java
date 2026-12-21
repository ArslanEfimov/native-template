package org.example;

import java.lang.foreign.Linker;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

public final class NativeInvocationHandler implements InvocationHandler {
    private final Map<Method, MethodHandle> functions = new HashMap<>();

    public NativeInvocationHandler(Class<?> interfaceType, SymbolLookup library) {
        Linker linker = Linker.nativeLinker();
        for (Method method : interfaceType.getMethods()) {
            if (!Modifier.isAbstract(method.getModifiers()) || isObjectMethod(method)) {
                continue;
            }

            String name = nativeName(method);
            var descriptor = NativeTypeMapper.toDescriptor(method);
            var address = library.find(name).orElseThrow(() -> new NativeException("Function not found: " + name + " for " + method));
            functions.put(method, linker.downcallHandle(address, descriptor));
        }
    }

    private static String nativeName(Method method) {
        NativeName annotation = method.getAnnotation(NativeName.class);
        if (annotation == null) {
            return method.getName();
        }
        if (annotation.value().isBlank()) {
            throw new IllegalArgumentException("Empty native name for " + method);
        }
        return annotation.value();
    }

    private static boolean isObjectMethod(Method method) {
        return switch (method.getName()) {
            case "toString", "hashCode" -> method.getParameterCount() == 0;
            case "equals" -> method.getParameterCount() == 1 && method.getParameterTypes()[0] == Object.class;
            default -> false;
        };
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return switch (method.getName()) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> "Native proxy for " + proxy.getClass().getInterfaces()[0].getName();
                default -> throw new UnsupportedOperationException(method.toString());
            };
        }
        if (method.isDefault()) {
            return InvocationHandler.invokeDefault(proxy, method, args);
        }

        MethodHandle function = functions.get(method);
        return function.invokeWithArguments(args == null ? new Object[0] : args);
    }
}
