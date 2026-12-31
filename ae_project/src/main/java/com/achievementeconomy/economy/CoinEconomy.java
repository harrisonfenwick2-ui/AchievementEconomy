package com.achievementeconomy.economy;

import com.achievementeconomy.item.EconomyItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class CoinEconomy {
    private CoinEconomy() {}
    public static int balance(ServerPlayer player) { return player.getInventory().countItem(EconomyItems.COIN); }
    public static void award(ServerPlayer player, int amount, String advancementName) {
        int remaining = amount;
        while (remaining > 0) {
            int stackSize = Math.min(99, remaining);
            ItemStack coins = new ItemStack(EconomyItems.COIN, stackSize);
            if (!player.getInventory().add(coins)) player.drop(coins, false);
            remaining -= stackSize;
        }
        player.sendSystemMessage(Component.literal("§6+" + amount + " coins §7for completing §f" + advancementName));
    }
}
