package net.tobin.moosecraft.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.tobin.moosecraft.entity.ModEntities;

import java.util.Comparator;

public class ModCommands {
    public static void registerModCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("shed")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(context -> {
                            var source = context.getSource();
                            var world = source.getWorld();
                            var position = source.getPosition();
                            var moose = world.getEntitiesByType(
                                            ModEntities.MOOSE,
                                            new Box(
                                                    position.x - 64, position.y - 64, position.z - 64,
                                                    position.x + 64, position.y + 64, position.z + 64
                                            ),
                                            candidate -> !candidate.isBaby()
                                    ).stream()
                                    .min(Comparator.comparingDouble(candidate ->
                                            candidate.squaredDistanceTo(position)))
                                    .orElse(null);

                            if (moose == null) {
                                source.sendError(Text.literal("No moose within 64 blocks."));
                                return 0;
                            }

                            boolean shedding = moose.toggleAntlersForDebug();

                            return 1;
                        })));
    }
}
