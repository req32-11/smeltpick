package com.req32.smeltpick;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Resource keys for the enchantments added by this mod.
 * The enchantment definition itself is data-driven (see
 * data/smeltpick/enchantment/auto_smelt.json).
 */
public final class SmeltPickEnchantments {

    public static final ResourceKey<Enchantment> AUTO_SMELT = ResourceKey.create(
            Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(SmeltPick.MOD_ID, "auto_smelt"));

    private SmeltPickEnchantments() {
    }
}
