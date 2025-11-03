package scorpio4938.myctl;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scorpio4938.myctl.command.FreezeCommand;
import scorpio4938.myctl.command.UnfreezeCommand;

public class MyCtl implements ModInitializer {
    public static final String MOD_ID = "my-ctl";

    // This logger is used to write text to the console and the log file.
    // It is considered best practice to use your mod id as the logger's name.
    // That way, it's clear which mod wrote info, warnings, and errors.
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Register all commands
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            FreezeCommand.register(dispatcher);
            UnfreezeCommand.register(dispatcher);
        });

        // Handle world ticks for maintaining frozen states
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            // 'world' is already ServerWorld — no cast needed
            TimeManager.onWorldTick(world);
            WeatherManager.onWorldTick(world);
        });

        LOGGER.info("Hello Fabric my-ctl world!");
    }
}