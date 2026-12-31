package com.achievementeconomy.item;

import com.achievementeconomy.AchievementEconomy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public final class EconomyItems {
    public static final Item COIN = new Item(new Item.Properties().stacksTo(99));
    public static final Item RETURN_TOKEN = new Item(new Item.Properties().stacksTo(1));
    private EconomyItems() {}
    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(AchievementEconomy.MOD_ID, "coin"), COIN);
        Registry.register(BuiltInRegistries.ITEM, Identifier.fromNamespaceAndPath(AchievementEconomy.MOD_ID, "return_token"), RETURN_TOKEN);
    }
}
