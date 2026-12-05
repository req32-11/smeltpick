package com.req32.smeltpick;

import com.req32.smeltpick.event.SmeltDropHandler;
import java.util.Optional;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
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
    }

    /**
     * 创造模式物品栏（材料页）里放一本带熔炼附魔的附魔书，便于直接拿。
     */
    private static void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.INGREDIENTS) {
            return;
        }

        var holders = event.getParameters().holders();
        if (holders == null) {
            return;
        }

        Optional<Holder.Reference<Enchantment>> maybe =
                holders.lookupOrThrow(Registries.ENCHANTMENT).get(SmeltPickEnchantments.AUTO_SMELT);
        if (maybe.isEmpty()) {
            return;
        }
        Holder<Enchantment> enchantment = maybe.get();

        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable stored =
                new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        stored.set(enchantment, 1);
        book.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());

        event.accept(book);
    }
}
