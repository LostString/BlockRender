package dev.loststring.handerls;

import dev.loststring.BlockRender;
import dev.loststring.utils.MessageUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CommandHandler implements CommandExecutor, TabCompleter {

    public CommandHandler(BlockRender plugin){
        this.plugin = plugin;
        this.commandList = new HashMap<>();
    }
    private BlockRender plugin;
    private final Map<String,BRCommand> commandList;

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if(args.length >= 1){
            String name = args[0];
            BRCommand cmd = commandList.get(name);
            if(cmd == null){
                commandSender.sendMessage(MessageUtils.colored("&#B81111Error: Subcomando no reconocido"));
                // commandSender.sendMessage(commandList.keySet().toString());
                return false;
            }
            if(cmd.hasPermission() && !commandSender.hasPermission(cmd.getPermission())){
                MessageUtils.sendMessage(commandSender, plugin.getMainConfig().getMessage("noPermission"));
                return false;
            }
            if( cmd.onlyPlayer() && !(commandSender instanceof Player)){
                MessageUtils.sendMessage(commandSender, plugin.getMainConfig().getMessage("onlyPlayer"));
                return false;
            }
            cmd.execute(commandSender, command, s, Arrays.copyOfRange(args, 1, args.length));
        }else {
            commandSender.sendMessage(MessageUtils.colored("&#B81111Error: Subcomando no reconocido"));
            // commandSender.sendMessage(commandList.keySet().toString());
        }
        return false;
    }

    public void addCommandHandler(@NotNull BRCommand command){
        commandList.put(command.getName(), command);
    }

    public void clear(){
        this.commandList.clear();
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if(args.length >= 1){
            String name = args[0];
            BRCommand cmd = commandList.get(name);
            if(cmd != null){
                return cmd.tabComplete(commandSender, command, s, Arrays.copyOfRange(args, 1, args.length));
            }
        }
        return commandList.keySet().stream().toList();
    }
}
