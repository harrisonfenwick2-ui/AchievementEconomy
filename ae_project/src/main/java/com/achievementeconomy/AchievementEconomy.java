package com.achievementeconomy;

import com.achievementeconomy.command.EconomyCommands;
import com.achievementeconomy.item.EconomyItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AchievementEconomy implements ModInitializer {
    public static final String MOD_ID = "achievement_economy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override public void onInitialize() {
        EconomyItems.register();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> EconomyCommands.register(dispatcher));
        LOGGER.info("Achievement Economy 1.0 initialised");
    }
}
