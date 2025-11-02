-- One admin user, named admin1 with passwor 4dm1n and authority admin
INSERT INTO authorities(id,authority) VALUES (1,'ADMIN');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (18, 1, 1, '2025-10-15', 'bausfabian@gmail.com', 'german','$2a$10$nMmTWAhPTqXqLDJTag3prumFrAJpsYtroxf0ojesFYq0k4PmcbWUS','admin1');

-- Ten player users, named player1 with passwor 0wn3r
INSERT INTO authorities(id,authority) VALUES (2,'PLAYER');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (18, 2, 4, '2025-10-15', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player1');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (19, 2, 5, '2025-10-16', 'bausfabian@gmail.com', 'briish','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','MFG6187');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (20, 2, 6, '2025-10-17', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','FJK5023');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 7, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','PYN2175');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 8, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player2');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 9, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player3');


INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (1,'Principiante','Si juegas 5 partidas',10.0,'https://cdn-icons-png.flaticon.com/512/5243/5243423.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (2,'Explorador','Si juegas 25 partidas',25.0,'https://cdn-icons-png.flaticon.com/512/603/603855.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,metric) VALUES (3,'Experto','Si ganas 20 partidas',20.0,'VICTORIES');


-- Updated match inserts with new fields: phase, round, start_player_index, current_perform_index
INSERT INTO match (creator_id, id, finish, start, name, password, phase, round, start_player_index, current_perform_index, placement_round) VALUES
(4, 4, '2025-10-15 12:00:00', '2025-10-15 10:00:00', 'JPA Finished Test Match', 'sus', 'FINISHED', 9, 0, 0, 0),
(4, 5, null, null, 'JPA Waiting Test Match', null, 'LOBBY', 0, 0, 0, 0),
(4, 6, null, '2025-10-15 12:00:00', 'JPA Playing Test Match', 'sus', 'PLAN', 1, 0, 0, 0),
(4, 7, '2025-10-15 12:00:00', '2025-10-15 10:00:00', 'JPA Finished Test Match wo player1', 'sus', 'FINISHED', 9, 0, 0, 0),
(4, 8, null, null, 'JPA Waiting Test Match wo player1', null, 'LOBBY', 0, 0, 0, 0),
(4, 9, null, '2025-10-15 12:00:00', 'JPA Playing Test Match wo player1', 'sus', 'PLAN', 1, 0, 0, 0),
(4, 3, null, null, 'JPA starting 3 players Test Match', 'sus', 'LOBBY', 0, 0, 0, 0),
(4, 10, null, null, 'JPA Waiting Test Match wo player1', 'sus', 'LOBBY', 0, 0, 0, 0);


INSERT INTO game_player (id, match_id, user_id, score) VALUES (1, 4, 4, 0 ); -- player1
INSERT INTO game_player (id, match_id, user_id, score) VALUES (2, 4, 8, 0 ); -- MFG6187
INSERT INTO game_player (id, match_id, user_id, score) VALUES (3, 4, 9, 0 ); -- FJK5023
INSERT INTO game_player (id, match_id, user_id, score) VALUES (4, 3, 4, 0 ); -- player1
INSERT INTO game_player (id, match_id, user_id, score) VALUES (5, 3, 8, 0 ); -- MFG6187
INSERT INTO game_player (id, match_id, user_id, score) VALUES (6, 3, 9, 0 ); -- FJK5023
INSERT INTO game_player (id, match_id, user_id, score) VALUES (7, 5, 4, 0 ); -- player1
INSERT INTO game_player (id, match_id, user_id, score) VALUES (8, 6, 4, 0 ); -- player1
