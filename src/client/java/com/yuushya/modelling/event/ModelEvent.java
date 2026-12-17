package com.yuushya.modelling.event;

import com.yuushya.modelling.blockentity.itemblock.ItemBlockModelSpecialRenderer;
import com.yuushya.modelling.blockentity.showblock.ShowBlockModel;
import com.yuushya.modelling.blockentity.showblock.ShowBlockModelSpecialRenderer;
import com.yuushya.modelling.blockentity.textblock.TextModelSpecialRenderer;
import com.yuushya.modelling.client.renderer.GetBlockStateItemSpecialRenderer;
import com.yuushya.modelling.registries.BlockRegistry;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.world.level.block.state.BlockState;

public class ModelEvent {
   public static void register() {
      SpecialModelRenderers.ID_MAPPER.put(TextModelSpecialRenderer.TEXT_MODEL_RENDERER, TextModelSpecialRenderer.Unbaked.MAP_CODEC);
      SpecialModelRenderers.ID_MAPPER.put(ShowBlockModelSpecialRenderer.SHOW_BLOCK_MODEL_RENDERER, ShowBlockModelSpecialRenderer.Unbaked.MAP_CODEC);
      SpecialModelRenderers.ID_MAPPER.put(ItemBlockModelSpecialRenderer.ITEM_BLOCK_MODEL_RENDERER, ItemBlockModelSpecialRenderer.Unbaked.MAP_CODEC);
      SpecialModelRenderers.ID_MAPPER.put(
         GetBlockStateItemSpecialRenderer.GET_BLOCK_STATEITEM_MODEL_RENDERER, GetBlockStateItemSpecialRenderer.Unbaked.MAP_CODEC
      );
      // Equivalente ao ModifyBakingResult do NeoForge: ShowBlockModel para todos os estados do showblock
      ModelLoadingPlugin.register(context -> context.registerBlockStateResolver(BlockRegistry.SHOW_BLOCK, resolver -> {
         for (BlockState state : BlockRegistry.SHOW_BLOCK.getStateDefinition().getPossibleStates()) {
            resolver.setModel(state, new BlockStateModel.UnbakedRoot() {
               @Override
               public BlockStateModel bake(BlockState blockState, ModelBaker baker) {
                  return new ShowBlockModel();
               }

               @Override
               public void resolveDependencies(net.minecraft.client.resources.model.ResolvableModel.Resolver resolver) {
               }

               @Override
               public Object visualEqualityGroup(BlockState blockState) {
                  return ShowBlockModel.class;
               }
            });
         }
      }));
   }
}
