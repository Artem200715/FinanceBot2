package com.example.FinanceTrackerBotV2;

import db.Transactions;
import func.TransactionService;
import func.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final TransactionService transactionService;
    public UpdateConsumer(@Value("${bot-token}") String botToken, TransactionService transactionService) {
        this.telegramClient = new OkHttpTelegramClient(botToken);
        this.transactionService = transactionService;
    }

    @Override
    public void consume(Update update) {
        Long chatId = update.getMessage().getChatId();
        String messageText = update.getMessage().getText();
        String username = update.getMessage().getChat().getUserName();
        String[] arr = messageText.split(" ", 2);
        if (update.hasMessage() && messageText.equals("/start")) {
            sendMessage(chatId, "Приветствую, этот бот лишь тестировочный, разработчик только учится работать с базой данных, так что сильно много ожидать от этого бота не стоит, для добавления операции впишите команду /add");
        } else if (update.hasMessage() && messageText.equals("/help")) {
            sendMessage(chatId, """
                    /start - для начального сообщения
                    /add [операция] - для добавления операции (например /add -2000/+30000)
                    /delete [гггг-мм-дд] - для удаления дня
                    /stats [day/week/month] - для отображения операций за месяц""");
        } else if (update.hasMessage() && arr.length == 2) {
            if (update.hasMessage() && Objects.equals(arr[0], "/add")) {
                String[] transact = arr[1].replace(" ", "").split("\\b");
                String type = transact[0];
                int value = Integer.parseInt(transact[1]);
                int arrLength = arr[1].split("\\s+").length;
                if (arrLength == 1 || arrLength == 2) {
                    if (type.equals("+")) {
                        type = "Доход";
                        transactionService.createTransaction(chatId, username, value, type);
                        sendMessage(chatId, "Добавил!");
                    } else if(type.equals("-")) {
                        type = "Расход";
                        transactionService.createTransaction(chatId, username, value, type);
                        sendMessage(chatId, "Добавил!");
                    } else {
                        sendMessage(chatId, "Вы ввели недопустимый знак, введите /help для просмотра инструкции");
                    }

                } else {
                    sendMessage(chatId, "Команда введена неправильно, введите /help для просмотра инструкции");
                }
            } else if (update.hasMessage() && Objects.equals(arr[0], "/delete")) {
                sendMessage(chatId, "пока что функция не доработана");
            } else if (update.hasMessage() && Objects.equals(arr[0], "/stats")) {
                String period = arr[1];
                if (period.equals("day") || period.equals("week") || period.equals("month")) {
                    List<Transactions> transactions = transactionService.pickLastTransactions(chatId, period);
                    ArrayList<String> values = new ArrayList<>();
                    StringBuilder all = new StringBuilder();
                    if (transactions == null) {
                        sendMessage(chatId, "У вас нет транзакций!");
                    } else {
                        for (Transactions tr : transactions) {
                            values.add(tr.getDate().toString() + ": " + ((tr.getType().equals("Доход")) ? "+" : "-") + tr.getValue() + "\n");
                        }
                        for (String j : values) {
                            all.append(j);
                        }
                        sendMessage(chatId, String.valueOf(all));
                    }
                } else {
                    sendMessage(chatId, "Неправильно введены параметры!!!");
                }

            }
        }  else if (update.hasMessage() && messageText.charAt(0) == '/') {
            sendMessage(chatId, "Неизвестная команда❌❌");
        }
    }
    public void sendMessage(Long chatId, String answer) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(answer)
                .build();
        try {
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}
