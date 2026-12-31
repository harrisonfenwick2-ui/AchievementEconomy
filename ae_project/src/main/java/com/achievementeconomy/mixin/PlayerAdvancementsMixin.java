package com.achievementeconomy.mixin;

import com.achievementeconomy.economy.CoinEconomy;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @Shadow @Final private ServerPlayer player;
    @Shadow public abstract net.minecraft.advancements.AdvancementProgress getOrStartProgress(AdvancementHolder advancement);

    @Inject(method = "award", at = @At("RETURN"))
    private void achievementEconomy$reward(AdvancementHolder advancement, String criterionName, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() == null || !cir.getReturnValue()) return;
        if (!this.getOrStartProgress(advancement).isDone()) return;
        String id = advancement.id().getPath();
        CoinEconomy.award(player, rewardFor(id), id.replace('_', ' '));
    }

    private static int rewardFor(String id) {
        String s = id.toLowerCase();
        if (s.contains("dragon") || s.contains("elytra") || s.contains("wither") || s.contains("warden") || s.contains("netherite") || s.contains("end_city") || s.contains("ancient_city")) return 500;
        if (s.contains("nether") || s.contains("end") || s.contains("raid") || s.contains("adventure") || s.contains("monsters") || s.contains("balanced_diet") || s.contains("two_birds")) return 200;
        if (s.contains("diamond") || s.contains("enchant") || s.contains("villager") || s.contains("trade") || s.contains("breed") || s.contains("husbandry")) return 100;
        if (s.equals("root") || s.contains("story") || s.contains("mine_stone") || s.contains("upgrade_tools")) return 25;
        return 50;
    }
}
