package com.kuklin.aiassistantcalendar.telegram.handlers;

import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.kuklin.aiassistantcalendar.entities.TelegramUser;
import com.kuklin.aiassistantcalendar.models.ActionKnot;
import com.kuklin.aiassistantcalendar.models.calendar.CalendarEventAiResponse;
import com.kuklin.aiassistantcalendar.services.ActionKnotService;
import com.kuklin.aiassistantcalendar.services.CalendarService;
import com.kuklin.aiassistantcalendar.services.OpenAiIntegrationService;
import com.kuklin.aiassistantcalendar.services.TelegramService;
import com.kuklin.aiassistantcalendar.telegram.utils.Command;
import com.kuklin.aiassistantcalendar.telegram.utils.ThreadUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
@Slf4j
public class CalendarEventUpdateHandler implements UpdateHandler {
    private final TelegramService telegramService;
    private final OpenAiIntegrationService openAiIntegrationService;
    private final CalendarService calendarService;
    private final ActionKnotService actionKnotService;
    private static final String VOICE_ERROR_MESSAGE =
            "Ошибка! Не получилось обработать голосовое сообщение";
    private static final String ERROR_MESSAGE =
            "Не получилось добавить мероприятие в календарь!";

    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        Message message = update.getMessage();
        Long chatId = message.getChatId();
        if (telegramUser.getCalendarId() == null) {
            telegramService.sendReturnedMessage(chatId, SetCalendarIdUpdateHandler.CALENDAR_IS_NULL_MSG);
            return;
        }

        String request = message.hasVoice() ? processVoiceMessage(message) : message.getText();

        ActionKnot actionKnot = actionKnotService.getActionKnotOrNull(request);
        try {
            if (actionKnot.getAction() == ActionKnot.Action.EVENT_ADD) {
                CalendarEventAiResponse calendarRequest = actionKnot.getCalendarEventAiResponse();

                Event event = calendarService.addEventInCalendar(calendarRequest, telegramUser.getCalendarId());
                sendEventMessage(chatId, event);

            } else if (actionKnot.getAction() == ActionKnot.Action.EVENT_DELETE) {
                List<Event> eventsForRemoving =
                        calendarService.removeEventInCalendarByMessage(telegramUser.getCalendarId(), actionKnot);

                eventsForRemoving.forEach(event -> {
                    sendEventMessage(chatId, event);
                    ThreadUtil.sleep(100);
                });
            }
        } catch (IOException e) {
            log.error(ERROR_MESSAGE, e);
            telegramService.sendReturnedMessage(chatId, ERROR_MESSAGE);
        }

    }

    private void sendEventMessage(Long chatId, Event event) {
        telegramService.sendReturnedMessage(
                chatId,
                getResponseString(event),
                getInlineMessage(event.getId()),
                null
        );
    }

        public static String getResponseString(Event event) {

        StringBuilder stringBuilder = new StringBuilder();
        String description = event.getDescription() != null
                ? event.getDescription()
                : "Не указано";

        stringBuilder.append("<b>ID:</b> ").append(event.getId()).append("\n");
        stringBuilder.append("<b>Мероприятие:</b> ").append(event.getSummary()).append("\n");
        stringBuilder.append("<b>Описание:</b> ").append(description).append("\n");
        stringBuilder.append("<b>Начало:</b> ").append(formatHumanReadable(event.getStart())).append("\n");
        stringBuilder.append("<b>Конец:</b> ").append(formatHumanReadable(event.getEnd()));

        return stringBuilder.toString();
    }

    private static String formatHumanReadable(EventDateTime eventDateTime) {
        OffsetDateTime offsetDateTime = OffsetDateTime.parse(eventDateTime.getDateTime().toString());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy 'года', HH:mm", new Locale("ru"));
        String formatted = offsetDateTime.format(formatter);

        // Добавляем реальный оффсет
        return formatted + " (" + offsetDateTime.getOffset().toString() + ")";
    }

    private String processVoiceMessage(Message message) {
        Long chatId = message.getChatId();
        String request = convertVoiceToText(message);

        if (request == null) {
            telegramService.sendReturnedMessage(chatId, VOICE_ERROR_MESSAGE);
        }

        log.info(request);
        return request;
    }

    private String convertVoiceToText(Message message) {
        log.info("Скачивание аудиофайла с телеграмма...");
        String fileId = message.getVoice().getFileId();
        byte[] inputAudioFile = telegramService.downloadFileOrNull(fileId);
        if (inputAudioFile == null) {
            log.info("Аудиофайла не существует.");
            return null;
        }
        return openAiIntegrationService.fetchAudioResponse(inputAudioFile);
    }

    public static InlineKeyboardMarkup getInlineMessage(String eventId) {
        String callbackData = Command.DELETE.getCommandText() + " " + eventId;
        String buttonText = "Удалить";

        InlineKeyboardButton button = new InlineKeyboardButton();
        button.setText(buttonText);
        button.setCallbackData(callbackData);

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(Collections.singletonList(Collections.singletonList(button)));

        return markup;
    }

    @Override
    public String getHandlerListName() {
        return Command.VOICE.getCommandText();
    }
}
