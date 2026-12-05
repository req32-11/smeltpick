package com.req32.smeltpick.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.req32.smeltpick.SmeltPick;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

/**
 * 按键绑定。注册进 选项 → 控制 → 按键绑定，玩家可自行修改。
 * 默认是 G。
 */
@EventBusSubscriber(modid = SmeltPick.MOD_ID, value = Dist.CLIENT)
public final class SmeltPickKeybinds {

    public static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(SmeltPick.MOD_ID, "main"));

    public static final KeyMapping OPEN_SETTINGS = new KeyMapping(
            "key.smeltpick.settings",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            CATEGORY);

    private SmeltPickKeybinds() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(OPEN_SETTINGS);
    }
}
