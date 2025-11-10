package dev.loststring.commands;

import com.sk89q.worldedit.EmptyClipboardException;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.BuiltInClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import dev.loststring.BlockRender;
import dev.loststring.configs.MainConfig;
import dev.loststring.handerls.BRCommand;
import dev.loststring.utils.MessageUtils;
import dev.loststring.utils.Utils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SaveCommand implements BRCommand {
    private final BlockRender plugin;

    public SaveCommand(BlockRender plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "save";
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
    @SuppressWarnings("deprecation")
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        if(!(sender instanceof Player player)) return;
        MainConfig mainConfig = plugin.getMainConfig();
        if(args.length == 1){
            String name = args[0];
            try{
                // Añadir que si no hay clipboard, crearla con las seleciones de we
                ClipboardHolder region = Utils.getClipBoard(player);
                if(region == null){
                    return;
                }
                if(plugin.saveRender(name, region)){
                    Map<String, String> placeholders = new HashMap<>();
                    placeholders.put("%name%", name);
                    MessageUtils.sendMessage(player, MessageUtils.replaceVariables(placeholders, mainConfig.getMessage("saved")));
                }else {
                    MessageUtils.sendMessage(player, "Error");
                }
            } catch (Exception ex) {
                if(ex instanceof IncompleteRegionException){
                    MessageUtils.sendMessage(sender, mainConfig.getMessage("selection"));
                    return;
                }
                if(ex instanceof EmptyClipboardException){
                    MessageUtils.sendMessage(sender, mainConfig.getMessage("selection"));
                    MessageUtils.sendMessage(sender, "Clipboard");
                    return;
                }
                MessageUtils.sendMessage(player, "&4Ocurrio un error en el comando");
                ex.printStackTrace();
                return;
            }
        }else {
            MessageUtils.sendMessage(sender, "&#B81111Uso correcto: &7/blockrender save <name>");
        }
    }

    @Override
    public List<String> tabComplete(CommandSender sender, Command command, String label, String[] args) {
        return List.of();
    }
}
