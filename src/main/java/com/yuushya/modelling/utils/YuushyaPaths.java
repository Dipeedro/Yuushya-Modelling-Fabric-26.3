package com.yuushya.modelling.utils;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Caminhos modellings/* (antes em ClientMethod, via Minecraft.gameDirectory). */
public final class YuushyaPaths {
   public static final Path ITEM_PATH = FabricLoader.getInstance().getGameDir().resolve("modellings").resolve("items");
   public static final Path BLOCK_PATH = FabricLoader.getInstance().getGameDir().resolve("modellings").resolve("blocks");
   public static final Path TEXT_PATH = FabricLoader.getInstance().getGameDir().resolve("modellings").resolve("texts");

   private YuushyaPaths() {
   }
}
