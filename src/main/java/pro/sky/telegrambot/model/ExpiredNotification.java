package pro.sky.telegrambot.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "expired_notifications")
public class ExpiredNotification implements NotificationInterface {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    @Column(name = "notification_author_username")
    private String authorUsername;
    @Column(name = "notification_text")
    private String text;
    @Column(name = "send_time")
    private LocalDateTime sendTime;
    @Column(name = "chat_id")
    private long chatId;

    public ExpiredNotification(NotificationInterface notificationTask) {
        this.authorUsername = notificationTask.getAuthorUsername();
        this.text = notificationTask.getText();
        this.sendTime = notificationTask.getSendTime();
        this.chatId = notificationTask.getChatId();
    }

    ExpiredNotification() {
    }

    public long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public long getChatId() {
        return chatId;
    }
}
