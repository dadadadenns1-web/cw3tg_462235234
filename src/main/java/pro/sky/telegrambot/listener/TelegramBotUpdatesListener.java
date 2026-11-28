package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.service.NotificationTaskService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);
    static final Pattern patternNotificationTaskDeletion = Pattern.compile("^/deleteActive((?:\\s+\\d+)+)$");
    static final Pattern patternNotificationTaskCreation = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    @Autowired
    private TelegramBot telegramBot;
    @Autowired
    private NotificationTaskService notificationTaskService;

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            String text = update.message().text();
            long chatId = update.message().chat().id();

            // Process your updates here
            if (("/start").equals(text)) {
                SendMessage request = new SendMessage(chatId, "Бот работает");
                telegramBot.execute(request);
            } else if (("/allActive").equals(text)) {
                telegramBot.execute(new SendMessage(chatId, notificationTaskService.viewActive(chatId)));
            } else if (("/allExpired").equals(text)) {
                telegramBot.execute(new SendMessage(chatId, notificationTaskService.viewExpired(chatId)));
            } else if (("/clearAllExpired").equals(text)) {
                notificationTaskService.removeAllExpiredByChatId(chatId);
                telegramBot.execute(new SendMessage(chatId, "Все устаревшие уведомления удалены"));
            }

            Matcher matcherForNotificationTaskCreation = patternNotificationTaskCreation.matcher(text);
            if (matcherForNotificationTaskCreation.matches()) {
                String username = update.message().chat().username();

                String writtenTime = matcherForNotificationTaskCreation.group(1);
                LocalDateTime time = LocalDateTime.parse(writtenTime, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));//Учитывается что в сообщениях дается время по МСК UTC +3

                String writtenText = matcherForNotificationTaskCreation.group(3);

                NotificationTask notificationTask = new NotificationTask(chatId, username, writtenText, time);
                notificationTaskService.save(notificationTask);
            }

            Matcher matcherForNotificationTaskDeletion = patternNotificationTaskDeletion.matcher(text);
            if (matcherForNotificationTaskDeletion.matches()) {
                String writtenNumbers = matcherForNotificationTaskDeletion.group(1);
                List<Long> numbers = Arrays.stream(writtenNumbers.trim().split("\\s+")).map(Long::parseLong).toList();
                notificationTaskService.removeActiveByChatIdAndIdList(chatId, numbers);
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

}
