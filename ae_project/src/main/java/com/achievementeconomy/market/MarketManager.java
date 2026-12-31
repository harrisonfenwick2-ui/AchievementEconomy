package com.achievementeconomy.market;

import com.achievementeconomy.item.EconomyItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.phys.AABB;
import java.util.List;

public final class MarketManager {
    public static final ResourceKey<net.minecraft.world.level.Level> MARKET = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("achievement_economy", "marketplace"));
    private MarketManager() {}

    public static ServerLevel getMarket(MinecraftServer server) { return server.getLevel(MARKET); }

    public static void prepare(ServerLevel level) {
        // Build a compact central plaza with six clearly marked merchant stalls.
        for (int x=-12; x<=12; x++) for (int z=-12; z<=12; z++) {
            level.setBlockAndUpdate(new BlockPos(x, 6, z), (Math.abs(x) <= 2 || Math.abs(z) <= 2) ? net.minecraft.world.level.block.Blocks.POLISHED_ANDESITE.defaultBlockState() : net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState());
        }
        stall(level, -8, 7, -5, Items.BARREL); stall(level, 0, 7, -8, Items.BARREL); stall(level, 8, 7, -5, Items.BARREL);
        stall(level, -8, 7, 5, Items.BARREL); stall(level, 0, 7, 8, Items.BARREL); stall(level, 8, 7, 5, Items.BARREL);
        spawnMerchant(level, "Builder", -8.5, 7, -3.5, List.of(Items.STONE, Items.COBBLESTONE, Items.OAK_PLANKS, Items.GLASS, Items.BRICKS, Items.OBSIDIAN, Items.WHITE_WOOL, Items.SAND, Items.TERRACOTTA));
        spawnMerchant(level, "Miner", 0.5, 7, -6.5, List.of(Items.COAL, Items.RAW_IRON, Items.IRON_INGOT, Items.RAW_GOLD, Items.GOLD_INGOT, Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.REDSTONE, Items.ANCIENT_DEBRIS, Items.NETHERITE_INGOT));
        spawnMerchant(level, "Farmer", 8.5, 7, -3.5, List.of(Items.WHEAT, Items.BREAD, Items.CARROT, Items.POTATO, Items.APPLE, Items.GOLDEN_CARROT, Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.PUMPKIN, Items.MELON, Items.SUGAR_CANE));
        spawnMerchant(level, "Blacksmith", -8.5, 7, 7.5, List.of(Items.IRON_PICKAXE, Items.DIAMOND_PICKAXE, Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.SHIELD, Items.BOW, Items.CROSSBOW, Items.IRON_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.ELYTRA));
        spawnMerchant(level, "Redstone Engineer", 0.5, 7, 10.5, List.of(Items.REDSTONE, Items.REPEATER, Items.COMPARATOR, Items.PISTON, Items.STICKY_PISTON, Items.OBSERVER, Items.HOPPER, Items.DISPENSER, Items.DROPPER, Items.REDSTONE_LAMP, Items.TNT));
        spawnMerchant(level, "Relic Keeper", 8.5, 7, 7.5, List.of(Items.ENDER_PEARL, Items.BLAZE_ROD, Items.NETHER_STAR, Items.TOTEM_OF_UNDYING, Items.SHULKER_BOX, Items.SHULKER_SHELL, Items.BEACON, Items.TRIDENT, Items.HEART_OF_THE_SEA, Items.DRAGON_BREATH));
    }

    private static void stall(ServerLevel level, int x, int y, int z, Item sign) {
        level.setBlockAndUpdate(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(x, y+1, z), net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(x-1, y, z), net.minecraft.world.level.block.Blocks.SPRUCE_FENCE.defaultBlockState());
        level.setBlockAndUpdate(new BlockPos(x+1, y, z), net.minecraft.world.level.block.Blocks.SPRUCE_FENCE.defaultBlockState());
    }

    private static void spawnMerchant(ServerLevel level, String name, double x, double y, double z, List<Item> stock) {
        AABB search = new AABB(x-1, y-1, z-1, x+1, y+3, z+1);
        if (!level.getEntitiesOfClass(Villager.class, search, v -> v.getCustomName() != null && v.getCustomName().getString().equals(name)).isEmpty()) return;
        Villager villager = EntityType.VILLAGER.create(level, EntitySpawnReason.COMMAND);
        if (villager == null) return;
        villager.setPos(x, y, z);
        villager.setCustomName(Component.literal("§6" + name));
        villager.setCustomNameVisible(true);
        villager.setNoAi(true); villager.setInvulnerable(true); villager.setPersistenceRequired();
        int index=0;
        for (Item item : stock) {
            int price = price(item);
            int amount = Math.min(4, item.getDefaultMaxStackSize());
            if (item == Items.DIAMOND || item == Items.EMERALD || item == Items.NETHERITE_INGOT || item == Items.NETHER_STAR) amount = 1;
            villager.getOffers().add(new MerchantOffer(new ItemStack(EconomyItems.COIN, price), new ItemStack(item, amount), 999999, 0, 0.0f));
            index++;
        }
        level.addFreshEntity(villager);
    }

    private static int price(Item item) {
        if (item == Items.NETHER_STAR || item == Items.ELYTRA || item == Items.TOTEM_OF_UNDYING || item == Items.NETHERITE_INGOT || item == Items.BEACON) return 90;
        if (item == Items.DIAMOND || item == Items.TRIDENT || item == Items.SHULKER_BOX || item == Items.ANCIENT_DEBRIS) return 45;
        if (item == Items.EMERALD || item == Items.GOLD_INGOT || item == Items.IRON_INGOT || item == Items.ENDER_PEARL) return 25;
        if (item == Items.DIAMOND_PICKAXE || item == Items.DIAMOND_SWORD || item == Items.DIAMOND_CHESTPLATE) return 75;
        if (item == Items.REDSTONE || item == Items.COAL || item == Items.WHEAT || item == Items.CARROT || item == Items.POTATO) return 8;
        return 15;
    }
}
