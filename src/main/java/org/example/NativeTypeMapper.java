package org.example;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.ValueLayout;
import java.lang.reflect.Method;

public final class NativeTypeMapper {

    private NativeTypeMapper() {
    }

    public static FunctionDescriptor toDescriptor(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        MemoryLayout[] arguments = new MemoryLayout[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            arguments[i] = toLayout(parameterTypes[i]);
        }

        Class<?> returnType = method.getReturnType();
        if (returnType == void.class) {
            return FunctionDescriptor.ofVoid(arguments);
        }
        return FunctionDescriptor.of(toLayout(returnType), arguments);
    }

    private static ValueLayout toLayout(Class<?> type) {
        if (type == int.class) {
            return ValueLayout.JAVA_INT;
        }
        if (type == long.class) {
            return ValueLayout.JAVA_LONG;
        }
        if (type == float.class) {
            return ValueLayout.JAVA_FLOAT;
        }
        if (type == double.class) {
            return ValueLayout.JAVA_DOUBLE;
        }
        throw new IllegalArgumentException("Unsupported type: " + type.getTypeName());
    }
}
