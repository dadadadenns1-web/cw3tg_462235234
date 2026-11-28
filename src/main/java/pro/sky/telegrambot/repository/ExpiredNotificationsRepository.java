package pro.sky.telegrambot.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pro.sky.telegrambot.model.ExpiredNotification;
import pro.sky.telegrambot.model.NotificationInterface;

import java.util.Collection;

@Repository
public interface ExpiredNotificationsRepository extends JpaRepository<ExpiredNotification, Long> {
    @Query("from ExpiredNotification where chatId = :chatId")
    Collection<NotificationInterface> getNotificationsByChatId(@Param("chatId") long chatId);

    @Transactional
    @Modifying
    @Query("delete from ExpiredNotification where chatId = :chatId")
    void removeExpiredNotificationsByChatId(@Param("chatId") long chatId);
}
