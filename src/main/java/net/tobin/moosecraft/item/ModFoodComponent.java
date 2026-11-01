package net.tobin.moosecraft.item;

import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class ModFoodComponent {

    public static final FoodComponent RAW_MOOSE_MEAT = new FoodComponent.Builder().nutrition(3)
            .saturationModifier(1.8F)
            .statusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 300, 0), 0.4F)
            .build();
    public static final FoodComponent COOKED_MOOSE_MEAT = new FoodComponent.Builder().nutrition(8).saturationModifier(12.8f).build();
}



