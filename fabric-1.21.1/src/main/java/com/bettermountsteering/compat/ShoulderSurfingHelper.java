package com.bettermountsteering.compat;

import com.bettermountsteering.api.MountCameraSource;
import com.mojang.logging.LogUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class ShoulderSurfingHelper {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static Method getInstance;
    private static Method isShoulderSurfing;
    private static Method isCameraDecoupled;
    private static Method isFreeLooking;
    private static Method getCamera;
    private static Method getYRot;
    private static Method getXRot;
    private static Field lastMovedYRot;
    private static boolean lastMovedYRotResolved = false;
    private static boolean resolved = false;

    // In shoulder surfing the mouse turns SSR's camera instead of the player, so steer toward that
    public static final MountCameraSource SOURCE = new MountCameraSource() {
        @Override
        public boolean isActive() {
            Object ssr = instance();
            if (ssr == null) return false;
            try {
                return (Boolean) isShoulderSurfing.invoke(ssr) && (Boolean) isCameraDecoupled.invoke(ssr);
            } catch (Throwable t) {
                return false;
            }
        }

        @Override
        public float yaw() {
            return read(getYRot);
        }

        @Override
        public float xRot() {
            return read(getXRot);
        }

        @Override
        public void onDecoupleEnd(float yaw) {
            Object camera = camera();
            if (camera == null) return;
            if (!lastMovedYRotResolved) {
                lastMovedYRotResolved = true;
                try {
                    lastMovedYRot = camera.getClass().getDeclaredField("lastMovedYRot");
                    lastMovedYRot.setAccessible(true);
                } catch (Throwable ignored) {
                }
            }
            if (lastMovedYRot == null) return;
            try {
                lastMovedYRot.setFloat(camera, yaw);
            } catch (Throwable ignored) {
            }
        }
    };

    private ShoulderSurfingHelper() {}

    private static void resolve() {
        if (resolved) return;
        resolved = true;
        if (!IntegrationRegistry.isShoulderSurfing()) return;
        try {
            Class<?> api = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing");
            try {
                getInstance = api.getMethod("getInstance");
            } catch (NoSuchMethodException v4) {
                getInstance = Class.forName("com.github.exopandora.shouldersurfing.api.client.ShoulderSurfing").getMethod("getInstance");
            }
            isShoulderSurfing = api.getMethod("isShoulderSurfing");
            isCameraDecoupled = api.getMethod("isCameraDecoupled");
            isFreeLooking = api.getMethod("isFreeLooking");
            getCamera = api.getMethod("getCamera");
            Class<?> camera = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfingCamera");
            getYRot = camera.getMethod("getYRot");
            getXRot = camera.getMethod("getXRot");
        } catch (Throwable t) {
            getInstance = null;
            LOGGER.debug("Shoulder Surfing camera unavailable: {}", t.toString());
        }
    }

    public static boolean isShoulderSurfing() {
        Object ssr = instance();
        if (ssr == null) return false;
        try {
            return (Boolean) isShoulderSurfing.invoke(ssr);
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isFreeLooking() {
        Object ssr = instance();
        if (ssr == null) return false;
        try {
            return (Boolean) isFreeLooking.invoke(ssr);
        } catch (Throwable t) {
            return false;
        }
    }

    @Nullable
    private static Object instance() {
        resolve();
        if (getInstance == null) return null;
        try {
            return getInstance.invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    @Nullable
    private static Object camera() {
        Object ssr = instance();
        if (ssr == null) return null;
        try {
            return getCamera.invoke(ssr);
        } catch (Throwable t) {
            return null;
        }
    }

    private static float read(Method method) {
        Object camera = camera();
        if (camera == null) return 0.0F;
        try {
            return (Float) method.invoke(camera);
        } catch (Throwable t) {
            return 0.0F;
        }
    }
}
