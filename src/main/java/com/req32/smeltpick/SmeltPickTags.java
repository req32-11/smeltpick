package com.req32.smeltpick;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Tags used by the mod.
 *
 * <ul>
 *   <li>{@link #NO_SMELT} — blocks that keep normal drops even with the enchantment.</li>
 *   <li>{@link #FURNACE_FALLBACK} — items that have no blast furnace recipe but are still
 *       allowed to be cooked with the regular furnace recipe (e.g. ancient debris).</li>
 * </ul>
 */
public final class SmeltPickTags {

    public static final TagKey<Block> NO_SMELT = TagKey.create(
            Registries.BLOCK,
            Identifier.fromNamespaceAndPath(SmeltPick.MOD_ID, "no_smelt"));

    public static final TagKey<Item> FURNACE_FALLBACK = TagKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(SmeltPick.MOD_ID, "furnace_fallback"));

    private SmeltPickTags() {
    }
}
