package com.yuushya.modelling.gui.engrave;

import com.yuushya.modelling.blockentity.transformData.TransformTextData;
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

public class EngraveTextResult implements IEngraveResult {
   private final String name;
   private final ItemStack resultItemStack;

   public EngraveTextResult(String name, ShareUtils.SharedTextInformation itemInfo) {
      this(name, itemInfo, null);
   }

   public EngraveTextResult(String name, ShareUtils.SharedTextInformation itemInfo, RegistryAccess registryAccess) {
      this.name = name;
      List<TransformTextData> transformDataList = new ArrayList<>();
      itemInfo.transferTexts(transformDataList);
      this.resultItemStack = ((Item)ItemRegistry.TEXT_BLOCK).getDefaultInstance();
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
