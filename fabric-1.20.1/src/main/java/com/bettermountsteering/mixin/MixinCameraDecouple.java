package com.bettermountsteering.mixin;

import com.bettermountsteering.handler.MountSteeringHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Mixin(Camera.class)
public abstract class MixinCameraDecouple {

    @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"), require = 0)
    private float bettermountsteering$redirectViewYRot(Entity entity, float partialTick, Operation<Float> original) {
        if (bettermountsteering$shouldRedirect(entity)) {
            return MountSteeringHandler.getDecoupledCameraYaw();
        }
        return original.call(entity, partialTick);
    }

    @WrapOperation(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"), require = 0)
    private float bettermountsteering$redirectViewXRot(Entity entity, float partialTick, Operation<Float> original) {
        if (bettermountsteering$shouldRedirect(entity)) {
            return MountSteeringHandler.getDecoupledCameraXRot();
        }
        return original.call(entity, partialTick);
    }

    // Better Third Person @Redirects the same calls; wrapping instead of redirecting works in either mixin order
    @Unique
    private static boolean bettermountsteering$shouldRedirect(Entity entity) {
        if (!MountSteeringHandler.isDecoupleActive() || entity != Minecraft.getInstance().player) {
            return false;
        }
        return !MountSteeringHandler.hasExternalCamera();
    }
}
