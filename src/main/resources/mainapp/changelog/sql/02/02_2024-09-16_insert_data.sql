insert into users(id, username, password)
values (1, 'dbuser@mail.ru', '$2y$10$Ce4L3LI78U0x9Qvr9VUUn.tN0U3OQOQAXUwt83nuzTmqKlGsfqLEe'),
       (2, 'premium@mail.ru', '$2y$10$Ce4L3LI78U0x9Qvr9VUUn.tN0U3OQOQAXUwt83nuzTmqKlGsfqLEe'),
       (3, 'admin@mail.ru', '$2y$10$Ce4L3LI78U0x9Qvr9VUUn.tN0U3OQOQAXUwt83nuzTmqKlGsfqLEe'),
       (4, 'moderator@mail.ru', '$2y$10$Ce4L3LI78U0x9Qvr9VUUn.tN0U3OQOQAXUwt83nuzTmqKlGsfqLEe'),
       (5,'test-user@user.ru','$2a$12$cSq/rI3EUIJrc1tIjvXYQOzPATDGjSk4KrRRGlm9YRUWpQbLyKa36'),
       (6,'test-admin@admin.ru', '$2a$12$cSq/rI3EUIJrc1tIjvXYQOzPATDGjSk4KrRRGlm9YRUWpQbLyKa36');
--from test-user and test-admin password: 100
insert into roles(id, name)
values (1, 'ROLE_USER'),
       (2, 'ROLE_PREMIUM_USER'),
       (3, 'ROLE_MODERATOR'),
       (4, 'ROLE_ADMIN');

insert into user_roles(user_id, role_id)
values (1, 1),
       (2, 2),
       (3, 1),
       (3, 4),
       (4, 1),
       (4, 3),
       (5,1),
       (6,4);