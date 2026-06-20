package net.acoyt.unchancement.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import net.acoyt.acornlib.impl.util.Util;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * @author sisby-folk
 * Modified by AcoYT
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final MinecraftClient client;
    @Unique private boolean enchancement$validBlock = false;
    @Unique private boolean enchancement$validEntity = false;

    @ModifyVariable(
            method = "findCrosshairTarget",
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target = "Lnet/minecraft/util/hit/HitResult;getPos()Lnet/minecraft/util/math/Vec3d;"
            ),
            ordinal = 0
    )
    private HitResult unchancement$cacheReach(HitResult hitResult, Entity camera, double blockInteractionRange, double entityInteractionRange, float tickDelta) {
        this.enchancement$validBlock = this.hasAdvantages()
                && hitResult.getType() == HitResult.Type.BLOCK
                && hitResult instanceof BlockHitResult blockHitResult
                && this.client.world.getBlockState(blockHitResult.getBlockPos()).getCollisionShape(this.client.world, blockHitResult.getBlockPos()).isEmpty();

        return hitResult;
    }

    @ModifyReceiver(
            method = "findCrosshairTarget",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/hit/HitResult;getType()Lnet/minecraft/util/hit/HitResult$Type;"
            )
    )
    private HitResult unchancement$treatTransparentAsMissed(HitResult instance) {
        return this.hasAdvantages() && this.enchancement$validBlock
                ? BlockHitResult.createMissed(instance.getPos(), Direction.EAST, BlockPos.ofFloored(instance.getPos()))
                : instance;
    }

    @ModifyVariable(
            method = "findCrosshairTarget",
            at = @At(
                    value = "INVOKE_ASSIGN",
                    target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"
            ),
            ordinal = 0
    )
    private EntityHitResult unchancement$checkEntityValid(EntityHitResult hitResult, Entity camera, double blockInteractionRange, double entityInteractionRange, float tickDelta) {
        Entity hitEntity = hitResult == null ? null : hitResult.getEntity();
        this.enchancement$validEntity = this.hasAdvantages()
                && hitEntity != null
                && this.client.player != null
                && this.client.player.getMainHandStack().contains(DataComponentTypes.ATTRIBUTE_MODIFIERS)
                && this.client.getCameraEntity().getPos().squaredDistanceTo(hitEntity.getPos()) < MathHelper.square(entityInteractionRange)
                && hitEntity instanceof LivingEntity
                && !hitEntity.isSpectator()
                && hitEntity.isAttackable()
                && !hitEntity.equals(this.client.player.getVehicle());

        return hitResult;
    }

    @ModifyVariable(
            method = "findCrosshairTarget",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/Vec3d;squaredDistanceTo(Lnet/minecraft/util/math/Vec3d;)D",
                    ordinal = 1
            ),
            ordinal = 4
    )
    private double unchancement$ignoreBlockHit(double original) {
        return this.hasAdvantages() && this.enchancement$validBlock && this.enchancement$validEntity ? Double.MAX_VALUE : original;
    }

    @Unique
    private boolean hasAdvantages() {
        return Util.hasAdvantages(this.client.player);
    }
}
