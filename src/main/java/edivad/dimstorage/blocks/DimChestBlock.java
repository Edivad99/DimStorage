package edivad.dimstorage.blocks;

import org.jspecify.annotations.Nullable;
import edivad.dimstorage.blockentity.BlockEntityDimChest;
import edivad.dimstorage.setup.ModRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class DimChestBlock extends DimBlockBase {

  public DimChestBlock(Properties properties) {
    super(properties.mapColor(MapColor.METAL).sound(BlockSoundSets.METAL)
        .requiresCorrectToolForDrops().strength(3.5F).noOcclusion());
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new BlockEntityDimChest(pos, state);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
      BlockEntityType<T> blockEntityType) {
    return createDimBlockTicker(level, blockEntityType, ModRegistration.DIMCHEST_TILE.get());
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {
    return RenderShape.INVISIBLE;
  }

  @Override
  protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
      BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
    if (player instanceof ServerPlayer serverPlayer) {
      if (level.getBlockEntity(pos) instanceof BlockEntityDimChest chest) {
        if (!player.isCrouching()) {
          return chest.useItemOn(serverPlayer, level, pos, hand);
        }
      }
    }
    return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
  }

  @Override
  public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
      ItemStack stack) {
    if (placer == null) {
      return;
    }
    level.getBlockEntity(pos, ModRegistration.DIMCHEST_TILE.get())
        .ifPresent(chest -> chest.onPlaced(placer));
  }

  @Override
  public boolean hasAnalogOutputSignal(BlockState state) {
    return true;
  }

  @Override
  protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos,
      Direction direction) {
    return level.getBlockEntity(pos, ModRegistration.DIMCHEST_TILE.get())
        .map(BlockEntityDimChest::getComparatorInput).orElse(0);
  }

  @Override
  public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int eventID,
      int eventParam) {
    var blockentity = level.getBlockEntity(pos);
    return blockentity != null && blockentity.triggerEvent(eventID, eventParam);
  }
}
