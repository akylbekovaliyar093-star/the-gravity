package ru.plank.thegravity;

import net.minecraftforge.event.tick.ServerTickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraft.server.MinecraftServer;

@Mod(TheGravity.MOD_ID)
public final class TheGravity {
    public static final String MOD_ID = "thegravity";
    private static final long TICKS_PER_MINUTE = 20L * 60L;
    private long ticks;

    public TheGravity(FMLJavaModLoadingContext context) {
        ServerTickEvent.Post.BUS.addListener(this::onServerTick);
    }

    private void onServerTick(ServerTickEvent.Post event) {
        if (++ticks < TICKS_PER_MINUTE) {
            return;
        }
        ticks = 0;

        MinecraftServer server = event.getServer();
        for (var level : server.getAllLevels()) {
            GravityEngine.applyToLoadedPlayerAreas(level);
        }
    }
}
