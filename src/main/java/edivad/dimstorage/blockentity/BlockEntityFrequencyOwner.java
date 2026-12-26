package edivad.dimstorage.blockentity;

import edivad.dimstorage.api.AbstractDimStorage;
import edivad.dimstorage.api.Frequency;
import edivad.dimstorage.items.components.DimStorageComponents;
import edivad.dimstorage.setup.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class BlockEntityFrequencyOwner extends BlockEntity implements MenuProvider {

  private Frequency frequency = new Frequency();
  private boolean locked;
  private int changeCount;

  public BlockEntityFrequencyOwner(BlockEntityType<? extends BlockEntityFrequencyOwner> type,
      BlockPos pos, BlockState state) {
    super(type, pos, state);
    this.locked = false;
  }

  public static void serverTick(Level level, BlockPos pos, BlockState state,
      BlockEntityFrequencyOwner blockentity) {
    if (blockentity.getStorage().getChangeCount() > blockentity.changeCount) {
      level.updateNeighbourForOutputSignal(blockentity.worldPosition,
          blockentity.getBlockState().getBlock());
      blockentity.changeCount = blockentity.getStorage().getChangeCount();
    }
    blockentity.onServerTick(level, pos, state);
  }

  public static void clientTick(Level level, BlockPos pos, BlockState state,
      BlockEntityFrequencyOwner blockentity) {
    blockentity.onClientTick(level, pos, state);
  }

  public Frequency getFrequency() {
    return this.frequency;
  }

  public void setFrequency(Frequency frequency) {
    this.frequency = frequency;
    this.invalidateCapabilities();
    this.setChanged();
    var state = this.level.getBlockState(this.worldPosition);
    this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_ALL);
  }

  public void swapOwner(Player player) {
    if (this.frequency.hasOwner()) {
      setFrequency(this.frequency.setPublic());
    } else {
      setFrequency(this.frequency.setOwner(player));
    }
  }

  public void setLocked(boolean locked) {
    this.locked = locked;
    this.invalidateCapabilities();
    this.setChanged();
  }

  public boolean isLocked() {
    return this.locked;
  }

  public void swapLocked() {
    this.setLocked(!this.locked);
  }

  public boolean canAccess(Player player) {
    return this.frequency.canAccess(player);
  }

  public boolean stillValid(Player player) {
    return !this.isRemoved() && canAccess(player) && Container.stillValidBlockEntity(this, player);
  }

  /**
   * Applies the settings requested by a client. The owner is never taken from the client: a
   * private frequency is always bound to the player who sent the request.
   */
  public void applyClientSettings(ServerPlayer player, int channel, boolean privateFrequency,
      boolean locked) {
    if (!stillValid(player)) {
      return;
    }
    var newFrequency = this.frequency;
    if (Config.DimBlock.ALLOW_CONFIG.get() && channel >= 0) {
      newFrequency = newFrequency.setChannel(channel);
    }
    if (Config.DimBlock.ALLOW_PRIVATE_NETWORK.get() && privateFrequency) {
      newFrequency = newFrequency.setOwner(player);
    } else if (!privateFrequency) {
      newFrequency = newFrequency.setPublic();
    }
    if (!newFrequency.equals(this.frequency)) {
      setFrequency(newFrequency);
    }
    setLocked(locked);
  }

  public abstract AbstractDimStorage getStorage();

  public abstract void onServerTick(Level level, BlockPos pos, BlockState state);

  public abstract void onClientTick(Level level, BlockPos pos, BlockState state);

  @Override
  protected void loadAdditional(ValueInput input) {
    super.loadAdditional(input);
    this.frequency = input.read("frequency", Frequency.CODEC).orElseThrow();
    this.locked = input.getBooleanOr("locked", false);
  }

  @Override
  protected void saveAdditional(ValueOutput output) {
    super.saveAdditional(output);
    output.store("frequency", Frequency.CODEC, this.frequency);
    output.putBoolean("locked", this.locked);
  }

  @Override
  protected void applyImplicitComponents(DataComponentGetter componentGetter) {
    var frequency = componentGetter.get(DimStorageComponents.FREQUENCY);
    if (frequency != null) {
      this.setFrequency(frequency);
    }
  }

  @Override
  protected void collectImplicitComponents(DataComponentMap.Builder components) {
    components.set(DimStorageComponents.FREQUENCY, this.frequency);
  }

  public InteractionResult useItemOn(ServerPlayer player, Level level, BlockPos pos,
      InteractionHand hand) {
    if (canAccess(player)) {
      player.openMenu(this);
    } else {
      player.sendSystemMessage(Component.literal("Access Denied!").withStyle(ChatFormatting.RED));
    }
    return InteractionResult.SUCCESS;
  }

  @Override
  public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
    buffer.writeBlockPos(this.getBlockPos());
    buffer.writeBoolean(false);
  }

  //Synchronizing on chunk load
  @Override
  public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
    var tag = super.getUpdateTag(registries);
    tag.store("frequency", Frequency.CODEC, this.frequency);
    tag.putBoolean("locked", this.locked);
    return tag;
  }

  @Override
  public void handleUpdateTag(ValueInput input) {
    super.handleUpdateTag(input);
    this.setFrequency(input.read("frequency", Frequency.CODEC).orElseThrow());
    this.locked = input.getBooleanOr("locked", false);
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable(this.getBlockState().getBlock().getDescriptionId());
  }
}
