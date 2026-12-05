package com.req32.smeltpick;

import com.req32.smeltpick.event.CookKillHandler;
import com.req32.smeltpick.event.SmeltDropHandler;
import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(SmeltPick.MOD_ID)
public final class SmeltPick {

    public static final String MOD_ID = "smeltpick";

    public SmeltPick(IEventBus modEventBus) {
        modEventBus.addListener((BuildCreativeModeTabContentsEvent event) -> buildCreativeTab(event));
        NeoForge.EVENT_BUS.register(SmeltDropHandler.class);
        NeoForge.EVENT_BUS.register(CookKillHandler.class);
    }

    /**
     * 创造模式物品栏（材料页）里放两本附魔书：熔炼、火烧，便于直接拿。
     */
    private static void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        // 整个方法兜住：创造栏构建期间任何异常都会把游戏带崩在打开背包的那一刻
        try {
            if (event.getTabKey() != CreativeModeTabs.INGREDIENTS) {
                return;
            }

            var parameters = event.getParameters();
            if (parameters == null) {
                return;
            }
            HolderLookup.Provider holders = parameters.holders();
            if (holders == null) {
                return;
            }

            addEnchantedBook(event, holders, SmeltPickEnchantments.AUTO_SMELT);
            addEnchantedBook(event, holders, SmeltPickEnchantments.COOK_KILL);
        } catch (RuntimeException ignored) {
            // 宁可少一本书，也不能让创造模式物品栏构建失败
        }
    }

    private static void addEnchantedBook(BuildCreativeModeTabContentsEvent event,
                                         HolderLookup.Provider holders,
                                         ResourceKey<Enchantment> key) {
        Optional<Holder.Reference<Enchantment>> maybe =
                holders.lookupOrThrow(Registries.ENCHANTMENT).get(key);
        if (maybe.isEmpty()) {
            return;
        }
        Holder<Enchantment> enchantment = maybe.get();

        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable stored =
                new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(enchantment, 1);
        book.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());

        // 26.1.2 的 tab 内容集合会做重复校验，单参 accept 会同时写父页和搜索页，
        // 搜索页判重时会撞上刚写进父页的自己，直接抛 IllegalArgumentException 把整局带崩。
        // 这里只写父页，并且无论如何不让异常冒出去。
        try {
            event.accept(book, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        } catch (IllegalArgumentException ignored) {
            // 已经存在就当作已加过，绝不让创造栏构建失败
        }
    }
}
