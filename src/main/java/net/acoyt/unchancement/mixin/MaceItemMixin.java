package net.acoyt.unchancement.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.item.MaceItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author AcoYT
 */
@Mixin(value = MaceItem.class, priority = 1500)
public class MaceItemMixin {
    @TargetHandler(
            mixin = "moriyashiine.enchancement.mixin.config.rebalanceequipment.MaceItemMixin",
            name = "enchancement$rebalanceEquipment"
    )
    @ModifyExpressionValue(
            method = "@MixinSquared:Handler",
            at = @At(
                    value = "FIELD",
                    target = "Lmoriyashiine/enchancement/common/ModConfig;rebalanceEquipment:Z"
            )
    )
    private static boolean unchancement$unbalancedMace(boolean original) {
        return false;
    }
}
