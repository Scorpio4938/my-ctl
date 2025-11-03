package scorpio4938.myctl.command;

import com.mojang.brigadier.CommandDispatcher;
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
                        .executes(FreezeCommand::freezeCurrentTime)
                        .then(CommandManager.argument("time", StringArgumentType.string())
                                .executes(FreezeCommand::freezeSpecificTime)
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

    private static int freezeSpecificTime(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        String timeInput = context.getArgument("time", String.class).toLowerCase();
        ServerWorld world = source.getWorld();

        long time;
        switch (timeInput) {
            case "day":
                time = 1000;
                break;
            case "noon":
                time = 6000;
                break;
            case "night":
                time = 14000;
                break;
            case "midnight":
                time = 18000;
                break;
            default:
                try {
                    time = Long.parseLong(timeInput) % 24000;
                } catch (NumberFormatException e) {
                    source.sendError(Text.literal("Invalid time. Use: day, noon, night, midnight, or a number"));
                    return 0;
                }
        }

        TimeManager.freezeTime(world, time);
        source.sendFeedback(() -> Text.literal("Time frozen to: " + timeInput + " (" + time + ")"), true);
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
