package com.yuushya.modelling.blockentity.itemblock;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.registries.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class ItemBlock extends AbstractTransformBlock {
   public ItemBlock(Properties properties, Integer tipLines) {
      super(properties.setId(ResourceKey.create(Registries.BLOCK, Yuushya.id("item_block"))), tipLines);
   }

   public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
      return createCookTicker(level, type, BlockEntityRegistry.ITEM_BLOCK_ENTITY);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if (level.getBlockState(pos).is(state.getBlock()) && level.getBlockEntity(pos) instanceof ItemBlockEntity itemBlockEntity) {
         if (context.isHoldingItem((Item)ItemRegistry.GUI_ITEM)) {
            itemBlockEntity.triggerShowFrame();
         } else if (context.isHoldingItem((Item)ItemRegistry.ROT_TRANS_ITEM)) {
            itemBlockEntity.triggerShowAxis();
            itemBlockEntity.triggerShowText();
         } else if (context.isHoldingItem((Item)ItemRegistry.POS_TRANS_ITEM) || context.isHoldingItem((Item)ItemRegistry.MICRO_POS_TRANS_ITEM)) {
            itemBlockEntity.triggerShowAxis();
            itemBlockEntity.triggerShowText();
         } else if (context.isHoldingItem((Item)ItemRegistry.SLOT_TRANS_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.GET_SHOWBLOCK_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.MOVE_TRANSFORMDATA_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.GET_BLOCKSTATE_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.SCALE_TRANS_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.DEBUG_STICK_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.DESTROY_ITEM)) {
            itemBlockEntity.triggerShowText();
         }
      }

      return super.getShape(state, level, pos, context);
   }

   @org.jetbrains.annotations.Nullable
   public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
      return new ItemBlockEntity(blockPos, blockState);
   }
}
