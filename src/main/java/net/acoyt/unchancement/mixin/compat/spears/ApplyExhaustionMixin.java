package net.acoyt.unchancement.mixin.compat.spears;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.notunanancyowen.spears.enchantmentfx.ApplyExhaustion;
import net.acoyt.acornlib.impl.util.Util;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author AcoYT
 */
@Mixin(ApplyExhaustion.class)
public abstract class ApplyExhaustionMixin {
    @WrapOperation(
            method = "apply",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;addExhaustion(F)V"
            )
    )
    private void unchancement$dontExhaustIfAdvantages(PlayerEntity instance, float exhaustion, Operation<Void> original) {
        if (Util.hasAdvantages(instance)) return;
        original.call(instance, exhaustion);
    }
}
