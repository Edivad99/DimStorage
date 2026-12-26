package edivad.dimstorage.setup;

import edivad.dimstorage.DimStorage;
import edivad.dimstorage.blockentity.BlockEntityDimChest;
import edivad.dimstorage.blockentity.BlockEntityDimTank;
import edivad.dimstorage.blocks.DimChestBlock;
import edivad.dimstorage.blocks.DimTankBlock;
import edivad.dimstorage.items.DimTablet;
import edivad.dimstorage.items.ItemDimBase;
import edivad.dimstorage.menu.DimChestMenu;
import edivad.dimstorage.menu.DimTabletMenu;
import edivad.dimstorage.menu.DimTankMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.ExtendedMenuSupplier;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRegistration {

  private static final DeferredRegister.Blocks BLOCKS =
      DeferredRegister.createBlocks(DimStorage.ID);
  private static final DeferredRegister.Items ITEMS =
      DeferredRegister.createItems(DimStorage.ID);
  private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY =
      DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, DimStorage.ID);
  private static final DeferredRegister<MenuType<?>> MENU =
      DeferredRegister.create(Registries.MENU, DimStorage.ID);


  public static final DeferredBlock<DimChestBlock> DIMCHEST =
      BLOCKS.registerBlock("dimensional_chest", DimChestBlock::new);
  public static final DeferredBlock<DimTankBlock> DIMTANK =
      BLOCKS.registerBlock("dimensional_tank", DimTankBlock::new);

  public static final DeferredItem<BlockItem> DIMCHEST_ITEM =
      ITEMS.registerItem("dimensional_chest", properties ->
          new ItemDimBase(DIMCHEST.get(), properties.useBlockDescriptionPrefix()));
  public static final DeferredItem<BlockItem> DIMTANK_ITEM =
      ITEMS.registerItem("dimensional_tank", properties ->
          new ItemDimBase(DIMTANK.get(), properties.useBlockDescriptionPrefix()));
  public static final DeferredItem<Item> DIMCORE =
      ITEMS.registerSimpleItem("dim_core");
  public static final DeferredItem<Item> DIMWALL =
      ITEMS.registerSimpleItem("dim_wall");
  public static final DeferredItem<Item> SOLIDDIMCORE =
      ITEMS.registerSimpleItem("solid_dim_core");
  public static final DeferredItem<DimTablet> DIMTABLET =
      ITEMS.registerItem("dimensional_tablet", properties ->
          new DimTablet(properties.stacksTo(1)));

  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntityDimChest>> DIMCHEST_TILE =
      BLOCK_ENTITY.register("dimensional_chest", () -> new BlockEntityType<>(BlockEntityDimChest::new, DIMCHEST.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockEntityDimTank>> DIMTANK_TILE =
      BLOCK_ENTITY.register("dimensional_tank", () -> new BlockEntityType<>(BlockEntityDimTank::new, DIMTANK.get()));

  public static final DeferredHolder<MenuType<?>, MenuType<DimChestMenu>> DIMCHEST_MENU =
      MENU.register("dimensional_chest",
          () -> blockEntityMenu(BlockEntityDimChest.class, DimChestMenu::new));
  public static final DeferredHolder<MenuType<?>, MenuType<DimTankMenu>> DIMTANK_MENU =
      MENU.register("dimensional_tank",
          () -> blockEntityMenu(BlockEntityDimTank.class, DimTankMenu::new));
  public static final DeferredHolder<MenuType<?>, MenuType<DimTabletMenu>> DIMTABLET_MENU =
      MENU.register("dimensional_tablet",
          () -> new MenuType<>(
              (id, inventory) -> new DimTabletMenu(id, inventory, inventory.player.level()),
              FeatureFlags.DEFAULT_FLAGS));

  public static void init(IEventBus eventBus) {
    BLOCKS.register(eventBus);
    ITEMS.register(eventBus);
    BLOCK_ENTITY.register(eventBus);
    MENU.register(eventBus);
  }

  private static <T extends AbstractContainerMenu, E extends BlockEntity> MenuType<T>
  blockEntityMenu(Class<E> entityType, CustomMenuFactory<T, E> factory) {
    ExtendedMenuSupplier<T> containerFactory = (id, inventory, packetBuffer) -> {
      var blockPos = packetBuffer.readBlockPos();
      var isOpen = packetBuffer.readBoolean();
      var entity = inventory.player.level().getBlockEntity(blockPos);
      if (entityType.isInstance(entity)) {
        return factory.create(id, inventory, entityType.cast(entity), isOpen);
      }
      throw new IllegalStateException(
          "Cannot find block entity of type %s at [%s]".formatted(entityType.getName(), blockPos));
    };
    return new MenuType<>(containerFactory, FeatureFlags.DEFAULT_FLAGS);
  }

  private interface CustomMenuFactory<C extends AbstractContainerMenu, T> {

    C create(int id, Inventory inventory, T data, boolean isOpen);
  }
}
