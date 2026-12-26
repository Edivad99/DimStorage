package edivad.dimstorage.client.screen;

import edivad.dimstorage.DimStorage;
import edivad.dimstorage.setup.ModRegistration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class DimStorageMenuScreens {

  private static final DependentDeferredRegister.MenuScreen deferredRegister =
      DependentDeferredRegister.createMenuScreens(DimStorage.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.registerScreen(ModRegistration.DIMCHEST_MENU, ScreenDimChest::new);
    deferredRegister.registerScreen(ModRegistration.DIMTABLET_MENU, ScreenDimTablet::new);
    deferredRegister.registerScreen(ModRegistration.DIMTANK_MENU, ScreenDimTank::new);
    deferredRegister.register(modEventBus);
  }
}
