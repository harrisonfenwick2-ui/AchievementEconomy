package com.achievementeconomy;

import com.achievementeconomy.item.EconomyItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class AchievementEconomyClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(AchievementEconomy.MOD_ID, "coin_hud"), (graphics, tickCounter) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.options.hideGui) return;
            int coins = client.player.getInventory().countItem(EconomyItems.COIN);
            String text = "COINS  " + coins;
            int width = client.font.width(text) + 16;
            int x = graphics.guiWidth() - width - 8;
            graphics.fill(x, 8, x + width, 25, 0xAA17130D);
            graphics.fill(x, 8, x + 2, 25, 0xFFFFC83D);
            graphics.drawString(client.font, Component.literal(text), x + 8, 13, 0xFFFFD45A, true);
        });
    }
}
