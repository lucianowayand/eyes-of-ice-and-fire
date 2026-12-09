package io.github.lucianowayand.eyesoficeandfire;

import io.github.lucianowayand.eyesoficeandfire.registry.EyesOfIceAndFireItemsInit;
import io.github.lucianowayand.eyesoficeandfire.server.NestCommands;
import io.github.lucianowayand.eyesoficeandfire.server.NestChunkScanner;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(EyesOfIceAndFire.MOD_ID)
public class EyesOfIceAndFire {
    public static final String MOD_ID = "eyesoficeandfire";

    public EyesOfIceAndFire() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EyesOfIceAndFireConfig.SPEC);
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> EyesOfIceAndFireClient::registerConfigScreen);
        EyesOfIceAndFireItemsInit.register(bus);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.addListener(NestCommands::register);
        MinecraftForge.EVENT_BUS.addListener(NestChunkScanner::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(NestChunkScanner::onServerStopping);
    }
}
