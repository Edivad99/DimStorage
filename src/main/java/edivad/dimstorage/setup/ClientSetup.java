package edivad.dimstorage.setup;

import edivad.dimstorage.client.render.blockentity.DimChestRenderer;
import edivad.dimstorage.client.render.blockentity.DimStorageBlockEntityRenderers;
import edivad.dimstorage.client.screen.DimStorageMenuScreens;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ClientSetup {

  public static void init(IEventBus modEventBus) {
    modEventBus.addListener(ClientSetup::registerLayerDefinitions);
    DimStorageMenuScreens.register(modEventBus);
    DimStorageBlockEntityRenderers.register(modEventBus);
  }

  private static void registerLayerDefinitions(
      EntityRenderersEvent.RegisterLayerDefinitions event) {
    event.registerLayerDefinition(DimChestRenderer.STATIC_LAYER,
        DimChestRenderer::createStaticLayer);
    event.registerLayerDefinition(DimChestRenderer.MOVABLE_LAYER,
        DimChestRenderer::createMovableLayer);
    event.registerLayerDefinition(DimChestRenderer.GREEN_INDICATOR_LAYER,
        () -> DimChestRenderer.createIndicatorLayer(0));
    event.registerLayerDefinition(DimChestRenderer.BLUE_INDICATOR_LAYER,
        () -> DimChestRenderer.createIndicatorLayer(2));
    event.registerLayerDefinition(DimChestRenderer.RED_INDICATOR_LAYER,
        () -> DimChestRenderer.createIndicatorLayer(4));
  }
}
