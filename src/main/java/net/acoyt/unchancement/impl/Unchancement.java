package net.acoyt.unchancement.impl;

import net.acoyt.unchancement.impl.cca.GlideComponent;
import net.acoyt.unchancement.impl.effect.GlideEffect;
import net.acoyt.unchancement.impl.networking.c2s.GlideC2SPayload;
import net.acoyt.unchancement.impl.networking.s2c.GlideS2CPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author AcoYT
 */
public class Unchancement implements ModInitializer, EntityComponentInitializer {
    public static ComponentType<GlideEffect> GLIDE;

    public static final String MOD_ID = "unchancement";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public void onInitialize() {
        GLIDE = register(
                Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
                id("glide"),
                ComponentType.<GlideEffect>builder().codec(GlideEffect.CODEC).build()
        );

        PayloadTypeRegistry.playS2C().register(GlideS2CPayload.ID, GlideS2CPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(GlideC2SPayload.ID, GlideC2SPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(GlideC2SPayload.ID, new GlideC2SPayload.Receiver());
    }

    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerFor(LivingEntity.class, GlideComponent.KEY, GlideComponent::new);
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public <T, O extends T> O register(Registry<T> registry, Identifier id, O object) {
        return Registry.register(registry, id, object);
    }
}
