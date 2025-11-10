package dev.loststring.utils;


import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class MessageUtils {

    public static Component colored(String color){
        return LegacyComponentSerializer.legacyAmpersand().deserialize(color);
    }

    public static void sendMessage(CommandSender sender, String message){
        sender.sendMessage(colored(message));
    }

    public static void sendMessage(Player sender, String message){
        sender.sendMessage(colored(message));
    }

    public static void consoleMessage(String message){
        Bukkit.getConsoleSender().sendMessage(colored(message));
    }

    /**
     * Replaces variables in messages
     * @param var map of variables (key + value)
     * @param s message to replace
     * @return message replaced
     */
    public static String replaceVariables(Map<String, String> var, String s){
        for(String key : var.keySet()){
            String value = var.get(key);
            s = s.replaceAll(key, value);
        }
        return s;
    }
}
