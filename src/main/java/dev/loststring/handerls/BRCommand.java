package dev.loststring.handerls;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.List;

public interface BRCommand {

    /**
     * Defines the command name
     * @return command name
     */
    public String getName();

    /**
     * Defines if the executor require permission to execute this command
     * @return need permissions
     */
    public boolean hasPermission();

    /**
     * Defines the required permission to execute this command
     * @return permission
     */
    public String getPermission();

    /**
     * Defines if only player can execute this command
     * @return onlyPlayer
     */
    public boolean onlyPlayer();
    public void execute(CommandSender sender, Command command , String label, String[] args);
    public List<String> tabComplete(CommandSender sender, Command command, String label, String[] args);

}
