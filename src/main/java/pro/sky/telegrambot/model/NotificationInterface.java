package pro.sky.telegrambot.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

public interface NotificationInterface {

    DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    long getId();
    LocalDateTime getSendTime();
    String getText();
    String getAuthorUsername();
    long getChatId();

    static String printNotificationList(Collection<NotificationInterface> notifications){
        if(notifications.isEmpty()){
            return "Список пуст";
        }
        StringBuilder stringBuilder = new StringBuilder();
        notifications.forEach(n -> stringBuilder
                    .append("id-")
                    .append(n.getId())
                    .append(" ")
                    .append(n.getSendTime().format(dateTimeFormatter))
                    .append(" ")
                    .append(n.getText())
                    .append("\n"));
        stringBuilder.deleteCharAt(stringBuilder.length() - 1);
        return stringBuilder.toString();
    }



}
