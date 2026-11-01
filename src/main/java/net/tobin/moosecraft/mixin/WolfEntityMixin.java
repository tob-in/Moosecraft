package net.tobin.moosecraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.tobin.moosecraft.util.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WolfEntity.class)
public class WolfEntityMixin {

@WrapOperation(
        method = "interactMob",
        at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"
        )
)
private boolean moosemod$useTameableTag(
        ItemStack stack,
        Item item,
        Operation<Boolean> original
) {
    if (item == Items.BONE) {
        return stack.isIn(ModTags.Items.WOLF_TAMEABLE);
    }

    return original.call(stack, item);
    }
}