package com.yuushya.modelling.gui.engrave;

import com.yuushya.modelling.blockentity.transformData.TransformItemData;
import com.yuushya.modelling.item.showblocktool.DestroyItem;
import com.yuushya.modelling.registries.ItemRegistry;
import com.yuushya.modelling.utils.ShareUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EngraveItemResult implements IEngraveResult {
   private final ItemStack resultItemStack;
   private final String name;

   public EngraveItemResult(String name, ShareUtils.ShareItemInformation itemInfo) {
      this(name, itemInfo, null);
   }

   public EngraveItemResult(String name, ShareUtils.ShareItemInformation itemInfo, RegistryAccess registryAccess) {
      this.name = name;
      List<TransformItemData> transformDataList = new ArrayList<>();
      itemInfo.transferItems(transformDataList);
      this.resultItemStack = ((Item)ItemRegistry.ITEM_BLOCK).getDefaultInstance();
      this.resultItemStack.set(DataComponents.ITEM_NAME, Component.literal(name));
      if (registryAccess != null) {
         DestroyItem.saveToItem(this.resultItemStack, transformDataList, registryAccess);
      }
   }

   @Override
   public ItemStack getResultItem() {
      return this.resultItemStack;
   }

   @Generated
   @Override
   public String getName() {
      return this.name;
   }
}
