package com.yuushya.modelling.fabric;

import com.yuushya.modelling.client.YuushyaClientEvents;
import com.yuushya.modelling.client.anvilcraft.rendering.ChunkEventListener;
import com.yuushya.modelling.event.ClientEvent;
import com.yuushya.modelling.event.GuiOverlayEvent;
import com.yuushya.modelling.event.ItemModelPropertyEvent;
import com.yuushya.modelling.event.ModelEvent;
import com.yuushya.modelling.event.RegistryEvent;
import com.yuushya.modelling.event.RenderInsideEvent;
import com.yuushya.modelling.network.PayloadContext;
import com.yuushya.modelling.network.ReloadModelPacket;
import com.yuushya.modelling.utils.ClientMethod;
import com.yuushya.modelling.utils.YuushyaPaths;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class YuushyaClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        YuushyaClientHooks.hooks = new YuushyaClientHooks.Hooks() {
            @Override
            public void openGuiScreen(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.block.state.BlockState blockState,
                                      net.minecraft.world.level.Level level, net.minecraft.core.BlockPos blockPos,
                                      net.minecraft.world.item.ItemStack handItemStack) {
                ClientMethod.openGuiScreen(player, blockState, level, blockPos, handItemStack);
            }

            @Override
            public void pickColor(net.minecraft.world.level.Level level, net.minecraft.world.item.ItemStack handItemStack) {
                ClientMethod.pickColor(level, handItemStack);
            }

            @Override
            public void setClipboard(String text) {
                ClientMethod.setClipboard(text);
            }

            @Override
            public void sendToServer(CustomPacketPayload payload) {
                ClientPlayNetworking.send(payload);
            }

            @Override
            public void onBlockEntityRemoved(net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
                com.yuushya.modelling.client.anvilcraft.rendering.CachedBERenderingPipeline pipeline =
                    com.yuushya.modelling.client.anvilcraft.rendering.CachedBERenderingPipeline.getInstance();
                if (pipeline != null) {
                    pipeline.blockRemoved(blockEntity);
                }
            }
        };
        ClientEvent.register();
        GuiOverlayEvent.register();
        ItemModelPropertyEvent.register();
        ModelEvent.register();
        RegistryEvent.register();
        RenderInsideEvent.register();
        ChunkEventListener.register();
        YuushyaClientEvents.register();
        ClientPlayNetworking.registerGlobalReceiver(
            ReloadModelPacket.TYPE,
            (payload, context) -> ReloadModelPacket.handler(payload, new PayloadContext(context.player(), context.client()::execute))
        );
    }
}
