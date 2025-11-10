package dev.loststring.commands;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;

import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.*;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.transform.Transform;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.regions.TransformRegion;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.block.BlockState;
import dev.loststring.BlockRender;
import dev.loststring.configs.MainConfig;
import dev.loststring.handerls.BRCommand;
import dev.loststring.utils.MessageUtils;
import dev.loststring.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class LoadCommand implements BRCommand {
    private final BlockRender plugin;

    public LoadCommand(BlockRender plugin){
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "load";
    }

    @Override
    public boolean hasPermission() {
        return true;
    }

    @Override
    public String getPermission() {
        return "blockrender.admin";
    }

    @Override
    public boolean onlyPlayer() {
        return true;
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player player)) return;
        MainConfig mainConfig = plugin.getMainConfig();
        if(args.length >= 1){
            String name = args[0];
            try{
                ClipboardHolder clipboardHolder = plugin.getRender(name);
                if(clipboardHolder == null){
                    MessageUtils.sendMessage(player, mainConfig.getMessage("notExist"));
                    return;
                }
                LocalSession localSession = Utils.getLocalSession(player);
                localSession.setClipboard(clipboardHolder);
                Map<String, String> variables = new HashMap<>();
                variables.put("%name%", name);
                MessageUtils.sendMessage(player, MessageUtils.replaceVariables(variables, mainConfig.getMessage("load")));
                Location location = player.getLocation();
                if(args.length == 1){
                    Utils.loadRender(clipboardHolder, location, false, "VERTICAL", plugin, sender);
                } else if (args.length == 2) {
                    Utils.loadRender(clipboardHolder, location, false, args[1], plugin, sender);
                } else if (args.length == 3) {
                    Utils.loadRender(clipboardHolder, location, Boolean.parseBoolean(args[2]), args[1], plugin, sender);
                }else {
                    Utils.loadRender(clipboardHolder, location, false, "VERTICAL", plugin, sender);
                }
            } catch (Exception ex) {
                MessageUtils.sendMessage(sender, "&4Error al ejecutar el comando");
                ex.printStackTrace();
                return;
            }
        } else {
            MessageUtils.sendMessage(sender, "&#B81111Uso correcto: &7/blockrender load <name> [orientation] [reversed]");
        }
    }


    @Override
    public List<String> tabComplete(CommandSender sender, Command command, String label, String[] args) {
        if(args.length == 2){
            return List.of("HORIZONTAL", "VERTICAL");
        } else if (args.length == 3) {
            return List.of("true", "false");
        }
        return List.of();
    }
}
