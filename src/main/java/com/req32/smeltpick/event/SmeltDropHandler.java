package com.req32.smeltpick.event;

import java.util.Optional;

import com.req32.smeltpick.SmeltPickEnchantments;
import com.req32.smeltpick.SmeltPickTags;
import com.req32.smeltpick.config.SmeltPickConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Replaces block drops with their cooking result when the breaker holds an
 * Auto Smelting pickaxe.
 *
 * <p>The recipe set is chosen by {@link SmeltPickConfig#useBlastFurnace}:
 * furnace mode (default) uses Smelting recipes; blast furnace mode uses
 * Blasting recipes and only falls back to Smelting for items that opted in
 * through the {@code smeltpick:furnace_fallback} item tag (ancient debris).</p>
 */
public final class SmeltDropHandler {

    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        Player player = event.getBreaker();
        if (player == null) {
            return;
        }

        ServerLevel level = event.getLevel();
        if (event.getState().is(SmeltPickTags.NO_SMELT)) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) {
            return;
        }

        ItemEnchantments enchantments =
                tool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        // 用 get() 而不是 getOrThrow()：万一模组数据包没被加载，挖方块也不会崩服
        var enchantRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> smelt =
                enchantRegistry.get(SmeltPickEnchantments.AUTO_SMELT);
        if (smelt.isEmpty() || enchantments.getLevel(smelt.get()) <= 0) {
            return;
        }

        // Silk Touch means "give me the block itself", so leave it untouched.
        Optional<Holder.Reference<Enchantment>> silkTouch =
                enchantRegistry.get(Enchantments.SILK_TOUCH);
        if (silkTouch.isPresent() && enchantments.getLevel(silkTouch.get()) > 0) {
            return;
        }

        boolean blastMode = SmeltPickConfig.blastMode();

        for (ItemEntity drop : event.getDrops()) {
            ItemStack raw = drop.getItem();
            if (raw.isEmpty()) {
                continue;
            }

            ItemStack cooked = cook(level, raw, blastMode);
            if (!cooked.isEmpty()) {
                drop.setItem(cooked);
            }
        }
    }

    private static ItemStack cook(ServerLevel level, ItemStack input, boolean blastMode) {
        if (blastMode) {
            ItemStack result = blast(level, input);
            if (!result.isEmpty()) {
                return result;
            }
            // Blast furnace cannot cook everything (ancient debris), so allow
            // the opted-in items to fall back to the regular furnace.
            if (input.is(SmeltPickTags.FURNACE_FALLBACK)) {
                return smelt(level, input);
            }
            return ItemStack.EMPTY;
        }
        return smelt(level, input);
    }

    private static ItemStack blast(ServerLevel level, ItemStack input) {
        RecipeManager recipes = level.getServer().getRecipeManager();
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);

        Optional<RecipeHolder<BlastingRecipe>> found =
                recipes.getRecipeFor(RecipeType.BLASTING, recipeInput, level);
        if (found.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return scale(found.get(), level, input.getCount());
    }

    private static ItemStack smelt(ServerLevel level, ItemStack input) {
        RecipeManager recipes = level.getServer().getRecipeManager();
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);

        Optional<RecipeHolder<SmeltingRecipe>> found =
                recipes.getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        if (found.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return scale(found.get(), level, input.getCount());
    }

    private static ItemStack scale(RecipeHolder<?> holder, ServerLevel level, int count) {
        ItemStack result = holder.value().getResultItem(level.registryAccess());
        if (result.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return result.copyWithCount(result.getCount() * count);
    }

    private SmeltDropHandler() {
    }
}
