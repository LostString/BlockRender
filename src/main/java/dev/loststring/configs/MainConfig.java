package dev.loststring.configs;

import dev.loststring.BlockRender;
import dev.loststring.manager.ConfigManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class MainConfig {

    private final BlockRender plugin;
    private final ConfigManager configManager;

    // sections
    private ConfigurationSection messagesSection;

    public MainConfig(BlockRender plugin) {
        this.plugin = plugin;
        this.configManager = new ConfigManager("config.yml", null, plugin);
        this.configManager.registerConfig();
        loadConfig();
    }

    public void loadConfig(){
        FileConfiguration configuration = configManager.getConfig();
        messagesSection = configuration.getConfigurationSection("messages");
    }

    public FileConfiguration getConfig(){
        return configManager.getConfig();
    }

    public String getMessage(String message){
        if(messagesSection != null){
            return messagesSection.getString(message);
        }
        return "&cMessages not found";
    }

    public List<String> getMessages(String message){
        if(messagesSection != null){
            return messagesSection.getStringList(message);
        }
        return List.of("&cMessages not found");
    }

    public void reload(){
        configManager.reloadConfig();
        loadConfig();
    }
}
