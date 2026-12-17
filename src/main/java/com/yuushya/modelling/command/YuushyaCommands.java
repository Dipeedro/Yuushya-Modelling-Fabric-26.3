package com.yuushya.modelling.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class YuushyaCommands {
   public static void register() {
      CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ReloadModelCommand.register(dispatcher));
   }
}
