package net.acoyt.unchancement.impl;

import net.acoyt.unchancement.impl.networking.s2c.GlideS2CPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
public class UnchancementClient implements ClientModInitializer {
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(GlideS2CPayload.ID, new GlideS2CPayload.Receiver());
    }
}
