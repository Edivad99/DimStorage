package edivad.dimstorage.menu;

import edivad.dimstorage.blockentity.BlockEntityFrequencyOwner;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public record ReopenMenuProvider(BlockEntityFrequencyOwner owner) implements MenuProvider {

  @Override
  public Component getDisplayName() {
    return this.owner.getDisplayName();
  }

  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
    return this.owner.createMenu(id, inventory, player);
  }

  // Replaces the screen without closing it first so the cursor stays where it is
  @Override
  public boolean shouldTriggerClientSideContainerClosingOnOpen() {
    return false;
  }

  @Override
  public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
    buffer.writeBlockPos(this.owner.getBlockPos());
    buffer.writeBoolean(true);
  }
}
