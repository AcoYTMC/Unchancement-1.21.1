package net.acoyt.unchancement.impl.cca;

import moriyashiine.enchancement.common.component.entity.LightningDashComponent;
import moriyashiine.enchancement.common.init.ModEntityComponents;
import net.acoyt.unchancement.impl.Unchancement;
import net.acoyt.unchancement.impl.effect.GlideEffect;
import net.acoyt.unchancement.impl.networking.c2s.GlideC2SPayload;
import net.acoyt.unchancement.impl.util.UnUtil;
import net.acoyt.unchancement.impl.util.slib.ParticleAnchor;
import net.acoyt.unchancement.impl.util.slib.SLibClientUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryWrapper;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

/**
 * @author AcoYT
 */
public class GlideComponent implements AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<GlideComponent> KEY = ComponentRegistry.getOrCreate(Unchancement.id("glide"), GlideComponent.class);
    private final LivingEntity living;
    private boolean gliding = false;
    private int airTicks = 0;

    private int minDuration = 0;

    public GlideComponent(LivingEntity living) {
        this.living = living;
    }

    public void sync() {
        KEY.sync(this.living);
    }

    public void tick() {
        this.minDuration = GlideEffect.getMinDuration(this.living);
        if (canGlide()) {
            if (this.gliding) {
                this.living.onLanding();
                ModEntityComponents.LIGHTNING_DASH.maybeGet(this.living).ifPresent(LightningDashComponent::cancel);
            }

            if (this.living.isOnGround()) {
                this.airTicks = 0;
            } else if (this.airTicks < this.minDuration || this.living.jumping) {
                this.airTicks++;
            }
        } else {
            this.gliding = false;
            this.airTicks = 0;
        }
    }

    public void clientTick() {
        this.tick();
        boolean shouldBeGliding = this.living.jumping && this.airTicks >= this.minDuration && this.airTicks <= GlideEffect.getMaxDuration(this.living) && canGlide();
        if (this.gliding != shouldBeGliding && SLibClientUtils.isHost(this.living)) {
            this.gliding = shouldBeGliding;
            GlideC2SPayload.send(this.gliding);
        }

        if (isGliding()) {
            SLibClientUtils.addParticles(this.living, ParticleTypes.SMALL_GUST, 4, ParticleAnchor.BASE);
        }
    }

    public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.gliding = tag.getBoolean("Gliding");
        this.airTicks = tag.getInt("AirTicks");
    }

    public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putBoolean("Gliding", this.gliding);
        tag.putInt("AirTicks", this.airTicks);
    }

    public boolean isGliding() {
        return this.gliding;
    }

    public void setGliding(boolean gliding) {
        this.gliding = gliding;
    }

    public boolean canGlide() {
        return this.minDuration > 0 && UnUtil.isGroundedOrAirborne(this.living);
    }
}
