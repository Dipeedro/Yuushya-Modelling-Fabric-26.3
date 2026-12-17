package com.yuushya.modelling.registries;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.item.AbstractYuushyaItem;
import com.yuushya.modelling.item.TooltipBlockItem;
import com.yuushya.modelling.item.YuushyaDebugStickItem;
import com.yuushya.modelling.item.showblocktool.ColorPickerItem;
import com.yuushya.modelling.item.showblocktool.DestroyItem;
import com.yuushya.modelling.item.showblocktool.EngraveItem;
import com.yuushya.modelling.item.showblocktool.GetBlockStateItem;
import com.yuushya.modelling.item.showblocktool.GetLitItem;
import com.yuushya.modelling.item.showblocktool.GetShowBlockEntityItem;
import com.yuushya.modelling.item.showblocktool.GuiItem;
import com.yuushya.modelling.item.showblocktool.HistoryItem;
import com.yuushya.modelling.item.showblocktool.MicroPosTransItem;
import com.yuushya.modelling.item.showblocktool.MoveTransformDataItem;
import com.yuushya.modelling.item.showblocktool.PosTransItem;
import com.yuushya.modelling.item.showblocktool.RotTransItem;
import com.yuushya.modelling.item.showblocktool.ScaleTransItem;
import com.yuushya.modelling.item.showblocktool.ShapeItem;
import com.yuushya.modelling.item.showblocktool.SlotTransItem;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;

public class ItemRegistry {
   public static final Item GET_BLOCKSTATE_ITEM = register("get_blockstate_item", properties -> new GetBlockStateItem(properties.stacksTo(1), 3));
   public static final Item POS_TRANS_ITEM = register("pos_trans_item", properties -> new PosTransItem(properties.stacksTo(1), 4));
   public static final Item MICRO_POS_TRANS_ITEM = register("micro_pos_trans_item", properties -> new MicroPosTransItem(properties.stacksTo(1), 4));
   public static final Item ROT_TRANS_ITEM = register("rot_trans_item", properties -> new RotTransItem(properties.stacksTo(1), 4));
   public static final Item SCALE_TRANS_ITEM = register("scale_trans_item", properties -> new ScaleTransItem(properties.stacksTo(1), 4));
   public static final Item SLOT_TRANS_ITEM = register("slot_trans_item", properties -> new SlotTransItem(properties.stacksTo(1), 4));
   public static final Item GET_SHOWBLOCK_ITEM = register("get_showblock_item", properties -> new GetShowBlockEntityItem(properties.stacksTo(1), 4));
   public static final Item MOVE_TRANSFORMDATA_ITEM = register("move_transformdata_item", properties -> new MoveTransformDataItem(properties.stacksTo(1), 4));
   public static final Item DEBUG_STICK_ITEM = register("debug_stick_item", properties -> new YuushyaDebugStickItem(properties.stacksTo(1), 4));
   public static final Item GET_LIT_ITEM = register("get_lit_item", properties -> new GetLitItem(properties.stacksTo(1), 2));
   public static final Item DESTROY_ITEM = register("destroy_item", properties -> new DestroyItem(properties.stacksTo(1).durability(384), 2));
   public static final Item GUI_ITEM = register("gui_item", properties -> new GuiItem(properties.stacksTo(1), 2));
   public static final Item ENGRAVE_ITEM = register("engrave_item", properties -> new EngraveItem(properties.stacksTo(1), 3));
   public static final Item COLOR_PICKER_ITEM = register("color_picker_item", properties -> new ColorPickerItem(properties.stacksTo(1), 2));
   public static final Item HISTORY_ITEM = register("history_item", properties -> new HistoryItem(properties.stacksTo(1), 2));
   public static final Item SHAPE_ITEM = register("shape_item", properties -> new ShapeItem(properties.stacksTo(1), 3));
   public static final Item THE_ENCYCLOPEDIA = register("the_encyclopedia", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 1));
   public static final Item SHIMMERING_PEARL = register("shimmering_pearl", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 1));
   public static final Item EVERLASTING_WOOD = register("everlasting_wood", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 1));
   public static final Item SPROUTING_DIRT = register("sprouting_dirt", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 1));
   public static final Item FLOATING_BLOOM = register("floating_bloom", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 1));
   public static final Item SPARKING_FLAME = register("sparking_flame", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 1));
   public static final Item CHIBI_0 = register("chibi_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_0_ALT = register("chibi_0_alt", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_1 = register("chibi_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_2 = register("chibi_2", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_3 = register("chibi_3", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_4 = register("chibi_4", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_5 = register("chibi_5", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CHIBI_6 = register("chibi_6", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item ANATOMY_0 = register("anatomy_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item ANATOMY_0_ALT = register("anatomy_0_alt", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item ANATOMY_1 = register("anatomy_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item ANATOMY_2 = register("anatomy_2", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_0 = register("cube_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_1 = register("cube_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_2 = register("cube_2", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_3 = register("cube_3", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_4 = register("cube_4", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_5 = register("cube_5", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_6 = register("cube_6", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_7 = register("cube_7", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_8 = register("cube_8", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_9 = register("cube_9", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_10 = register("cube_10", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CUBE_11 = register("cube_11", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item TRIANGLE_0 = register("triangle_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item TRIANGLE_1 = register("triangle_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CYLINDER_0 = register("cylinder_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CYLINDER_1 = register("cylinder_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CIRCLE_0 = register("circle_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CIRCLE_1 = register("circle_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CIRCLE_HOLLOW_0 = register("circle_hollow_0", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item CIRCLE_HOLLOW_1 = register("circle_hollow_1", properties -> new AbstractYuushyaItem(properties.stacksTo(16).rarity(Rarity.RARE), 0));
   public static final Item SHOW_BLOCK = register("showblock", properties -> new TooltipBlockItem((Block)BlockRegistry.SHOW_BLOCK, properties, 1));
   public static final Item ITEM_BLOCK = register("itemblock", properties -> new TooltipBlockItem((Block)BlockRegistry.ITEM_BLOCK, properties, 1));
   public static final Item TEXT_BLOCK = register("textblock", properties -> new TooltipBlockItem((Block)BlockRegistry.TEXT_BLOCK, properties, 1));
   private static Item register(String name, Function<Item.Properties, Item> factory) {
      ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Yuushya.yuushyaId(name));
      Item item = factory.apply(new Item.Properties().setId(key));
      return Registry.register(BuiltInRegistries.ITEM, key, item);
   }

   public static void register() {
      // registro eager nos inicializadores estaticos; este metodo so forca o carregamento da classe
   }
}
