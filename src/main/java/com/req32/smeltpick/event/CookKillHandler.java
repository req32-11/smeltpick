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
        // 只认玩家亲手挥武器那一下：
        // 近战伤害的 directEntity 就是玩家本人，而摔落/岩浆/窒息这些干脆不带实体，
        // 弓箭和投掷物的 directEntity 是那支箭/那个投掷物、只有 causingEntity 记着射手，
        // 所以这里比对两者，天然把射箭和“砍一刀之后自己摔死”都排掉。
        // 火烧开关关掉后，原样掉生肉
        if (!com.req32.smeltpick.config.SmeltPickConfig.cookKillEnabled()) {
            return;
        }

        Entity direct = event.getSource().getDirectEntity();
        Entity causing = event.getSource().getEntity();
        if (!(direct instanceof Player player) || causing != player) {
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
        if (cookKill.isEmpty()) {
            return;
        }
        int cookLevel = enchantments.getLevel(cookKill.get());
        if (cookLevel <= 0) {
            return;
        }

        // 烧熟的份数，用来结算“熔炉经验”
        int cookedPortions = 0;

        for (ItemEntity drop : event.getDrops()) {
            ItemStack raw = drop.getItem();
            if (raw.isEmpty()) {
                continue;
            }
            ItemStack cooked = cook(level, raw, cookLevel);
            if (!cooked.isEmpty()) {
                drop.setItem(cooked);
                cookedPortions += cooked.getCount();
            }
        }

        // 熔炉烧东西是给经验的（生牛肉 0.35/份），这里按“每份熟食 1 点”简化结算：
        // 0.35 直接取整会变成 0，玩家会以为没生效；1 点既看得见又不会刷爆。
        // 火烧 II 熟食翻倍，经验也自然跟着翻倍。
        if (cookedPortions > 0) {
            player.giveExperiencePoints(cookedPortions);
        }
    }

    /**
     * 26.1.2 没有 {@code getResultItem(RegistryAccess)}，产物走
     * {@code Recipe#assemble(RecipeInput)}，所以拿已知输入直接装配。
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static ItemStack cook(ServerLevel level, ItemStack input, int multiplier) {
        RecipeManager recipes = level.getServer().getRecipeManager();
        // 传副本：个别第三方配方的 assemble 会顺手改动输入栈，直接传掉落物本体有被改坏的风险
        SingleRecipeInput recipeInput = new SingleRecipeInput(input.copyWithCount(1));

        Optional<RecipeHolder<SmeltingRecipe>> found =
                recipes.getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        if (found.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = ((Recipe) found.get().value()).assemble((RecipeInput) recipeInput);
        if (result.isEmpty()) {
            return ItemStack.EMPTY;
        }
        // 钳到 64，避免结果数 × 堆叠数超过一个栈上限
        // 火烧 II = 熟食翻倍，I = 原样 1:1
        long total = (long) result.getCount() * Math.max(1, input.getCount()) * Math.max(1, multiplier);
        return result.copyWithCount((int) Math.max(1, Math.min(64, total)));
    }

    private CookKillHandler() {
    }
}
