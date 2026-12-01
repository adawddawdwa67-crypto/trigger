package com.example.triggerbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public final class TriggerBotClient implements ClientModInitializer {
    private static final int KEY_TOGGLE = GLFW.GLFW_KEY_R;
    private static final int KEY_GUI = GLFW.GLFW_KEY_RIGHT_SHIFT;
    private static final int KEY_KILL = GLFW.GLFW_KEY_F12;
    private static final float MIN_COOLDOWN = 0.95f;

    private boolean enabled;
    private boolean killed;
    private boolean prevToggle, prevGui, prevKill;

    @Override
    public void onInitializeClient() {
        FriendConfig.load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static boolean down(long window, int key) {
        return GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
    }

    private void tick(MinecraftClient mc) {
        if (mc.getWindow() == null) return;
        long window = mc.getWindow().getHandle();

        boolean kill = down(window, KEY_KILL);
        if (kill && !prevKill) {
            killed = !killed;
            enabled = false;
        }
        prevKill = kill;
        if (killed) return;

        boolean toggle = mc.currentScreen == null && down(window, KEY_TOGGLE);
        if (toggle && !prevToggle) {
            enabled = !enabled;
            if (mc.player != null) mc.player.sendMessage(Text.literal("TriggerBot: " + (enabled ? "ON" : "OFF")), true);
        }
        prevToggle = toggle;

        boolean gui = mc.currentScreen == null && down(window, KEY_GUI);
        if (gui && !prevGui) mc.setScreen(new FriendScreen());
        prevGui = gui;

        if (!enabled || mc.currentScreen != null || mc.player == null || mc.world == null
                || mc.interactionManager == null || !mc.isWindowFocused()) return;

        if (mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.ENTITY) return;
        Entity target = ((EntityHitResult) mc.crosshairTarget).getEntity();
        if (!(target instanceof PlayerEntity other) || other == mc.player || !other.isAlive()) return;
        if (FriendConfig.isFriend(other.getName().getString())) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < MIN_COOLDOWN) return;

        mc.interactionManager.attackEntity(mc.player, other);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
