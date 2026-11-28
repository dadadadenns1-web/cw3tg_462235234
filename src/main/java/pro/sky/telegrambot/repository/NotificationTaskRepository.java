package pro.sky.telegrambot.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.model.NotificationInterface;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {

    @Query("from NotificationTask where (date_trunc('minute', sendTime)) <= (date_trunc('minute',cast(:targetTime as LocalDateTime)))")
    Collection<NotificationInterface> getNotificationTasksMinutePrecision(@Param("targetTime") LocalDateTime targetTime);

    @Query("from NotificationTask where chatId = :chatId order by sendTime")
    Collection<NotificationInterface> getNotificationsByChatId(@Param("chatId") long chatId);

    @Modifying
    @Transactional
    @Query("delete from NotificationTask where id in :idList and chatId = :chatId")
    void deleteByIdListAndChatId(@Param("chatId") long chatId, @Param("idList") List<Long> idList);
}
