truncate table users cascade;
insert into users
values (DEFAULT, 'email@example.com', 18, 'user1', 'ACTIVE', 0, 'ROLE_USER');
insert into users
values (DEFAULT, 'email1@example.com', 20, 'user2', 'ACTIVE', 0, 'ROLE_ADMIN');