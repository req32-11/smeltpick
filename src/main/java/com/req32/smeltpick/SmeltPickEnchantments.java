package com.req32.smeltpick;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Resource keys for the enchantments added by this mod.
 * The enchantment definition itself is data-driven (see
 * data/smeltpick/enchantment/auto_smelt.json and cook_kill.json).
 */
public final class SmeltPickEnchantments {

    /** 挖矿自动熔炼，挂在镐上。 */
    public static final ResourceKey<Enchantment> AUTO_SMELT = ResourceKey.create(
            Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(SmeltPick.MOD_ID, "auto_smelt"));

    /** 击杀牲畜时把掉落物烤熟，挂在武器上。 */
    public static final ResourceKey<Enchantment> COOK_KILL = ResourceKey.create(
            Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(SmeltPick.MOD_ID, "cook_kill"));

    private SmeltPickEnchantments() {
    }
}
