package pro.sky.telegrambot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class NotificationTask implements NotificationInterface {
    @Id
    @GeneratedValue
    @Column(nullable = false)
    private Long id;

    @Column(name = "chat_id")
    private long chatId;
    @Column(name = "notification_author_username")
    private String authorUsername;
    @Column(name = "notification_text")
    private String text;
    @Column(name = "send_time")
    private LocalDateTime sendTime;

    public NotificationTask(long chatId, String authorUsername, String text, LocalDateTime sendTime){
        this.chatId = chatId;
        this.authorUsername = authorUsername;
        this.text = text;
        this.sendTime = sendTime;
    }

    public NotificationTask(){

    }; //Требования для @Entity


    public long getChatId() {
        return chatId;
    }

    public String getText() {
        return text;
    }

    public long getId() {
        return id;
    }

    public String getAuthorUsername(){
        return authorUsername;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }


}
