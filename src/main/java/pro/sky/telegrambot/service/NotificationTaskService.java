package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.ExpiredNotification;
import pro.sky.telegrambot.model.NotificationInterface;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.ExpiredNotificationsRepository;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;


@Service
public class NotificationTaskService {


    private final NotificationTaskRepository notificationTaskRepository;
    private final ExpiredNotificationsRepository expiredNotificationsRepository;
    private final TelegramBot telegramBot;

    public NotificationTaskService(NotificationTaskRepository notificationTaskRepository, ExpiredNotificationsRepository expiredNotificationsRepository, TelegramBot telegramBot) {
        this.notificationTaskRepository = notificationTaskRepository;
        this.expiredNotificationsRepository = expiredNotificationsRepository;
        this.telegramBot = telegramBot;
    }

    public NotificationTask save(NotificationTask notificationTask){
        return notificationTaskRepository.save(notificationTask);
    }

    @Scheduled(cron = "0 * * * * *") //Каждая минута в 00 секунд
    public void waitForNotifications(){
        LocalDateTime currentTime = LocalDateTime.now();
        Collection<NotificationInterface> currentNotifications = notificationTaskRepository.getNotificationTasksMinutePrecision(currentTime);
        if(currentNotifications.isEmpty()){
            return;
        }else {
            for(NotificationInterface currentNotification: currentNotifications){
                SendMessage request = new SendMessage(currentNotification.getChatId(), "УВЕДОМЛЕНИЕ: "+currentNotification.getText());
                telegramBot.execute(request);

                notificationTaskRepository.deleteById(currentNotification.getId());
                ExpiredNotification expiredNotification = new ExpiredNotification(currentNotification);
                expiredNotificationsRepository.save(expiredNotification);
            }
        }
    }


    public String viewActive (long chatId){
        Collection<NotificationInterface> notifications = notificationTaskRepository.getNotificationsByChatId(chatId);
        return NotificationInterface.printNotificationList(notifications);
    }

    public String viewExpired (long chatId){
        Collection<NotificationInterface> notifications = expiredNotificationsRepository.getNotificationsByChatId(chatId);
        return NotificationInterface.printNotificationList(notifications);
    }

    public void removeAllExpiredByChatId(long chatId) {
        expiredNotificationsRepository.removeExpiredNotificationsByChatId(chatId);
    }

    public void removeActiveByChatIdAndIdList(long chatId, List<Long> idList){
            notificationTaskRepository.deleteByIdListAndChatId(chatId, idList);
    }
}
