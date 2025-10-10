package net.madias.mcds;

import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class LovelyListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        String playerName = event.getPlayer().getName();

        event.setJoinMessage(null);

        String broadcast = ChatColor.GREEN + "Welcome " + ChatColor.AQUA + playerName + ChatColor.GREEN + " to the server!";
        event.getPlayer().getServer().broadcastMessage(broadcast);

        event.getPlayer().sendMessage(ChatColor.LIGHT_PURPLE + "Welcome, " + playerName + "! Enjoy your stay!");
    }
}
