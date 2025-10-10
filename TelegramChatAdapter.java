package net.madias.mcds;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.function.Consumer;

public class TelegramChatAdapter extends TelegramLongPollingBot implements ChatAdapter {
    private final String botToken;
    private final String botUsername;
    private final String chatId;
    private Consumer<String> handler;

    public TelegramChatAdapter(String botToken, String botUsername, String chatId) {
        this.botToken = botToken;
        this.botUsername = botUsername;
        this.chatId = chatId;
    }

    @Override
    public void sendMessage(String message) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(stripColorCodes(message));

        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            System.err.println("[MCDS] Failed to send Telegram message: " + e.getMessage());
        }
    }

    @Override
    public void onMessageReceived(Consumer<String> handler) {
        this.handler = handler;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            String chatIdReceived = update.getMessage().getChatId().toString();

            if (chatIdReceived.equals(this.chatId)) {
                String username = update.getMessage().getFrom().getFirstName();
                String text = update.getMessage().getText();

                if (handler != null && !text.isEmpty()) {
                    String formatted = "§b[tg] §r" + username + " » " + text;
                    handler.accept(formatted);
                }
            }
        }
    }

    private String stripColorCodes(String message) {
        if (message == null) return null;

        message = message.replaceAll("§x(§[0-9a-fA-F]){6}", "");

        message = message.replaceAll("§.", "");

        return message;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }
}
