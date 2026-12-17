package com.yuushya.modelling.registries;

import com.yuushya.modelling.Yuushya;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class GroupRegistry {
   public static final CreativeModeTab YUUSHYA_MODELLING = register("modelling", net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab.builder()
         .title(Component.translatable("itemGroup.yuushya.modelling"))
         .icon(() -> new ItemStack(ItemRegistry.POS_TRANS_ITEM))
         .displayItems((parameters, output) -> {
            output.accept(ItemRegistry.GET_BLOCKSTATE_ITEM);
            output.accept(ItemRegistry.POS_TRANS_ITEM);
            output.accept(ItemRegistry.MICRO_POS_TRANS_ITEM);
            output.accept(ItemRegistry.ROT_TRANS_ITEM);
            output.accept(ItemRegistry.SCALE_TRANS_ITEM);
            output.accept(ItemRegistry.SLOT_TRANS_ITEM);
            output.accept(ItemRegistry.GET_SHOWBLOCK_ITEM);
            output.accept(ItemRegistry.MOVE_TRANSFORMDATA_ITEM);
            output.accept(ItemRegistry.DEBUG_STICK_ITEM);
            output.accept(ItemRegistry.GET_LIT_ITEM);
            output.accept(ItemRegistry.DESTROY_ITEM);
            output.accept(ItemRegistry.GUI_ITEM);
            output.accept(ItemRegistry.ENGRAVE_ITEM);
            output.accept(ItemRegistry.COLOR_PICKER_ITEM);
            output.accept(ItemRegistry.HISTORY_ITEM);
            output.accept(ItemRegistry.SHAPE_ITEM);
            output.accept(ItemRegistry.SHOW_BLOCK);
            output.accept(ItemRegistry.ITEM_BLOCK);
            output.accept(ItemRegistry.TEXT_BLOCK);
            output.accept(ItemRegistry.THE_ENCYCLOPEDIA);
            output.accept(ItemRegistry.SHIMMERING_PEARL);
            output.accept(ItemRegistry.EVERLASTING_WOOD);
            output.accept(ItemRegistry.SPROUTING_DIRT);
            output.accept(ItemRegistry.FLOATING_BLOOM);
            output.accept(ItemRegistry.SPARKING_FLAME);
         })
         .build());
   public static final CreativeModeTab YUUSHYA_PRIMITIVE = register("primitive", net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab.builder()
         .title(Component.translatable("itemGroup.yuushya.primitive"))
         .icon(() -> new ItemStack(ItemRegistry.CHIBI_0))
         .displayItems((parameters, output) -> {
            output.accept(ItemRegistry.CHIBI_0);
            output.accept(ItemRegistry.CHIBI_0_ALT);
            output.accept(ItemRegistry.CHIBI_1);
            output.accept(ItemRegistry.CHIBI_2);
            output.accept(ItemRegistry.CHIBI_3);
            output.accept(ItemRegistry.CHIBI_4);
            output.accept(ItemRegistry.CHIBI_5);
            output.accept(ItemRegistry.CHIBI_6);
            output.accept(ItemRegistry.ANATOMY_0);
            output.accept(ItemRegistry.ANATOMY_0_ALT);
            output.accept(ItemRegistry.ANATOMY_1);
            output.accept(ItemRegistry.ANATOMY_2);
            output.accept(ItemRegistry.CUBE_0);
            output.accept(ItemRegistry.CUBE_1);
            output.accept(ItemRegistry.CUBE_2);
            output.accept(ItemRegistry.CUBE_3);
            output.accept(ItemRegistry.CUBE_4);
            output.accept(ItemRegistry.CUBE_5);
            output.accept(ItemRegistry.CUBE_6);
            output.accept(ItemRegistry.CUBE_7);
            output.accept(ItemRegistry.CUBE_8);
            output.accept(ItemRegistry.CUBE_9);
            output.accept(ItemRegistry.CUBE_10);
            output.accept(ItemRegistry.CUBE_11);
            output.accept(ItemRegistry.TRIANGLE_0);
            output.accept(ItemRegistry.TRIANGLE_1);
            output.accept(ItemRegistry.CYLINDER_0);
            output.accept(ItemRegistry.CYLINDER_1);
            output.accept(ItemRegistry.CIRCLE_0);
            output.accept(ItemRegistry.CIRCLE_1);
            output.accept(ItemRegistry.CIRCLE_HOLLOW_0);
            output.accept(ItemRegistry.CIRCLE_HOLLOW_1);
         })
         .build());

   private static CreativeModeTab register(String name, CreativeModeTab tab) {
      ResourceKey<CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Yuushya.yuushyaId(name));
      return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key, tab);
   }

   public static void register() {
   }
}
