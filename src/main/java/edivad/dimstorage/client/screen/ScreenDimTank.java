package edivad.dimstorage.client.screen;

import edivad.dimstorage.DimStorage;
import edivad.dimstorage.blockentity.BlockEntityDimTank;
import edivad.dimstorage.client.screen.element.button.AutoEjectButton;
import edivad.dimstorage.client.screen.pattern.FrequencyScreen;
import edivad.dimstorage.menu.DimTankMenu;
import edivad.dimstorage.storage.DimTankStorage;
import edivad.dimstorage.tools.Translations;
import edivad.edivadlib.tools.utils.FluidUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.datamaps.builtin.FluidTemperature;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public class ScreenDimTank extends FrequencyScreen<DimTankMenu> {

  private static final Identifier DIMTANK_GUI = DimStorage.id("textures/gui/dimtank.png");

  public ScreenDimTank(DimTankMenu container, Inventory inventory, Component text) {
    super(container, container.owner, inventory, text, DIMTANK_GUI, container.isOpen);
  }

  private static int getFluidScaled(int pixels, int currentLiquidAmount) {
    int maxLiquidAmount = DimTankStorage.CAPACITY;
    int x = currentLiquidAmount * pixels / maxLiquidAmount;
    return pixels - x;
  }

  private static FluidTemperature getTemperature(Holder<Fluid> fluid) {
    var temperature = fluid.getData(NeoForgeDataMaps.FLUID_TEMPERATURES);
    // Fluids without an explicit value have the same temperature as water
    return temperature == null
        ? new FluidTemperature(FluidTemperature.WATER_TEMPERATURE) : temperature;
  }

  @Override
  protected void init() {
    super.init();

    addComponent(new AutoEjectButton(width / 2 + 95, height / 2 + 75,
        (BlockEntityDimTank) blockEntityFrequencyOwner));

    drawSettings(drawSettings);
  }

  @Override
  protected void extractLabels(GuiGraphicsExtractor graphics) {
    super.extractLabels(graphics);
    var liquidStack = ((BlockEntityDimTank) blockEntityFrequencyOwner).liquidState.clientLiquid;

    if (!liquidStack.isEmpty()) {
      var fluid = liquidStack.typeHolder();
      String liquidName = liquidStack.getHoverName().getString();
      graphics.text(this.font,
          Component.translatable(Translations.LIQUID,
              liquidName.substring(0, Math.min(14, liquidName.length()))),
          50, 25, 0xFF333333, false);
      graphics.text(this.font,
          Component.translatable(Translations.AMOUNT, liquidStack.getAmount()),
          50, 35, 0xFF333333, false);
      graphics.text(this.font,
          Component.translatable(Translations.TEMPERATURE, getTemperature(fluid).celcius()),
          50, 45, 0xFF333333, false);
      graphics.text(this.font,
          Component.translatable(Translations.LUMINOSITY, fluid.value().getLightEmission()),
          50, 55, 0xFF333333, false);
      graphics.text(this.font,
          Component.translatable(Translations.GAS)
              .append(" ")
              .append(fluid.is(Tags.Fluids.GASEOUS)
                  ? Component.translatable(Translations.YES)
                  : Component.translatable(Translations.NO)),
          50, 65, 0xFF333333, false);
    } else {
      graphics.text(this.font,
          Component.translatable(Translations.LIQUID, Component.translatable(Translations.EMPTY)),
          50, 25, 0xFF333333, false);
    }
  }

  @Override
  public void extractContents(GuiGraphicsExtractor graphics) {
    super.extractContents(graphics);
    var fluid = ((BlockEntityDimTank) blockEntityFrequencyOwner).liquidState.clientLiquid;
    int z = getFluidScaled(60, fluid.getAmount());
    if (!fluid.isEmpty()) {
      var fluidTexture = FluidUtils.getFluidTexture(fluid);

      var color = FluidUtils.getLiquidColorWithBiome(fluid, blockEntityFrequencyOwner);

      graphics.blitSprite(GuiPipeline.TEXTURED, fluidTexture, this.leftPos + 11,
          this.topPos + 21 + z, 16, 60 - z, color);
    }
  }
}
