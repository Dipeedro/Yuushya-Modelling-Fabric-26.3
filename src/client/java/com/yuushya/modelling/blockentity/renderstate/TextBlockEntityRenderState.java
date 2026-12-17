package com.yuushya.modelling.blockentity.renderstate;

import com.yuushya.modelling.blockentity.transformData.TransformTextData;
import java.util.List;
import net.minecraft.network.chat.MutableComponent;

public class TextBlockEntityRenderState extends AbstractTransformBlockEntityRenderState {
   public List<TransformTextData> transformData;
   public List<MutableComponent> textComponents;
}
