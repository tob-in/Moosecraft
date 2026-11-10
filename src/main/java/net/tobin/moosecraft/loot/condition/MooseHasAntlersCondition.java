package net.tobin.moosecraft.loot.condition;

import com.mojang.serialization.MapCodec;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.entity.custom.MooseEntity;

/**
 * Loot condition that checks if a moose has antlers.
 */
public record MooseHasAntlersCondition() implements LootCondition {

    public static final MapCodec<MooseHasAntlersCondition> CODEC =
            MapCodec.unit(MooseHasAntlersCondition::new);

    public static final LootConditionType TYPE =
            new LootConditionType(CODEC);

    public static void register() {
        Registry.register(
                Registries.LOOT_CONDITION_TYPE,
                Identifier.of(Moosecraft.MOD_ID, "moose_has_antlers"),
                TYPE
        );
    }

    @Override
    public LootConditionType getType() {
        return TYPE;
    }

    @Override
    public boolean test(LootContext context) {
        return context.get(LootContextParameters.THIS_ENTITY) instanceof MooseEntity moose
                && moose.hasAntlers();
    }
}