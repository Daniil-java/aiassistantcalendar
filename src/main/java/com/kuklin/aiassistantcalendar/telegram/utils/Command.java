package com.kuklin.aiassistantcalendar.telegram.utils;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum Command {
    START("/start"),
    VOICE("voice"),
    TODAY("/today"),
    SET_CALENDARID("/set"),
    DELETE("/delete")
    ;

    private final String commandText;
}
