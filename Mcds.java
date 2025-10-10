package net.madias.mcds;

import org.bukkit.plugin.java.JavaPlugin;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public final class Mcds extends JavaPlugin {
    private Bridge bridge;
    private DiscordChatAdapter discordAdapter;
    private TelegramChatAdapter telegramAdapter;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        bridge = new Bridge();

        MinecraftChatAdapter mcAdapter = new MinecraftChatAdapter();
        getServer().getPluginManager().registerEvents(mcAdapter, this);
        bridge.addAdapter(mcAdapter);
        getLogger().info("[MCDS] Minecraft adapter enabled!");

        String discordToken = getConfig().getString("discord-token");
        String discordChannelId = getConfig().getString("discord-channel-id");
        String messageFormat = getConfig().getString("message-format", "%role%%user% » %msg%");

        try {
            discordAdapter = new DiscordChatAdapter(discordToken, discordChannelId, messageFormat);
            bridge.addAdapter(discordAdapter);
            getLogger().info("[MCDS] Discord adapter enabled!");
        } catch (Exception e) {
            getLogger().severe("[MCDS] Failed to start Discord adapter: " + e.getMessage());
        }

        String telegramToken = getConfig().getString("telegram-bot-token");
        String telegramUsername = getConfig().getString("telegram-bot-username");
        String telegramChatId = getConfig().getString("telegram-chat-id");

        if (telegramToken != null && !telegramToken.isEmpty() &&
            !telegramToken.equals("YOUR_TELEGRAM_BOT_TOKEN_HERE")) {
            try {
                telegramAdapter = new TelegramChatAdapter(telegramToken, telegramUsername, telegramChatId);
                TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
                botsApi.registerBot(telegramAdapter);
                bridge.addAdapter(telegramAdapter);
                getLogger().info("[MCDS] Telegram adapter enabled!");
            } catch (Exception e) {
                getLogger().severe("[MCDS] Failed to start Telegram adapter: " + e.getMessage());
            }
        } else {
            getLogger().info("[MCDS] Telegram adapter skipped (not configured).");
        }

        getServer().getPluginManager().registerEvents(new LovelyListener(), this);

        getLogger().info("[MCDS] Bridge enabled with " + bridge.getAdapterCount() + " adapters!");
    }

    @Override
    public void onDisable() {
        if (discordAdapter != null) {
            discordAdapter.shutdown();
        }
        getLogger().info("[MCDS] Plugin has been disabled!");
    }
}
