--liquibase formatted sql

--changeset adenis:1
create table notification_task (
id bigint primary key,
chat_id bigint,
notification_author_username varchar(50),
notification_text text,
send_time timestamptz
);

--changeset adenis:2
create sequence notification_task_seq start with 1 increment by 10;

--changeset adenis:3
alter sequence notification_task_seq increment by 50;

--changeset adenis:4
create table expired_notifications as select id, notification_author_username, notification_text, send_time from notification_task;
truncate table expired_notifications;

--changeset adenis:5
create sequence expired_notifications_seq start with 1 increment by 50;

--changeset adenis:6
alter table expired_notifications add column chat_id bigint;

--changeset adenis:7
ALTER TABLE expired_notifications DROP COLUMN chat_id;

--changeset adenis:8
alter table expired_notifications add column chat_id bigint;

--changeset adenis:9
alter table notification_task alter column send_time type timestamp using send_time at time zone 'UTC';

