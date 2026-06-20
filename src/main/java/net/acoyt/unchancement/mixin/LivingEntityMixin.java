package net.acoyt.unchancement.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.acoyt.unchancement.impl.cca.GlideComponent;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyExpressionValue(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z",
                    ordinal = 0
            )
    )
    private boolean enchancement$glide(boolean original) {
        return original || GlideComponent.KEY.get(this).isGliding();
    }

    @ModifyExpressionValue(
            method = "tickMovement",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;hasStatusEffect(Lnet/minecraft/registry/entry/RegistryEntry;)Z",
                    ordinal = 0
            )
    )
    private boolean enchancement$glide2(boolean original) {
        return original || GlideComponent.KEY.get(this).isGliding();
    }
}
