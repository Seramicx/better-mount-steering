package com.bettermountsteering.compat;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class IcysBetterHorsesHelper {

    private static KeyMapping freeLook;
    private static boolean resolved = false;

    private IcysBetterHorsesHelper() {}

    public static boolean isFreeLookDown() {
        if (!resolved) {
            resolved = true;
            for (KeyMapping key : Minecraft.getInstance().options.keyMappings) {
                if (key.getName().equals("key.icys-better-horses.free_look")) freeLook = key;
            }
        }
        return freeLook != null && freeLook.isDown();
    }
}
