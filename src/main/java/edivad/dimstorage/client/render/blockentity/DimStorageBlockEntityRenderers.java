package edivad.dimstorage.client.render.blockentity;

import edivad.dimstorage.DimStorage;
import edivad.dimstorage.setup.ModRegistration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class DimStorageBlockEntityRenderers {

  private static final DependentDeferredRegister.BlockEntityRenderers deferredRegister =
      DependentDeferredRegister.createBlockEntityRenderers(DimStorage.ID);

  public static void register(IEventBus modEventBus) {
    deferredRegister.registerRenderer(ModRegistration.DIMCHEST_TILE, DimChestRenderer::new);
    deferredRegister.registerRenderer(ModRegistration.DIMTANK_TILE, DimTankRenderer::new);
    deferredRegister.register(modEventBus);
  }
}
