package dev.loststring.utils;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.EmptyClipboardException;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.extension.platform.Actor;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.session.SessionManager;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.block.BlockState;
import dev.loststring.BlockRender;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

public class Utils {

    /**
     * Get a player selected region with WorldEdit
     * @param player player
     * @return region selected or null if not was selected region
     */
    public static @Nullable Region getRegion(Player player) throws IncompleteRegionException{
        LocalSession localSession = getLocalSession(player);
        Region region = null;
        World world = localSession.getSelectionWorld();

        if(world == null) throw new IncompleteRegionException();

        region = localSession.getSelection(world);
        return region;
    }

    /**
     * Get the local session of a player
     * @param player player
     * @return local session
     */
    public static LocalSession getLocalSession(Player player){
        com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
        SessionManager sessionManager = getWE().getWorldEdit().getSessionManager();
        return sessionManager.get(actor);
    }

    /**
     * Get the current player clipboard
     * @param player player
     * @return clipboard or null
     */
    public static @Nullable ClipboardHolder getClipBoard(Player player) throws IncompleteRegionException, EmptyClipboardException{
        LocalSession localSession = getLocalSession(player);
        Actor actor = BukkitAdapter.adapt(player);
        // Create an edit session
        EditSession editSession = getWE().createEditSession(player);
        Region region = getRegion(player);
        if(region == null) return null;
        BlockArrayClipboard blockArrayClipboard = new BlockArrayClipboard(region);
        blockArrayClipboard.setOrigin(localSession.getPlacementPosition(actor));
        // create a copy of the clipboard
        ForwardExtentCopy copy = new ForwardExtentCopy(editSession, region,blockArrayClipboard, region.getMinimumPoint());

        Operations.completeLegacy(copy);
        localSession.setClipboard(new ClipboardHolder(blockArrayClipboard));
        return localSession.getClipboard();
    }

    public static WorldEditPlugin getWE(){
        return WorldEditPlugin.getInstance();
    }

    @SuppressWarnings("deprecation")
    public static void loadRender(ClipboardHolder clipboardHolder, Location location, boolean reversed, String type, BlockRender plugin, CommandSender player){
        long seconds = plugin.getConfig().getInt("config.time") * 20L;
        try{
            Clipboard clipboard = clipboardHolder.getClipboard();
            new BukkitRunnable(){

                final int cLayers = clipboard.getMaximumPoint().y() - clipboard.getMinimumPoint().y();
                final int xLayers = clipboard.getMaximumPoint().x() - clipboard.getMinimumPoint().x();
                final int layers = type.equalsIgnoreCase("HORIZONTAL") ? xLayers : cLayers;
                int currentLayer = reversed ? layers : 1;
                @Override
                public void run(){
                    int per = plugin.getConfig().getInt("config.perLayer");
                    for (int i =0; i <= per; i++){
                        int l = currentLayer + i;
                        if(type.equalsIgnoreCase("HORIZONTAL")){
                            loadH(clipboardHolder, location, l, plugin);
                        }else {
                            loadV(clipboardHolder, location, l, plugin);
                        }
                    }


                    if(currentLayer > layers || currentLayer <= 0){
                        this.cancel();
                        MessageUtils.sendMessage(player, plugin.getMainConfig().getMessage("finished"));
                        return;
                    }
                    if(reversed){
                        currentLayer = currentLayer - per;
                    }else {
                        currentLayer = currentLayer + per;
                    }

                }

            }.runTaskTimer(plugin, 0L, seconds);
        }catch (Exception err){
            MessageUtils.consoleMessage("Error al cargar un render:" + err.getMessage());
        }
    }

    @SuppressWarnings("deprecation")
    public static void loadV(ClipboardHolder clipboardHolder, Location location, int layer, BlockRender plugin) {
        try {
            Clipboard clipboard = clipboardHolder.getClipboard();
            BlockVector3 origin = clipboard.getOrigin();
            BlockVector3 pasteBase = BlockVector3.at(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            for (int x = clipboard.getMinimumPoint().x(); x <= clipboard.getMaximumPoint().x(); x++) {
                for (int y = clipboard.getMinimumPoint().y(); y <= clipboard.getMaximumPoint().y(); y++) {
                    for (int z = clipboard.getMinimumPoint().z(); z <= clipboard.getMaximumPoint().z(); z++) {
                        BlockVector3 vec = BlockVector3.at(x, y, z);
                        BlockState blockState = clipboard.getBlock(vec);

                        BlockVector3 relative = vec.subtract(origin);
                        BlockVector3 target = pasteBase.add(relative);
                        int cLayer = clipboard.getMaximumPoint().y() - y;
                        if(layer == cLayer){
                            spawnParticle(plugin, new Location(location.getWorld(), target.x(), target.y(), target.z()));
                            Block block = location.getWorld().getBlockAt(target.x(), target.y(), target.z());
                            block.setBlockData(BukkitAdapter.adapt(blockState));
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("deprecation")
    public static void loadH(ClipboardHolder clipboardHolder, Location location, int layer, BlockRender plugin) {
        try {
            Clipboard clipboard = clipboardHolder.getClipboard();
            BlockVector3 origin = clipboard.getOrigin();
            BlockVector3 pasteBase = BlockVector3.at(location.getBlockX(), location.getBlockY(), location.getBlockZ());
            for (int x = clipboard.getMinimumPoint().x(); x <= clipboard.getMaximumPoint().x(); x++) {
                for (int y = clipboard.getMinimumPoint().y(); y <= clipboard.getMaximumPoint().y(); y++) {
                    for (int z = clipboard.getMinimumPoint().z(); z <= clipboard.getMaximumPoint().z(); z++) {
                        BlockVector3 vec = BlockVector3.at(x, y, z);
                        BlockState blockState = clipboard.getBlock(vec);

                        if (!blockState.getBlockType().getMaterial().isAir()) {
                            BlockVector3 relative = vec.subtract(origin);
                            BlockVector3 target = pasteBase.add(relative);
                            int cLayer = clipboard.getMaximumPoint().x() - x;
                            if(layer == cLayer){
                                spawnParticle(plugin, new Location(location.getWorld(), target.x(), target.y(), target.z()));
                                Block block = location.getWorld().getBlockAt(target.x(), target.y(), target.z());
                                block.setBlockData(BukkitAdapter.adapt(blockState));
                            }

                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void spawnParticle(BlockRender plugin, Location location){
        String particleName = plugin.getConfig().getString("config.particle.effect", "DUST");
        int amount = plugin.getConfig().getInt("config.particle.amount");
        Particle particle = Particle.valueOf(particleName);
        String[] color = plugin.getConfig().getString("config.particle.color", "0;0;0").split(";");
        int red = Integer.parseInt(color[0]);
        int green = Integer.parseInt(color[1]);
        int blue = Integer.parseInt(color[2]);
        Particle.DustOptions op = new Particle.DustOptions(Color.fromBGR(red, green,blue), 1);
        String[] offset = plugin.getConfig().getString("config.particle.offset", "0.1;0.1;0.1").split(";");
        location.getWorld().spawnParticle(particle, location, amount, Double.parseDouble(offset[0]), Double.parseDouble(offset[1]), Double.parseDouble(offset[2]), op);
        location.getWorld().playSound(location, Sound.BLOCK_STONE_PLACE, 10, 1);
    }

}
