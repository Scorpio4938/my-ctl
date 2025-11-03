package scorpio4938.myctl.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import scorpio4938.myctl.TimeManager;
import scorpio4938.myctl.WeatherManager;

/**
 * Handles all freeze-related commands.
 */
public class FreezeCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("freeze")
                .then(CommandManager.literal("time")
                        // No arguments: freeze to current time
                        .executes(FreezeCommand::freezeCurrentTime)
                        // Literal suggestions for common times
                        .then(CommandManager.literal("day")
                                .executes(ctx -> freezeToTime(ctx, 1000, "day")))
                        .then(CommandManager.literal("noon")
                                .executes(ctx -> freezeToTime(ctx, 6000, "noon")))
                        .then(CommandManager.literal("sunset")
                                .executes(ctx -> freezeToTime(ctx, 12000, "sunset")))
                        .then(CommandManager.literal("night")
                                .executes(ctx -> freezeToTime(ctx, 14000, "night")))
                        .then(CommandManager.literal("midnight")
                                .executes(ctx -> freezeToTime(ctx, 18000, "midnight")))
                        // Numeric time parameter (still available)
                        .then(CommandManager.argument("time", LongArgumentType.longArg())
                                .executes(FreezeCommand::freezeNumericTime)
                        )
                )
                .then(CommandManager.literal("weather")
                        .executes(FreezeCommand::freezeCurrentWeather)
                )
        );
    }

    private static int freezeCurrentTime(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();

        long currentTime = world.getTimeOfDay() % 24000;
        TimeManager.freezeTime(world, currentTime);

        source.sendFeedback(() -> Text.literal("Time frozen to current time: " + currentTime), true);
        return 1;
    }

    private static int freezeToTime(CommandContext<ServerCommandSource> context, long time, String timeName) {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();

        TimeManager.freezeTime(world, time);
        source.sendFeedback(() -> Text.literal("Time frozen to: " + timeName + " (" + time + ")"), true);
        return 1;
    }

    private static int freezeNumericTime(CommandContext<ServerCommandSource> context) {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();

        long time = LongArgumentType.getLong(context, "time") % 24000;
        if (time < 0) time += 24000; // handle negative mod correctly

        TimeManager.freezeTime(world, time);
        long finalTime = time;
        source.sendFeedback(() -> Text.literal("Time frozen to: " + finalTime), true);
        return 1;
    }

    private static int freezeCurrentWeather(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();

        WeatherManager.freezeWeather(world);

        String weatherStatus = world.isThundering() ? "thunder" : (world.isRaining() ? "rain" : "clear");
        source.sendFeedback(() -> Text.literal("Weather frozen to current state: " + weatherStatus), true);
        return 1;
    }
}
