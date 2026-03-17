package com.example.FinanceTrackerBotV2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;

@Component
public class FinanceTrackerBot implements SpringLongPollingBot {
    private final UpdateConsumer updateConsumer;
    @Value("${bot-token}")
    private String token;

    public FinanceTrackerBot(UpdateConsumer updateConsumer, String[] hotel) {
        this.updateConsumer = updateConsumer;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return updateConsumer;
    }
}
