package org.accessibility.miningholdassist;

final class PhysicalMouseButton {
    private static final int GLFW_PRESS = 1;

    private PhysicalMouseButton() {
    }

    static boolean isPressed(int glfwState) {
        return glfwState == GLFW_PRESS;
    }
}
