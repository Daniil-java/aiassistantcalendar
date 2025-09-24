package com.kuklin.aiassistantcalendar.telegram.handlers;

import com.kuklin.aiassistantcalendar.entities.TelegramUser;
import com.kuklin.aiassistantcalendar.services.TelegramService;
import com.kuklin.aiassistantcalendar.telegram.utils.Command;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartUpdateHandler implements UpdateHandler {

    private static final String START_MESSAGE =
            """
            Здравствуй, пользователь!
            Это прототип бота-ассистент. Он нуждается в настройке.
            
            Укажи идентификатор своего календаря при помощи команды /set calendarId
            Идентификатор можно найти в настройках google-календаря. Вкладка "Интеграция календаря".
            
            Предоставь доступ на изменение мероприятий, в настройках твоего календаря для этого бота:
            https://calendar.google.com/calendar/u/0/r/settings/calendar/YWNjZWU0ODc0OWI3NzItgbot-calendar-assistante@tg-bot-assistent-calendar.iam.gserviceaccount.com
            
            Чтобы добавить мероприятие в свой календарь - опиши запланированое мероприятие, в свободном формате. Укажи название мероприятия, когда оно начнется и сколько будет длиться. И бот создаст мероприятие в гугл календаре, по ссылке ниже
            Пример: 
            "Завтра у меня будет встреча в 3 часа дня, длительностью 2 часа"
            
            Напиши /today, чтобы узнать расписание на сегодня.
            
            Пожалуйста, не ругайтесь. 
            Вы также можете отправить голосовое сообщение!
            """;
    private final TelegramService telegramService;

    @Override
    public void handle(Update update, TelegramUser telegramUser) {
        log.info(update.toString());
        telegramService.sendReturnedMessage(update.getMessage().getChatId(), START_MESSAGE);
    }

    @Override
    public String getHandlerListName() {
        return Command.START.getCommandText();
    }
}
