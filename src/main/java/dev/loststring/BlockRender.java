package dev.loststring;


import com.sk89q.worldedit.entity.Player;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.*;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import dev.loststring.commands.LoadCommand;
import dev.loststring.commands.ReloadCommand;
import dev.loststring.commands.SaveCommand;
import dev.loststring.configs.MainConfig;
import dev.loststring.handerls.CommandHandler;
import dev.loststring.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.*;

public class BlockRender extends JavaPlugin {

    private CommandHandler commandHandler;
    private MainConfig mainConfig;
    private String name = "&c[&7BlockRender&c] ";

    @Override
    public void onEnable(){
        // Find WorldEdit or FAWE
        PluginManager pluginManager = Bukkit.getPluginManager();
        Plugin pl = pluginManager.getPlugin("WorldEdit") == null ? pluginManager.getPlugin("FastAsyncWorldEdit") : pluginManager.getPlugin("WorldEdit");
        if(pl == null){
            MessageUtils.consoleMessage(name+"&4WorldEdit o FastAsyncWorldEdit no encontrados");
            MessageUtils.consoleMessage(name+"&4Apagando el plugin...");
            pluginManager.disablePlugin(this);
            return;
        }else {
            MessageUtils.consoleMessage(name+"&aPlugin encontrado: &b"+ pl.getName() );
        }
        // Creates the command handler
        this.commandHandler = new CommandHandler(this);
        PluginCommand pluginCommand = this.getCommand("blockrender");
        if(pluginCommand != null){
            pluginCommand.setExecutor(commandHandler);
            pluginCommand.setTabCompleter(commandHandler);
            addCommands();
        }
        // Register main config
        this.mainConfig = new MainConfig(this);

    }

    @Override
    public void onDisable(){
        if(this.commandHandler != null){
            this.commandHandler.clear();
        }
    }

    @Override
    public @NotNull FileConfiguration getConfig(){
        return mainConfig.getConfig();
    }

    public MainConfig getMainConfig(){
        return mainConfig;
    }

    public void addCommands(){
        commandHandler.addCommandHandler(new ReloadCommand(this));
        commandHandler.addCommandHandler(new SaveCommand(this));
        commandHandler.addCommandHandler(new LoadCommand(this));
    }

    public CommandHandler getCommandHandler(){ return commandHandler; }

    /**
     * Load a render (schematic) by name
     * @param name schematic name
     * @return the clipboard saved if exists, may be null if not exist
     */
    public @Nullable ClipboardHolder getRender(String name){
        String schemName = name+".schem";
        try{
            File file = new File(getDataFolder() + File.separator + "renders", schemName);
            if(!file.exists()) return null;
            Clipboard clipboard = null;
            ClipboardFormat clipboardFormat = ClipboardFormats.findByFile(file);
            if(clipboardFormat == null){
                return null;
            }
            ClipboardReader reader = clipboardFormat.getReader(new FileInputStream(file));
            clipboard = reader.read();
            if(clipboard != null){
                return new ClipboardHolder(clipboard);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    /**
     * Save a structure has a schematic
     * @param name structure name
     * @param clipboard clipboard to save
     * @return `true` if was saved successfully
     */
    @SuppressWarnings("deprecation")
    public boolean saveRender(String name, ClipboardHolder clipboard) {
        if(clipboard == null){
            return false;
        }
        try{
            File file = new File(getDataFolder() +File.separator+ "renders", name+".schem");
            if(!file.getParentFile().exists()){
                file.getParentFile().mkdirs();
            }
            ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_SCHEMATIC.getWriter(new FileOutputStream(file));
            writer.write(clipboard.getClipboard());
            writer.close();
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

}