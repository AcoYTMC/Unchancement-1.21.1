package net.acoyt.unchancement.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import net.acoyt.acornlib.impl.util.Util;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * @author AcoYT
 */
@Mixin(value = Entity.class, priority = 1500)
public abstract class EntityMixin {
    @TargetHandler(mixin = "moriyashiine.enchancement.mixin.enchantmenteffectcomponenttype.honeytrail.EntityMixin", name = "inHoneySpot")
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true)
    private void unchancement$honeyNotSticky(CallbackInfoReturnable<Boolean> cir) {
        if (Util.hasAdvantages((Entity) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
