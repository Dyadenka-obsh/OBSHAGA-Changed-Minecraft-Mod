package net.ltxprogrammer.changed.util;

public class StackUtil {
    public static boolean isRecursive() {
        return isRecursive(300000, 3);
    }

    public static boolean isRecursive(int stackDistance) {
        return isRecursive(stackDistance, 3);
    }

    public static boolean isRecursive(int stackDistance, int callerIndex) {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();
        StackTraceElement caller = trace[callerIndex];

        for (int i = callerIndex + 1; i < stackDistance + callerIndex + 1 && i < trace.length; i++) {
            StackTraceElement element = trace[i];
            if (element.getClassName().equals(caller.getClassName()) && element.getMethodName().equals(caller.getMethodName())) {
                return true;
            }
        }

        return false;
    }

    public static boolean callStackContainsClass(Class<?> clazz) {
        return callStackContainsClass(clazz, 300000);
    }

    public static boolean callStackContainsClass(Class<?> clazz, int stackDistance) {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();

        for (StackTraceElement element : trace) {
            try {
                Class<?> elementClass = Class.forName(element.getClassName());
                if (clazz.isAssignableFrom(elementClass)) {
                    return true;
                }
            } catch (ClassNotFoundException ignored) {
            }

            if (--stackDistance <= 0) {
                return false;
            }
        }

        return false;
    }

    public static boolean callStackContainsMethod(Class<?> clazz, String method) {
        return callStackContainsMethod(clazz, method, 300000);
    }

    public static boolean callStackContainsMethod(Class<?> clazz, String method, int stackDistance) {
        StackTraceElement[] trace = Thread.currentThread().getStackTrace();

        for (StackTraceElement element : trace) {
            try {
                Class<?> elementClass = Class.forName(element.getClassName());
                if (clazz.isAssignableFrom(elementClass) && element.getMethodName().equals(method)) {
                    return true;
                }
            } catch (ClassNotFoundException ignored) {
            }

            if (--stackDistance <= 0) {
                return false;
            }
        }

        return false;
    }

    // In NeoForge 1.21.1, runtime and dev both use Mojang mappings directly.
    public static String getSrgMethod(String mcpMethod) {
        return mcpMethod;
    }

    public static String getMcpMethod(String srgMethod) {
        return srgMethod;
    }
}
