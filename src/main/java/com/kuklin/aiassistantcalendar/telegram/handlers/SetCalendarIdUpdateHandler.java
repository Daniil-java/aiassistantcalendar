package com.kuklin.aiassistantcalendar.telegram.handlers;

import com.kuklin.aiassistantcalendar.entities.TelegramUser;
import com.kuklin.aiassistantcalendar.services.TelegramService;
import com.kuklin.aiassistantcalendar.services.TelegramUserService;
import com.kuklin.aiassistantcalendar.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
public class SetCalendarIdUpdateHandler implements UpdateHandler{
    private final TelegramService telegramService;
    private final TelegramUserService telegramUserService;
    private static final String SUCCESS_MSG = "Календарь установлен";
    private static final String ERROR_MSG = "Неверный формат команды";
    public static final String CALENDAR_IS_NULL_MSG = "Вам необходимо установить свой календарь! Для инструкций введите команду /start";
    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        //Ожидается сообщение формата /set calendarId
        Message message = update.getMessage();
        Long chatId = message.getChatId();

        String calendarId = extractCalendarId(message.getText());
        if (calendarId == null) {
            telegramService.sendReturnedMessage(chatId, ERROR_MSG);
        }

        telegramUser = telegramUserService.updateUser(telegramUser.setCalendarId(calendarId));
        telegramService.sendReturnedMessage(chatId, SUCCESS_MSG);
    }

    private String extractCalendarId(String message) {
        String[] parts = message.split(" ");

        if (parts.length != 2) return null;
        return parts[1];
    }

    @Override
    public String getHandlerListName() {
        return Command.SET_CALENDARID.getCommandText();
    }
}
