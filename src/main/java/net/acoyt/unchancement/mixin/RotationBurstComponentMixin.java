package net.acoyt.unchancement.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import moriyashiine.enchancement.common.component.entity.RotationBurstComponent;
import moriyashiine.enchancement.common.init.ModSoundEvents;
import moriyashiine.enchancement.common.util.EnchancementUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * @author AcoYT
 */
@Mixin(value = RotationBurstComponent.class, remap = false)
public abstract class RotationBurstComponentMixin {
    @Unique private static final int DEFAULT_DASH_COOLDOWN = 20;

    @Shadow @Final private PlayerEntity obj;
    @Shadow private boolean shouldRefresh;
    @Shadow private int cooldown, wavedashTicks;

    @Shadow public abstract void setCooldown(int cooldown);

    @WrapMethod(method = "canUse")
    public boolean unchancement$canUse(Operation<Boolean> original) {
        return this.cooldown == 0 && !this.obj.isOnGround() && EnchancementUtil.isGroundedOrAirborne(this.obj);
    }

    @WrapMethod(method = "use")
    public void unchancement$use(Operation<Void> original) {
        this.obj.playSound(ModSoundEvents.ENTITY_GENERIC_DASH, 1, 1);
        Vec3d velocity = obj.getRotationVector().normalize().multiply(1.1);
        this.obj.setVelocity(velocity.getX(), velocity.getY(), velocity.getZ());
        this.obj.fallDistance = 0;
        this.setCooldown(DEFAULT_DASH_COOLDOWN);
        this.shouldRefresh = false;
        this.wavedashTicks = 3;
    }

    @WrapMethod(method = "reset")
    public void unchancement$reset(Operation<Void> original) {
        this.setCooldown(DEFAULT_DASH_COOLDOWN);
        this.shouldRefresh = false;
    }
}
