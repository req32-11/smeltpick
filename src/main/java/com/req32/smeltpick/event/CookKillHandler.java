package com.req32.smeltpick.event;

import java.util.Optional;

import com.req32.smeltpick.SmeltPickEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * 「火烧」附魔：拿带这个附魔的武器把牛羊猪、蘑菇牛打死，掉出来的生肉直接变成熟肉。
 *
 * <p>实现上不真的点火，只是把掉落物按熔炉配方烤一遍，所以生牛肉→熟牛肉、
 * 生猪排→熟猪排、生羊肉→熟羊肉都对得上；没有熔炉配方的掉落（皮革、羊毛、蘑菇）
 * 原样保留。附魔本身是 JSON 数据驱动的，见 data/smeltpick/enchantment/cook_kill.json。</p>
 */
public final class CookKillHandler {

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player)) {
            return;
        }

        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) {
            return;
        }

        ItemStack weapon = player.getMainHandItem();
        if (weapon.isEmpty()) {
            return;
        }

        ItemEnchantments enchantments =
                weapon.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        // 用 get() 而不是 getOrThrow()：数据包没加载时打怪也不会崩服
        var enchantRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> cookKill =
                enchantRegistry.get(SmeltPickEnchantments.COOK_KILL);
        if (cookKill.isEmpty() || enchantments.getLevel(cookKill.get()) <= 0) {
            return;
        }

        for (ItemEntity drop : event.getDrops()) {
            ItemStack raw = drop.getItem();
            if (raw.isEmpty()) {
                continue;
            }
            ItemStack cooked = cook(level, raw);
            if (!cooked.isEmpty()) {
                drop.setItem(cooked);
            }
        }
    }

    /**
     * 26.1.2 没有 {@code getResultItem(RegistryAccess)}，产物走
     * {@code Recipe#assemble(RecipeInput)}，所以拿已知输入直接装配。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static ItemStack cook(ServerLevel level, ItemStack input) {
        RecipeManager recipes = level.getServer().getRecipeManager();
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);

        Optional<RecipeHolder<SmeltingRecipe>> found =
                recipes.getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        if (found.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = ((Recipe) found.get().value()).assemble((RecipeInput) recipeInput);
        if (result.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return result.copyWithCount(result.getCount() * input.getCount());
    }

    private CookKillHandler() {
    }
}
