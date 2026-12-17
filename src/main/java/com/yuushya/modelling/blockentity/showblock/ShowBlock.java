package com.yuushya.modelling.blockentity.showblock;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.blockentity.AbstractTransformBlock;
import com.yuushya.modelling.registries.BlockEntityRegistry;
import com.yuushya.modelling.registries.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class ShowBlock extends AbstractTransformBlock {
   public ShowBlock(Properties properties, Integer tipLines) {
      super(properties.setId(ResourceKey.create(Registries.BLOCK, Yuushya.id("show_block"))), tipLines);
   }

   public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
      return createCookTicker(level, type, BlockEntityRegistry.SHOW_BLOCK_ENTITY);
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      if (level.getBlockState(pos).is(state.getBlock()) && level.getBlockEntity(pos) instanceof ShowBlockEntity showBlockEntity) {
         if (context.isHoldingItem((Item)ItemRegistry.GUI_ITEM)) {
            showBlockEntity.triggerShowFrame();
         } else if (context.isHoldingItem((Item)ItemRegistry.ROT_TRANS_ITEM)) {
            showBlockEntity.triggerShowAxis();
            showBlockEntity.triggerShowText();
         } else if (context.isHoldingItem((Item)ItemRegistry.POS_TRANS_ITEM) || context.isHoldingItem((Item)ItemRegistry.MICRO_POS_TRANS_ITEM)) {
            showBlockEntity.triggerShowAxis();
            showBlockEntity.triggerShowText();
         } else if (context.isHoldingItem((Item)ItemRegistry.SLOT_TRANS_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.GET_SHOWBLOCK_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.MOVE_TRANSFORMDATA_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.GET_BLOCKSTATE_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.SCALE_TRANS_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.DEBUG_STICK_ITEM)
            || context.isHoldingItem((Item)ItemRegistry.DESTROY_ITEM)) {
            showBlockEntity.triggerShowText();
         }
      }

      return super.getShape(state, level, pos, context);
   }

   @org.jetbrains.annotations.Nullable
   public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
      return new ShowBlockEntity(blockPos, blockState);
   }

   protected BlockState updateShape(
      BlockState stateIn,
      LevelReader worldIn,
      ScheduledTickAccess ticks,
      BlockPos currentPos,
      Direction facing,
      BlockPos facingPos,
      BlockState facingState,
      RandomSource random
   ) {
      if (worldIn.getBlockEntity(currentPos) instanceof ShowBlockEntity showBlockEntity) {
         BlockState blockState = showBlockEntity.getTransformData(0).blockState;
         Block block = blockState.getBlock();
         if (facingState.getBlock() instanceof ShowBlock) {
            showBlockEntity.saveChanged();
            return stateIn;
         }

         if (!(block instanceof AirBlock)) {
            BlockState blockState1 = blockState.updateShape(worldIn, ticks, currentPos, facing, facingPos, facingState, random);
            if (!blockState1.isAir()) {
               showBlockEntity.getTransformData(0).blockState = blockState1;
               showBlockEntity.saveChanged();
               return (BlockState)stateIn.setValue(BlockStateProperties.POWERED, !(Boolean)stateIn.getValue(BlockStateProperties.POWERED));
            }
         }

         showBlockEntity.saveChanged();
      }

      return (BlockState)stateIn.setValue(BlockStateProperties.POWERED, !(Boolean)stateIn.getValue(BlockStateProperties.POWERED));
   }
}
