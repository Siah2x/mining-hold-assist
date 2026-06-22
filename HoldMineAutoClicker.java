package org.accessibility.miningholdassist;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

public final class HoldMineAutoClicker {
    private static final long REPEAT_INTERVAL_NANOS = 110_000_000L;
    private static final RepeatController repeater = new RepeatController(REPEAT_INTERVAL_NANOS);

    private HoldMineAutoClicker() {
    }

    public static void onMinigameRender(Object screen, int mouseX, int mouseY) {
        boolean active = screen != null;
        boolean held = active && isLeftMouseDown();

        if (repeater.tick(active, held, System.nanoTime())) {
            invoke(screen, "updateHoveredTile", Integer.valueOf(mouseX), Integer.valueOf(mouseY));
            invoke(screen, "method_25402", Double.valueOf(mouseX), Double.valueOf(mouseY), Integer.valueOf(0));
        }
    }

    private static boolean isLeftMouseDown() {
        Object client = class_310.method_1551();
        Object window = invoke(client, "method_22683");
        Object handle = invoke(window, "method_4490");
        if (handle instanceof Number number) {
            long windowHandle = number.longValue();
            if (windowHandle != 0L) {
                return PhysicalMouseButton.isPressed(GLFW.glfwGetMouseButton(windowHandle, GLFW.GLFW_MOUSE_BUTTON_LEFT));
            }
        }

        Object mouse = getFieldValue(client, "field_1729");
        Object leftMouseDown = invoke(mouse, "method_1608");
        return Boolean.TRUE.equals(leftMouseDown);
    }

    private static Object getFieldValue(Object target, String fieldName) {
        if (target == null) {
            return null;
        }

        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (ReflectiveOperationException ignored) {
                type = type.getSuperclass();
            }
        }
        return null;
    }

    private static Object invoke(Object target, String methodName, Object... args) {
        if (target == null) {
            return null;
        }

        Method method = findMethod(target.getClass(), methodName, args.length);
        if (method == null) {
            return null;
        }

        try {
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Method findMethod(Class<?> type, String methodName, int parameterCount) {
        Class<?> current = type;
        while (current != null) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(methodName) && method.getParameterCount() == parameterCount) {
                    return method;
                }
            }
            current = current.getSuperclass();
        }

        for (Class<?> iface : type.getInterfaces()) {
            Method method = findInterfaceMethod(iface, methodName, parameterCount);
            if (method != null) {
                return method;
            }
        }
        return null;
    }

    private static Method findInterfaceMethod(Class<?> type, String methodName, int parameterCount) {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(methodName) && method.getParameterCount() == parameterCount) {
                return method;
            }
        }
        for (Class<?> parent : type.getInterfaces()) {
            Method method = findInterfaceMethod(parent, methodName, parameterCount);
            if (method != null) {
                return method;
            }
        }
        return null;
    }
}
