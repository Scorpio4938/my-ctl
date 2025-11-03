package scorpio4938.myctl;

import net.minecraft.server.world.ServerWorld;

/**
 * Manages weather freezing functionality for the server world.
 * Handles freezing current weather state and unfreezing to allow normal weather changes.
 */
public class WeatherManager {
    // Track if weather is currently frozen
    private static boolean weatherFrozen = false;
    // Store the frozen weather state
    private static boolean frozenRaining = false;
    private static boolean frozenThundering = false;

    /**
     * Freeze weather to the current world state.
     * Records current rain and thunder state.
     */
    public static void freezeWeather(ServerWorld world) {
        weatherFrozen = true;
        frozenRaining = world.isRaining();
        frozenThundering = world.isThundering();
        // Set weather to current state with very long duration to prevent natural changes
        world.setWeather(1000000, 1000000, frozenRaining, frozenThundering);
    }

    /**
     * Unfreeze weather and restore normal weather cycle.
     */
    public static void unfreezeWeather(ServerWorld world) {
        weatherFrozen = false;
        // Reset weather with normal durations to allow natural changes
        world.setWeather(0, 0, false, false);
    }

    /**
     * Handle world tick to maintain frozen weather state.
     */
    public static void onWorldTick(ServerWorld world) {
        if (weatherFrozen) {
            // Continuously reset weather to maintain frozen state
            world.setWeather(1000000, 1000000, frozenRaining, frozenThundering);
        }
    }

    /**
     * Check if weather is currently frozen.
     */
    public static boolean isWeatherFrozen() {
        return weatherFrozen;
    }
}
