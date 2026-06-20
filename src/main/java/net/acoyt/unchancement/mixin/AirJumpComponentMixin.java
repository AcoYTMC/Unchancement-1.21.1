package net.acoyt.unchancement.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import moriyashiine.enchancement.api.event.MultiplyMovementSpeedEvent;
import moriyashiine.enchancement.common.component.entity.AirJumpComponent;
import moriyashiine.enchancement.common.component.entity.LightningDashComponent;
import moriyashiine.enchancement.common.enchantment.effect.AirJumpEffect;
import moriyashiine.enchancement.common.init.ModEntityComponents;
import moriyashiine.enchancement.common.init.ModSoundEvents;
import net.acoyt.unchancement.impl.util.UnUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * @author AcoYT
 */
@Mixin(value = AirJumpComponent.class, remap = false)
public abstract class AirJumpComponentMixin {
    @Shadow @Final private PlayerEntity obj;

    @Shadow private boolean shouldRefresh;

    @Shadow private int cooldown;
    @Shadow private int jumpCooldown;
    @Shadow private int jumpsLeft;
    @Shadow private int ticksInAir;

    @Shadow private int maxJumps;

    @Shadow protected abstract void setCooldown(int cooldown);

    @WrapMethod(method = "canUse")
    public boolean unchancement$canUse(Operation<Boolean> original) {
        return original.call();
        //return jumpCooldown == 0 && jumpsLeft > 0 && ticksInAir >= 5 && !obj.isOnGround() && UnUtil.isGroundedOrAirborne(obj);
    }

    @WrapMethod(method = "use")
    public void unchancement$use(Operation<Void> original) {
        if (cooldown == 0 || jumpsLeft == maxJumps) {
            setCooldown(AirJumpEffect.getChargeCooldown(obj));
        }

        shouldRefresh = false;
        jumpCooldown = AirJumpEffect.getJumpCooldown(obj);
        jumpsLeft--;

        obj.setVelocity(obj.getVelocity().getX(), MultiplyMovementSpeedEvent.getJumpStrength(obj, AirJumpEffect.getAirJumpStrength(obj)), obj.getVelocity().getZ());

        if (obj.isSprinting()) {
            float rad = (float) Math.toRadians(obj.getYaw());
            obj.addVelocityInternal(new Vec3d(-MathHelper.sin(rad) * 0.2, 0, MathHelper.cos(rad) * 0.2));
        }

        obj.playSound(ModSoundEvents.ENTITY_GENERIC_AIR_JUMP, 1, 1);
        obj.emitGameEvent(GameEvent.ENTITY_ACTION);

        obj.onLanding();
        ModEntityComponents.LIGHTNING_DASH.maybeGet(obj).ifPresent(LightningDashComponent::cancel);
    }
}
