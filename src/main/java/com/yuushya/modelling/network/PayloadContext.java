package com.yuushya.modelling.network;

import net.minecraft.world.entity.player.Player;

/**
 * Equivalente minimo do IPayloadContext do NeoForge, para os handlers
 * decompilados mudarem o minimo possivel. O registro Fabric garante que
 * enqueueWork roda na thread principal (server.execute / client.execute).
 */
public record PayloadContext(Player player, java.util.function.Consumer<Runnable> executor) {
   public void enqueueWork(Runnable work) {
      executor.accept(work);
   }
}
