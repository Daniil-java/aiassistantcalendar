package com.kuklin.aiassistantcalendar.telegram.handlers;

import com.kuklin.aiassistantcalendar.entities.TelegramUser;
import com.kuklin.aiassistantcalendar.services.CalendarService;
import com.kuklin.aiassistantcalendar.services.TelegramService;
import com.kuklin.aiassistantcalendar.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.IOException;

@RequiredArgsConstructor
@Component
public class DeleteUpdateHandler implements UpdateHandler{
    private final TelegramService telegramService;
    private final CalendarService calendarService;
    private static final String ERROR_MSG = "Не получилось удалить мероприятие";
    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        CallbackQuery callback = update.getCallbackQuery();
        Long chatId = callback.getMessage().getChatId();
        Integer messageId = callback.getMessage().getMessageId();

        String[] data = callback.getData().split(" ");
        String eventId = data[1];

        try {
            calendarService.removeEventInCalendar(
                    eventId,
                    telegramUser.getCalendarId()
            );
            telegramService.sendDeleteMessage(chatId, messageId);
        } catch (IOException e) {
            telegramService.sendReturnedMessage(chatId, ERROR_MSG);
        }
    }

    @Override
    public String getHandlerListName() {
        return Command.DELETE.getCommandText();
    }
}
