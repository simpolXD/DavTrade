/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package com.abyssaldominion.trade.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.bukkit.inventory.ItemStack;

public final class Reflect {
    private Reflect() {
    }

    public static Class<?> findClass(String ... names) {
        for (String name : names) {
            try {
                return Class.forName(name);
            }
            catch (Throwable throwable) {
            }
        }
        return null;
    }

    public static Object staticField(Class<?> type, String ... names) {
        if (type == null) {
            return null;
        }
        for (String name : names) {
            try {
                Field field = type.getField(name);
                field.setAccessible(true);
                Object value = field.get(null);
                if (value == null) continue;
                return value;
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return null;
    }

    public static Method method(Class<?> type, String name, Object ... args) {
        if (type == null) {
            return null;
        }
        for (Method candidate : type.getMethods()) {
            if (!candidate.getName().equals(name) || candidate.getParameterCount() != args.length) continue;
            Class<?>[] params = candidate.getParameterTypes();
            boolean matches = true;
            for (int i = 0; i < args.length; ++i) {
                if (args[i] == null || Reflect.wrap(params[i]).isAssignableFrom(args[i].getClass())) continue;
                matches = false;
                break;
            }
            if (!matches) continue;
            candidate.setAccessible(true);
            return candidate;
        }
        return null;
    }

    public static Object invoke(Object target, Method method, Object ... args) {
        if (target == null || method == null) {
            return null;
        }
        try {
            return method.invoke(target, args);
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    public static Object invokeStatic(Class<?> type, String name, Object ... args) {
        Method method = Reflect.method(type, name, args);
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(null, args);
        }
        catch (Throwable ignored) {
            return null;
        }
    }

    public static ItemStack unwrapItem(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof ItemStack) {
            ItemStack stack = (ItemStack)value;
            return stack;
        }
        for (String name : new String[]{"getItemStack", "getItem", "build", "getStack", "asItemStack"}) {
            Object result = Reflect.invoke(value, Reflect.method(value.getClass(), name, new Object[0]), new Object[0]);
            if (result instanceof ItemStack) {
                ItemStack stack = (ItemStack)result;
                return stack;
            }
            if (result == null || result == value) continue;
            Object nested = Reflect.invoke(result, Reflect.method(result.getClass(), "build", new Object[0]), new Object[0]);
            if (nested instanceof ItemStack) {
                ItemStack built = (ItemStack)nested;
                return built;
            }
            if (!(result instanceof ItemStack)) continue;
            ItemStack nestedStack = (ItemStack)result;
            return nestedStack;
        }
        return null;
    }

    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        return switch (type.getName()) {
            case "int" -> Integer.class;
            case "long" -> Long.class;
            case "double" -> Double.class;
            case "float" -> Float.class;
            case "boolean" -> Boolean.class;
            case "short" -> Short.class;
            case "byte" -> Byte.class;
            case "char" -> Character.class;
            default -> type;
        };
    }
}

