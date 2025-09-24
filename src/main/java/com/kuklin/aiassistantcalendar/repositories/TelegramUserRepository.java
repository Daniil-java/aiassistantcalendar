package com.kuklin.aiassistantcalendar.repositories;

import com.kuklin.aiassistantcalendar.entities.TelegramUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TelegramUserRepository extends JpaRepository<TelegramUser, Long> {
}
