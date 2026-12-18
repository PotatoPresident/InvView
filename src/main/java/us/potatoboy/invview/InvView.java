package us.potatoboy.invview;

import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.logging.LogUtils;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.TagValueOutput;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class InvView implements ModInitializer {
    private static MinecraftServer minecraftServer;
    public static boolean isTrinkets = false;
    public static boolean isLuckPerms = false;
    public static boolean isApoli = false;
    public static String MOD_ID = "invview";

    @Override
    public void onInitialize() {
        isTrinkets = FabricLoader.getInstance().isModLoaded("trinkets");
        isLuckPerms = FabricLoader.getInstance().isModLoaded("luckperms");
        isApoli = FabricLoader.getInstance().isModLoaded("apoli");

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            LiteralCommandNode<CommandSourceStack> viewNode = Commands
                    .literal("view")
                    .requires(PermissionPredicates.require(id(".command.root"), PermissionLevel.GAMEMASTERS))
                    .build();

            LiteralCommandNode<CommandSourceStack> invNode = Commands
                    .literal("inv")
                    .requires(PermissionPredicates.require(id("command.inv"), PermissionLevel.GAMEMASTERS))
                    .then(Commands.argument("target", GameProfileArgument.gameProfile())
                            .executes(ViewCommand::inv))
                    .build();

            LiteralCommandNode<CommandSourceStack> echestNode = Commands
                    .literal("echest")
                    .requires(PermissionPredicates.require(id("command.echest"), PermissionLevel.GAMEMASTERS))
                    .then(Commands.argument("target", GameProfileArgument.gameProfile())
                            .executes(ViewCommand::eChest))
                    .build();

//            LiteralCommandNode<ServerCommandSource> trinketNode = CommandManager
//                    .literal("trinket")
//                    .requires(Permissions.require("invview.command.trinket", 2))
//                    .then(CommandManager.argument("target", GameProfileArgumentType.gameProfile())
//                            .executes(ViewCommand::trinkets))
//                    .build();
//
//            LiteralCommandNode<ServerCommandSource> apoliNode = CommandManager
//                    .literal("origin-inv")
//                    .requires(Permissions.require("invview.command.origin", 2))
//                    .then(CommandManager.argument("target", GameProfileArgumentType.gameProfile())
//                            .executes(ViewCommand::apoli))
//                    .build();

            dispatcher.getRoot().addChild(viewNode);
            viewNode.addChild(invNode);
            viewNode.addChild(echestNode);

            if (isTrinkets) {
//                viewNode.addChild(trinketNode);
            }
            if (isApoli) {
//                viewNode.addChild(apoliNode);
            }
        });

        ServerLifecycleEvents.SERVER_STARTING.register(this::onLogicalServerStarting);
    }

    private void onLogicalServerStarting(MinecraftServer server) {
        minecraftServer = server;
    }

    public static MinecraftServer getMinecraftServer() {
        return minecraftServer;
    }

    // Taken from net.minecraft.world.PlayerSaveHandler.savePlayerData(), which is a protected method
    public static void savePlayerData(ServerPlayer player) {
       File playerDataDir = minecraftServer.getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile();
       	try (ProblemReporter.ScopedCollector logging = new ProblemReporter.ScopedCollector(player.problemPath(), LogUtils.getLogger())) {
			TagValueOutput nbtWriteView = TagValueOutput.createWithContext(logging, player.registryAccess());
			player.saveWithoutId(nbtWriteView);
			Path path = playerDataDir.toPath();
			Path path2 = Files.createTempFile(path, player.getStringUUID() + "-", ".dat");
			CompoundTag nbtCompound = nbtWriteView.buildResult();
			NbtIo.writeCompressed(nbtCompound, path2);
			Path path3 = path.resolve(player.getStringUUID() + ".dat");
			Path path4 = path.resolve(player.getStringUUID() + ".dat_old");
			Util.safeReplaceFile(path3, path2, path4);
		} catch (Exception var11) {
			LogUtils.getLogger().warn("Failed to save player data for {}", player.getName().getString());
		}
   }

   public static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(MOD_ID, path);
   }
}
