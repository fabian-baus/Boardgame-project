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
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
(1, 'Public Finished Match (3P)', 2, NULL, 'FINISHED', 5, 0, 0, 0, '2025-10-10 12:00:00', '2025-10-10 13:00:00',0),
(2, 'Public Ongoing Match (PLAN, 3P)', 2, NULL, 'PLAN', 1, 0, 0, 0, '2025-10-12 11:00:00', NULL,0),
(3, 'Public Ongoing Match (LOBBY, 3P)', 2, NULL, 'LOBBY', 0, 0, 0, 0, NULL, NULL,0),
(4, 'Private Lobby Match (1P)', 1, 'secret', 'LOBBY', 0, 0, 0, 0, NULL, NULL,0);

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

-- Game player 4 plans
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (4, 0, 'EXPLORE'),
                                                                       (4, 1, 'EXPAND'),
                                                                       (4, 2, 'EXTERMINATE');

-- Game player 5 plans
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (5, 0, 'EXPAND'),
                                                                       (5, 1, 'EXPLORE'),
                                                                       (5, 2, 'EXTERMINATE');


-- Create Examplary match Board for easier testing
INSERT INTO board_sector (id, match_id, template_name, board_index, flippable) VALUES
                                                                                   (10, 2, 'SECTOR0', 0, true),
                                                                                   (11, 2, 'SECTOR1', 1, true),
                                                                                   (12, 2, 'SECTOR2', 2, true),
                                                                                   (13, 2, 'SECTOR3', 3, true),
                                                                                   (14, 2, 'SECTOR4', 4, true),
                                                                                   (15, 2, 'SECTOR5', 5, true),
                                                                                   (16, 2, 'SECTOR6', 6, true),
                                                                                   (17, 2, 'SECTOR7', 7, true),
                                                                                   (18, 2, 'SECTOR8', 8, true);

-- SECTOR0
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (100, 10, 0, 0, 2, 0, NULL),
                                                                                              (101, 10, 1, 0, 0, 0, NULL),
                                                                                              (102, 10, 0, 1, 1, 2, 4),
                                                                                              (103, 10, 1, 1, 0, 0, NULL),
                                                                                              (104, 10, 0, 2, 0, 0, NULL),
                                                                                              (105, 10, 1, 2, 1, 0, NULL);

-- SECTOR1
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (110, 11, 2, 0, 1, 0, NULL),
                                                                                              (111, 11, 3, 0, 0, 0, NULL),
                                                                                              (112, 11, 2, 1, 1, 2, 4),
                                                                                              (113, 11, 2, 2, 2, 0, NULL),
                                                                                              (114, 11, 3, 2, 0, 0, NULL);

-- SECTOR2
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (120, 12, 4, 0, 1, 2, 5),
                                                                                              (121, 12, 5, 0, 1, 0, NULL),
                                                                                              (122, 12, 3, 1, 0, 0, NULL),
                                                                                              (123, 12, 4, 1, 0, 0, NULL),
                                                                                              (124, 12, 4, 2, 0, 0, NULL),
                                                                                              (125, 12, 5, 2, 2, 0, NULL);

-- SECTOR3
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (130, 13, 0, 3, 2, 0, NULL),
                                                                                              (131, 13, 1, 3, 0, 0, NULL),
                                                                                              (132, 13, -1, 4, 1, 2, 5),
                                                                                              (133, 13, 0, 4, 0, 0, NULL),
                                                                                              (134, 13, 0, 5, 1, 0, NULL),
                                                                                              (135, 13, 1, 5, 0, 0, NULL);

-- SECTOR4
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (140, 14, 2, 3, 3, 0, NULL),
                                                                                              (141, 14, 1, 4, 3, 0, NULL),
                                                                                              (142, 14, 2, 4, 3, 0, NULL),
                                                                                              (143, 14, 2, 5, 3, 0, NULL);

-- SECTOR5
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (150, 15, 4, 3, 0, 0, NULL),
                                                                                              (151, 15, 5, 3, 0, 0, NULL),
                                                                                              (152, 15, 4, 4, 0, 0, NULL),
                                                                                              (153, 15, 5, 4, 2, 0, NULL),
                                                                                              (154, 15, 4, 5, 1, 2, 6),
                                                                                              (155, 15, 5, 5, 1, 0, NULL);

-- SECTOR6
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (160, 16, 0, 6, 1, 0, NULL),
                                                                                              (161, 16, 1, 6, 1, 2, 6),
                                                                                              (162, 16, 0, 7, 2, 0, NULL),
                                                                                              (163, 16, 1, 7, 0, 0, NULL),
                                                                                              (164, 16, 0, 8, 0, 0, NULL),
                                                                                              (165, 16, 1, 8, 0, 0, NULL);

-- SECTOR7
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (170, 17, 2, 6, 0, 0, NULL),
                                                                                              (171, 17, 3, 6, 1, 0, NULL),
                                                                                              (172, 17, 2, 7, 2, 0, NULL),
                                                                                              (173, 17, 2, 8, 0, 0, NULL),
                                                                                              (174, 17, 3, 8, 1, 0, NULL);

-- SECTOR8
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id) VALUES
                                                                                              (180, 18, 4, 6, 0, 0, NULL),
                                                                                              (181, 18, 5, 6, 0, 0, NULL),
                                                                                              (182, 18, 3, 7, 0, 0, NULL),
                                                                                              (183, 18, 4, 7, 2, 0, NULL),
                                                                                              (184, 18, 4, 8, 1, 0, NULL),
                                                                                              (185, 18, 5, 8, 1, 0, NULL);
