package net.tobin.moosecraft.world;

import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.stateprovider.BlockStateProvider;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.block.ModBlocks;

public class ModConfiguredFeatures {

    public static RegistryKey<ConfiguredFeature<?, ?>> CLOVER_KEY = registerKey("clover");

    public static void bootstrap(Registerable<ConfiguredFeature<?, ?>> context) {

        register(context, CLOVER_KEY, Feature.FLOWER, new RandomPatchFeatureConfig(72, 8, 2, PlacedFeatures.createEntry(Feature.SIMPLE_BLOCK, new SimpleBlockFeatureConfig(BlockStateProvider.of(ModBlocks.CLOVER)))));
    }


    public static RegistryKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return RegistryKey.of(RegistryKeys.CONFIGURED_FEATURE, Identifier.of(Moosecraft.MOD_ID, name));
    }

    private static <FC extends FeatureConfig, F extends Feature<FC>> void register(Registerable<ConfiguredFeature<?, ?>> context,
                                                                                   RegistryKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }

}
