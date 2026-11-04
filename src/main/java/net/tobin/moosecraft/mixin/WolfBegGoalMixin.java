package net.tobin.moosecraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.ai.goal.WolfBegGoal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.tobin.moosecraft.util.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mixin that makes wolves beg for any item in the wolf_tameable tag instead of just bones.
 */
@Mixin(WolfBegGoal.class)
    public class WolfBegGoalMixin {

        @WrapOperation(
                method = "isAttractive",
                at = @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"
                )
        )
        private boolean moosecraft$useTameableTag(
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