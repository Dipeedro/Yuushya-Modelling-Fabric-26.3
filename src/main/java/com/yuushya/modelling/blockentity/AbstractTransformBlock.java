package com.yuushya.modelling.blockentity;

import com.yuushya.modelling.block.AbstractYuushyaBlock;
import com.yuushya.modelling.block.blockstate.YuushyaBlockStates;
import com.yuushya.modelling.item.YuushyaDebugStickItem;
import com.yuushya.modelling.registries.ItemRegistry;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public abstract class AbstractTransformBlock extends AbstractYuushyaBlock implements EntityBlock {
   public static final BooleanProperty ENABLE_AO = BooleanProperty.create("enable_ao");
   public static final BooleanProperty FULL_BLOCK = BooleanProperty.create("full_block");
   public static final BooleanProperty ENABLE_SPECIAL_RENDER = BooleanProperty.create("enable_special_render");
   public static final Boolean DEFAULT_ENABLE_AO = false;
   public static final Boolean DEFAULT_FULL_BLOCK = false;
   public static final Boolean DEFAULT_ENABLE_SPECIAL_RENDER = false;

   public AbstractTransformBlock(Properties properties, Integer tipLines) {
      super(properties, tipLines);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(BlockStateProperties.POWERED, false))
                        .setValue(YuushyaBlockStates.LIT, 0))
                     .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH))
                  .setValue(ENABLE_AO, DEFAULT_ENABLE_AO))
               .setValue(FULL_BLOCK, DEFAULT_FULL_BLOCK))
            .setValue(ENABLE_SPECIAL_RENDER, DEFAULT_ENABLE_SPECIAL_RENDER)
      );
   }

   protected static <T extends BlockEntity> @Nullable BlockEntityTicker<T> createCookTicker(
      Level pLevel, BlockEntityType<T> pServerType, BlockEntityType<? extends AbstractTransformBlockEntity> pClientType
   ) {
      return pLevel.isClientSide() ? BaseEntityBlock.createTickerHelper(pServerType, pClientType, AbstractTransformBlockEntity::serverTick) : null;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> stateBuilder) {
      stateBuilder.add(new Property[]{YuushyaBlockStates.LIT})
         .add(new Property[]{BlockStateProperties.POWERED})
         .add(new Property[]{BlockStateProperties.HORIZONTAL_FACING})
         .add(new Property[]{YuushyaBlockStates.SHAPES})
         .add(new Property[]{ENABLE_AO})
         .add(new Property[]{FULL_BLOCK})
         .add(new Property[]{ENABLE_SPECIAL_RENDER});
   }

   public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
      if (blockPlaceContext.getPlayer() != null && blockPlaceContext.getPlayer().isHolding((Item)ItemRegistry.ROT_TRANS_ITEM)) {
         BlockState blockState = this.defaultBlockState();
         blockState.setValue(ENABLE_AO, DEFAULT_ENABLE_AO);
         blockState.setValue(FULL_BLOCK, DEFAULT_FULL_BLOCK);
         blockState.setValue(ENABLE_SPECIAL_RENDER, DEFAULT_ENABLE_SPECIAL_RENDER);
         return blockPlaceContext.getClickedFace().getAxis() == Axis.Y
            ? (BlockState)blockState.setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getHorizontalDirection())
            : (BlockState)blockState.setValue(BlockStateProperties.HORIZONTAL_FACING, blockPlaceContext.getClickedFace().getOpposite());
      } else {
         return super.getStateForPlacement(blockPlaceContext);
      }
   }

   @NotNull
   protected VoxelShape getCollisionShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
      BlockShape value = (BlockShape)blockState.getValue(YuushyaBlockStates.SHAPES);
      if (value != BlockShape.CUSTOM) {
         return value.voxelShape;
      } else {
         if (blockGetter.getBlockEntity(blockPos) instanceof AbstractTransformBlockEntity transformBlockEntity) {
            VoxelShape customShape = transformBlockEntity.getCustomShape();
            if (customShape != null) {
               return customShape;
            }
         }

         return super.getCollisionShape(blockState, blockGetter, blockPos, collisionContext);
      }
   }

   @NotNull
   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(
         BlockStateProperties.HORIZONTAL_FACING, rotation.rotate((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING))
      );
   }

   @NotNull
   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING)));
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
      ItemStack itemStack = new ItemStack(this);
      Map<String, String> properties = state.getProperties()
         .stream()
         .collect(Collectors.toMap(Property::getName, property -> YuushyaDebugStickItem.getNameHelper(state, property)));
      BlockItemStateProperties stateProperties = new BlockItemStateProperties(properties);
      itemStack.set(DataComponents.BLOCK_STATE, stateProperties);
      return itemStack;
   }
}
