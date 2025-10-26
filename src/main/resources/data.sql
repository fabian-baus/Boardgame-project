-- One admin user, named admin1 with passwor 4dm1n and authority admin
INSERT INTO authorities(id,authority) VALUES (1,'ADMIN');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (18, 1, 1, '2025-10-15', 'bausfabian@gmail.com', 'german','$2a$10$nMmTWAhPTqXqLDJTag3prumFrAJpsYtroxf0ojesFYq0k4PmcbWUS','admin1');

-- Ten player users, named player1 with passwor 0wn3r
INSERT INTO authorities(id,authority) VALUES (2,'PLAYER');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (18, 2, 4, '2025-10-15', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','player1');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (19, 2, 5, '2025-10-16', 'bausfabian@gmail.com', 'briish','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','MFG6187');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (20, 2, 6, '2025-10-17', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','FJK5023');
INSERT INTO appusers(age, authority, id, join_date, email_adress, nationality, password, username) VALUES (21, 2, 7, '2025-10-18', 'bausfabian@gmail.com', 'german','$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e','PYN2175');


INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (1,'Principiante','Si juegas 5 partidas',10.0,'https://cdn-icons-png.flaticon.com/512/5243/5243423.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,badge_image,metric) VALUES (2,'Explorador','Si juegas 25 partidas',25.0,'https://cdn-icons-png.flaticon.com/512/603/603855.png','GAMES_PLAYED');
INSERT INTO achievement(id,name,description,threshold,metric) VALUES (3,'Experto','Si ganas 20 partidas',20.0,'VICTORIES');


INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,4,'2025-10-15 12:00:00','2025-10-15 10:00:00','JPA Finished Test Match', 'sus');
INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,5,null,null,'JPA Waiting Test Match', null);
INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,6,null,'2025-10-15 12:00:00','JPA Playing Test Match', 'sus');
INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,7,'2025-10-15 12:00:00','2025-10-15 10:00:00','JPA Finished Test Match wo player1', 'sus');
INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,8,null,null,'JPA Waiting Test Match wo player1', null);
INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,9,null,'2025-10-15 12:00:00','JPA Playing Test Match wo player1', 'sus');

INSERT INTO match (creator_id,id,finish, start,name, password)VALUES (4,10,null,null,'JPA Waiting Test Match wo player1', 'sus');

-- Linking the Match (ID 4) to its players using the join table
INSERT INTO match_players (match_id, player_id) VALUES (4, 4); -- player1
INSERT INTO match_players (match_id, player_id) VALUES (4, 5); -- player2
INSERT INTO match_players (match_id, player_id) VALUES (4, 6); -- player3

INSERT INTO match_players (match_id, player_id) VALUES (5, 4);
INSERT INTO match_players (match_id, player_id) VALUES (6, 4);
