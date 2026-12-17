package com.yuushya.modelling.blockentity.renderstate;

import com.yuushya.modelling.blockentity.transformData.TransformBlockData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.BlockModelRenderState;

public class ShowBlockEntityRenderState extends AbstractTransformBlockEntityRenderState {
   public List<TransformBlockData> transformData;
   public List<BlockModelRenderState> blockModelRenderStates = new ArrayList<>();
}
