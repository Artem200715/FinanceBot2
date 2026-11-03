package com.example.FinanceTrackerBotV2;

import db.Transactions;
import func.TransactionService;
import func.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(UpdateConsumer.class);
    private final TelegramClient telegramClient;
    private final TransactionService transactionService;
    public UpdateConsumer(@Value("${bot-token}") String botToken, TransactionService transactionService) {
        this.telegramClient = new OkHttpTelegramClient(botToken);
        this.transactionService = transactionService;
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage()) {
            Long chatId = update.getMessage().getChatId();
            String messageText = update.getMessage().getText();
            String username = update.getMessage().getChat().getUserName();
            if (messageText.equals("/start")) {
                sendMessage(chatId, "Приветствую, этот бот лишь тестировочный, разработчик только учится работать с базой данных, так что сильно много ожидать от этого бота не стоит, для добавления операции впишите команду /add");
                transactionService.setASession(chatId, username, "Ничего");
            } else if (messageText.equals("/help")) {
                sendMessage(chatId, "/start - для начального сообщения\n" +
                                    "/add - для добавления операции\n" +
                                    "/delete - для удаления дня\n" +
                                    "/stats - для отображения операций за месяц");
                transactionService.setASession(chatId, username, "Ничего");
            } else if (messageText.equals("/add")) {
                if (transactionService.checkSession(chatId).equals("Добавление")) {
                    sendMessage(chatId, "Вы уже добавляете транзакции");
                } else {
                    sendMessage(chatId, "Введите транзакцию (+2 000/-3000000):");
                    transactionService.setASession(chatId, username, "Добавление");
                }

            } else if (messageText.equals("/delete")) {
                sendMessage(chatId, "пока что функция не доработана");
            } else if (messageText.equals("/stats")) {
                try {
                    sendButton(chatId, "Какой период хотите просмотреть? (день/неделя/месяц/год)");
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
                transactionService.setASession(chatId, username, "Показ");
            } else if (update.hasMessage() && messageText.equals("/stop")) {
                if (!transactionService.checkSession(chatId).equals("Ничего")) {
                    transactionService.setASession(chatId, username, "Ничего");
                    sendMessage(chatId, "Всё");
                } else {
                    sendMessage(chatId, "Вы и не начинали работу с ботом");
                }
            } else if (messageText.charAt(0) == '/') {
                sendMessage(chatId, "Неизвестная команда❌❌");
            } else if (transactionService.checkSession(chatId).equals("Ничего")) {
                sendMessage(chatId, update.getMessage().getChat().getFirstName() + ", для работы с ботом вам нужно сначала ввести команду, для вывода списка команд впишите /help");
            } else if (transactionService.checkSession(chatId).equals("Добавление")) {
                try {
                    String[] arr = messageText.replace(" ", "").split("", 2);
                    String type = arr[0];
                    int value = Integer.parseInt(arr[1]);
                    if (type.equals("+") || type.equals("-")) {
                        transactionService.createTransaction(chatId, username, value, (type.equals("+") ? "Доход" : "Расход"));
                        sendMessage(chatId, "Транзакция добавлена✔");
                    } else {
                        sendMessage(chatId, "Неправильный формат транзакции!!!");
                    }
                } catch (NumberFormatException e) {
                    sendMessage(chatId, "Неправильный формат транзакции!!!");
                    log.error("Ошибка: ", e);
                }

            } else if (update.hasMessage() && transactionService.checkSession(chatId).equals("Показ")) {
                messageText = messageText.toLowerCase();
                List<Transactions> arr = List.of();
                if (messageText.equals("день") || messageText.equals("неделя") || messageText.equals("месяц") || messageText.equals("год")) {
                    switch (messageText) {
                        case "день" -> {
                            arr = transactionService.pickLastTransactions(chatId, username, "day");
                        }
                        case "неделя" -> {
                            arr = transactionService.pickLastTransactions(chatId, username, "week");
                        }
                        case "месяц" -> {
                            arr = transactionService.pickLastTransactions(chatId, username, "month");
                        }
                        case "год" -> {
                            arr = transactionService.pickLastTransactions(chatId, username, "year");
                        }

                    }
                    StringBuilder all = new StringBuilder();
                    if (arr.isEmpty()) {
                        sendMessage(chatId, "У вас нет транзакций!");
                    } else {
                        for (Transactions tr : arr) {
                            all.append(tr.getDate().toString()).append(": ").append((tr.getType().equals("Доход")) ? "+" : "-").append(tr.getValue()).append("\n");
                        }
                        sendMessage(chatId, all.toString());
                    }

                } else {
                    sendMessage(chatId, "Вы неправильно ввели период!");
                }
            }
        } else if (update.hasCallbackQuery()) {
            Long chatId = update.getCallbackQuery().getMessage().getChatId();
            String username = update.getCallbackQuery().getFrom().getUserName();
            String data = update.getCallbackQuery().getData();
            if (transactionService.checkSession(chatId).equals("Показ")) {
                List<Transactions> arr;
                arr = transactionService.pickLastTransactions(chatId, username, data);
                StringBuilder all = new StringBuilder();
                if (arr.isEmpty()) {
                    sendMessage(chatId, "У вас нет транзакций!");
                } else {
                    for (Transactions tr : arr) {
                        all.append(tr.getDate().toString()).append(": ").append((tr.getType().equals("Доход")) ? "+" : "-").append(tr.getValue()).append("\n");
                    }
                    sendMessage(chatId, all.toString());
                }
            } else if (!transactionService.checkSession(chatId).equals("Показ")) {
                sendMessage(chatId, "Сначала введите команду /stats");
            }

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
    public void sendButton(Long chatId, String answer) throws TelegramApiException {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(answer)
                .build();

        List<InlineKeyboardRow> keyboard = new ArrayList<>();

        keyboard.add(new InlineKeyboardRow(
                createBtn("День", "day"),
                createBtn("Неделя", "week"),
                createBtn("Месяц", "month")
        ));

        keyboard.add(new InlineKeyboardRow(
                createBtn("Год", "year")
        ));

        message.setReplyMarkup(new InlineKeyboardMarkup(keyboard));
        telegramClient.execute(message);
    }
    InlineKeyboardButton createBtn(String name, String data) {
        return InlineKeyboardButton.builder()
                .text(name)
                .callbackData(data)
                .build();
    }
}
