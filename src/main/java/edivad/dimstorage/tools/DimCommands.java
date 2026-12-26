package edivad.dimstorage.tools;

import java.util.ArrayList;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import edivad.dimstorage.DimStorage;
import edivad.dimstorage.setup.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

public class DimCommands {

  public static LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("dimtablet");

  public static void init(CommandDispatcher<CommandSourceStack> dispatcher) {
    root.then(Commands.literal("add")
        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL)).executes(context -> {
      var player = context.getSource().getPlayerOrException();
      Item item = player.getMainHandItem().getItem();

      if (Config.DimTablet.addItem(item)) {
        player.sendSystemMessage(
            Component.literal("Item added to the list").withStyle(ChatFormatting.GREEN));
      } else {
        player.sendSystemMessage(
            Component.literal("You must select a valid item").withStyle(ChatFormatting.RED));
      }
      return 0;
    }));

    root.then(Commands.literal("remove")
        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL)).executes(context -> {
      var player = context.getSource().getPlayerOrException();
      Item item = player.getMainHandItem().getItem();

      if (Config.DimTablet.removeItem(item)) {
        player.sendSystemMessage(
            Component.literal("Item removed from the list").withStyle(ChatFormatting.GREEN));
      } else {
        player.sendSystemMessage(
            Component.literal("You must select a valid item").withStyle(ChatFormatting.RED));
      }
      return 0;
    }));

    root.then(
        Commands.literal("removeAll")
            .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL)).executes(context -> {
          Config.DimTablet.ALLOW_LIST.set(new ArrayList<>());
          var player = context.getSource().getPlayerOrException();
          player.sendSystemMessage(
              Component.literal("Removed all items from the list").withStyle(ChatFormatting.GREEN));
          return 0;
        }));

    root.then(Commands.literal("list")
        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ALL)).executes(context -> {
      var player = context.getSource().getPlayerOrException();
      player.sendSystemMessage(
          Component.literal("These are the items that the DimTablet will move:"));
      Config.DimTablet.ALLOW_LIST.get()
          .stream()
          .map(Component::literal)
          .forEach(player::sendSystemMessage);
      return 0;
    }));

    LiteralCommandNode<CommandSourceStack> rootNode = dispatcher.register(root);
    dispatcher.register(Commands.literal(DimStorage.ID).redirect(rootNode));
  }
}
