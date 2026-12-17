package com.yuushya.modelling.event;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.utils.PosTransConditional;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;

public class ItemModelPropertyEvent {
   public static void register() {
      SelectItemModelProperties.ID_MAPPER.put(Yuushya.id("pos_trans"), PosTransConditional.TYPE);
   }
}
