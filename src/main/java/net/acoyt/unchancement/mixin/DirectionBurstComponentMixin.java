package net.acoyt.unchancement.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import moriyashiine.enchancement.common.component.entity.DirectionBurstComponent;
import moriyashiine.enchancement.common.init.ModSoundEvents;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * @author AcoYT
 */
@Mixin(value = DirectionBurstComponent.class, remap = false)
public abstract class DirectionBurstComponentMixin {
    @Unique private static final int DEFAULT_STRAFE_COOLDOWN = 20;

    @Shadow @Final private PlayerEntity obj;
    @Shadow private int cooldown;

    @Shadow protected abstract void setCooldown(int cooldown);

    @Shadow private boolean shouldRefresh;

    @WrapMethod(method = "canUse")
    public boolean unchancement$canUse(Operation<Boolean> original) {
        return this.cooldown == 0 && !this.obj.isSpectator();
    }

    @WrapMethod(method = "use")
    public void unchancement$use(double velocityX, double velocityZ, Operation<Void> original) {
        double strength = 1.35;
        this.obj.addVelocity(velocityX * strength, 0, velocityZ * strength);
        this.obj.playSound(ModSoundEvents.ENTITY_GENERIC_STRAFE, 1, 1);
        this.obj.setSneaking(false);
        this.setCooldown(DEFAULT_STRAFE_COOLDOWN);
    }

    @WrapMethod(method = "reset")
    public void unchancement$reset(Operation<Void> original) {
        this.setCooldown(DEFAULT_STRAFE_COOLDOWN);
        this.shouldRefresh = true;
    }
}
