package scorpio4938.myctl.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import scorpio4938.myctl.TimeManager;
import scorpio4938.myctl.WeatherManager;

/**
 * Handles all unfreeze-related commands.
 */
public class UnfreezeCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("unfreeze")
                .then(CommandManager.literal("time")
                        .executes(UnfreezeCommand::unfreezeTime)
                )
                .then(CommandManager.literal("weather")
                        .executes(UnfreezeCommand::unfreezeWeather)
                )
        );
    }

    private static int unfreezeTime(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();

        if (!TimeManager.isTimeFrozen()) {
            source.sendError(Text.literal("Time is not currently frozen"));
            return 0;
        }

        TimeManager.unfreezeTime(world);
        source.sendFeedback(() -> Text.literal("Time unfrozen - normal progression restored"), true);
        return 1;
    }

    private static int unfreezeWeather(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerCommandSource source = context.getSource();
        ServerWorld world = source.getWorld();

        if (!WeatherManager.isWeatherFrozen()) {
            source.sendError(Text.literal("Weather is not currently frozen"));
            return 0;
        }

        WeatherManager.unfreezeWeather(world);
        source.sendFeedback(() -> Text.literal("Weather unfrozen - normal weather cycle restored"), true);
        return 1;
    }
}
