select date_trunc('minute', send_time) from notification_task

delete from NotificationTask where id in