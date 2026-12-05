package com.req32.smeltpick.client;

import com.req32.smeltpick.SmeltPick;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 打开设置界面。用 KeyMapping#matches，玩家改键后自动跟随。
 */
@EventBusSubscriber(modid = SmeltPick.MOD_ID, value = Dist.CLIENT)
public final class SmeltPickClient {

    private SmeltPickClient() {
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || mc.options.hideGui) {
            return;
        }
        if (!SmeltPickKeybinds.OPEN_SETTINGS.matches(event.getKeyEvent())) {
            return;
        }
        mc.setScreen(new SmeltPickConfigScreen());
    }
}
