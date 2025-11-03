package scorpio4938.myctl;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.GameRules;

/**
 * Manages time freezing functionality for the server world.
 * Handles freezing time to specific values and unfreezing to allow normal progression.
 */
public class TimeManager {
    // Track if time is currently frozen
    private static boolean timeFrozen = false;
    // Store the frozen time value
    private static long frozenTime = 0;

    /**
     * Freeze time to the specified value.
     * Disables daylight cycle and sets the world time.
     */
    public static void freezeTime(ServerWorld world, long time) {
        timeFrozen = true;
        frozenTime = time;
        // Disable daylight cycle to prevent time progression
        world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, world.getServer());
        world.setTimeOfDay(time);
    }

    /**
     * Unfreeze time and restore normal daylight cycle.
     */
    public static void unfreezeTime(ServerWorld world) {
        timeFrozen = false;
        world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, world.getServer());
    }

    /**
     * Handle world tick to maintain frozen time state.
     */
    public static void onWorldTick(ServerWorld world) {
        if (timeFrozen) {
            world.setTimeOfDay(frozenTime);
        }
    }

    /**
     * Check if time is currently frozen.
     */
    public static boolean isTimeFrozen() {
        return timeFrozen;
    }
}
