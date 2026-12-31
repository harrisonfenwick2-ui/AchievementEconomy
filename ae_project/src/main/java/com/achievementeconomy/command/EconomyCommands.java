package com.achievementeconomy.command;

import com.achievementeconomy.economy.CoinEconomy;
import com.achievementeconomy.item.EconomyItems;
import com.achievementeconomy.market.MarketManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class EconomyCommands {
    private EconomyCommands() {}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("coins").executes(ctx -> {
            ServerPlayer p = ctx.getSource().getPlayerOrException();
            p.sendSystemMessage(Component.literal("§6Your balance: §e" + CoinEconomy.balance(p) + " coins")); return 1;
        }));
        dispatcher.register(Commands.literal("market").executes(ctx -> enter(ctx.getSource().getPlayerOrException()))
            .then(Commands.literal("return").executes(ctx -> leave(ctx.getSource().getPlayerOrException()))));
    }
    private static int enter(ServerPlayer player) {
        ServerLevel market = MarketManager.getMarket(player.getServer());
        if (market == null) { player.sendSystemMessage(Component.literal("§cMarketplace dimension could not be loaded. Check that the world was created with the mod installed.")); return 0; }
        if (!player.level().dimension().equals(MarketManager.MARKET)) saveReturnToken(player);
        MarketManager.prepare(market);
        player.teleportTo(market, 0.5, 7.1, 0.5, player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("§6Welcome to the Marketplace! §7Trade with the specialist villagers."));
        return 1;
    }
    private static void saveReturnToken(ServerPlayer player) {
        ItemStack token = findToken(player);
        if (token == ItemStack.EMPTY) { token = new ItemStack(EconomyItems.RETURN_TOKEN); if (!player.getInventory().add(token)) player.drop(token, false); }
        CompoundTag tag = new CompoundTag();
        tag.putString("dimension", player.level().dimension().location().toString());
        tag.putDouble("x", player.getX()); tag.putDouble("y", player.getY()); tag.putDouble("z", player.getZ());
        tag.putFloat("yaw", player.getYRot()); tag.putFloat("pitch", player.getXRot());
        token.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    private static ItemStack findToken(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) if (stack.is(EconomyItems.RETURN_TOKEN)) return stack;
        for (ItemStack stack : player.getInventory().offhand) if (stack.is(EconomyItems.RETURN_TOKEN)) return stack;
        return ItemStack.EMPTY;
    }
    private static int leave(ServerPlayer player) {
        ItemStack token = findToken(player);
        if (token == ItemStack.EMPTY || !token.has(DataComponents.CUSTOM_DATA)) { player.sendSystemMessage(Component.literal("§cNo return location saved. Use /market first.")); return 0; }
        CompoundTag tag = token.get(DataComponents.CUSTOM_DATA).copyTag();
        String dimension = tag.getString("dimension");
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, Identifier.parse(dimension));
        ServerLevel destination = player.getServer().getLevel(key);
        if (destination == null) { player.sendSystemMessage(Component.literal("§cYour saved return dimension is unavailable.")); return 0; }
        player.teleportTo(destination, tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"), tag.getFloat("yaw"), tag.getFloat("pitch"));
        token.shrink(1);
        player.sendSystemMessage(Component.literal("§aReturned to your saved location."));
        return 1;
    }
}
