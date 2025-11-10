package dev.loststring.commands;

import dev.loststring.BlockRender;
import dev.loststring.handerls.BRCommand;
import dev.loststring.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.List;

public class ReloadCommand implements BRCommand {

    private final BlockRender plugin;

    public ReloadCommand(BlockRender plugin){
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "reload";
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
        return false;
    }

    @Override
    public void execute(CommandSender sender, Command command, String label, String[] args) {
        MessageUtils.sendMessage(sender, plugin.getMainConfig().getMessage("reload"));
        plugin.getMainConfig().reload();
    }

    @Override
    public List<String> tabComplete(CommandSender sender, Command command, String label, String[] args) {
        return List.of();
    }
}
