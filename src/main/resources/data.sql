-- One admin user, named admin1 with passwor 4dm1n and authority admin
INSERT INTO authorities(id,authority) VALUES (1,'ADMIN');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (18, 1, 1, '2025-10-15', 'bausfabian@gmail.com', 'german','$2a$10$nMmTWAhPTqXqLDJTag3prumFrAJpsYtroxf0ojesFYq0k4PmcbWUS','admin1');

-- Ten player users, named player1 with passwor 0wn3r
INSERT INTO authorities(id,authority) VALUES (2,'PLAYER');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (18, 2, 2, '2025-10-15', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player1');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (19, 2, 5, '2025-10-16', 'bausfabian@gmail.com', 'briish','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','MFG6187');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (20, 2, 6, '2025-10-17', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','FJK5023');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 7, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','PYN2175');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 3, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player2');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 4, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player3');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 8, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player4');


INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (1,'Principiante','Si juegas 5 partidas',10.0,'https://cdn-icons-png.flaticon.com/512/5243/5243423.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (2,'Explorador','Si juegas 25 partidas',25.0,'https://cdn-icons-png.flaticon.com/512/603/603855.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,metric) VALUES (3,'Experto','Si ganas 20 partidas',20.0,'VICTORIES');


-- Updated match inserts with new fields: phase, round, start_player_index, current_perform_index
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish) VALUES
(1, 'Public Finished Match (3P)', 2, NULL, 'FINISHED', 5, 0, 0, 0, '2025-10-10 12:00:00', '2025-10-10 13:00:00'),
(2, 'Public Ongoing Match (PLAN, 3P)', 2, NULL, 'PLAN', 2, 0, 0, 0, '2025-10-12 11:00:00', NULL),
(3, 'Public Ongoing Match (LOBBY, 3P)', 2, NULL, 'LOBBY', 0, 0, 0, 0, NULL, NULL),
(4, 'Private Lobby Match (1P)', 1, 'secret', 'LOBBY', 0, 0, 0, 0, NULL, NULL);

INSERT INTO game_player (id, match_id, user_id, score, colour) VALUES
(1, 1, 2, 50, 'RED'),
(2, 1, 3, 30, 'YELLOW'),
(3, 1, 4, 10, 'PURPLE'),
(4, 2, 2, 0, 'RED'),
(5, 2, 3, 0, 'YELLOW'),
(6, 2, 4, 0, 'PURPLE'),
(7, 3, 2, 0, 'RED'),
(8, 3, 3, 0, 'YELLOW'),
(9, 3, 4, 0, 'PURPLE'),
(10, 4, 2, 0, 'RED');
