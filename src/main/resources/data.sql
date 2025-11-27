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
(2, 'Public Ongoing Match (PLAN, 3P)', 2, NULL, 'PERFORM_EXPAND', 1, 0, 0, 0, '2025-10-12 11:00:00', NULL,0),
(3, 'Public Ongoing Match (LOBBY, 3P)', 2, NULL, 'LOBBY', 0, 0, 0, 0, NULL, NULL,0),
(4, 'Private Lobby Match (1P)', 1, 'secret', 'LOBBY', 0, 0, 0, 0, NULL, NULL,0);

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, explore_moves_commited) VALUES
(1, 1, 2, 50, 'RED', 0,0),
(2, 1, 3, 30, 'YELLOW', 1,0),
(3, 1, 4, 10, 'PURPLE', 2,0),
(4, 2, 2, 0, 'RED', 0,0),
(5, 2, 3, 0, 'YELLOW', 1,0),
(6, 2, 4, 0, 'PURPLE', 2,0),
(7, 3, 2, 0, 'RED', 0,0),
(8, 3, 3, 0, 'YELLOW', 1,0),
(9, 3, 4, 0, 'PURPLE', 2,0),
(10, 4, 2, 0, 'RED', 0,0);

-- Game player 4 plans
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (4, 0, 'EXPAND'),
                                                                       (4, 1, 'EXPAND'),
                                                                       (4, 2, 'EXTERMINATE');

INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (5, 0, 'EXPLORE'),
                                                                       (5, 1, 'EXPAND'),
                                                                       (5, 2, 'EXTERMINATE');

-- Game player 5 plans
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (6, 0, 'EXTERMINATE'),
                                                                       (6, 1, 'EXPAND'),
                                                                       (6, 2, 'EXPLORE');


-- Create Examplary match Board for easier testing
INSERT INTO board_sector (id, match_id, template_name, board_index, flippable) VALUES
                                                                                   (20, 2, 'SECTOR0', 0, true),
                                                                                   (21, 2, 'SECTOR1', 1, true),
                                                                                   (22, 2, 'SECTOR2', 2, true),
                                                                                   (23, 2, 'SECTOR3', 3, true),
                                                                                   (24, 2, 'SECTOR4', 4, true),
                                                                                   (25, 2, 'SECTOR5', 5, true),
                                                                                   (26, 2, 'SECTOR6', 6, true),
                                                                                   (27, 2, 'SECTOR7', 7, true),
                                                                                   (28, 2, 'SECTOR8', 8, true);

-- SECTOR0
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (200, 20, 0, 0, 2, 0, NULL, 0),
                                                                                                                 (201, 20, 1, 0, 0, 0, NULL, 0),
                                                                                                                 (202, 20, 0, 1, 1, 2, 4, 0),
                                                                                                                 (203, 20, 1, 1, 0, 0, NULL, 0),
                                                                                                                 (204, 20, 0, 2, 0, 0, NULL, 0),
                                                                                                                 (205, 20, 1, 2, 1, 0, NULL, 0);

-- SECTOR1
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (210, 21, 2, 0, 1, 0, NULL, 0),
                                                                                                                 (211, 21, 3, 0, 0, 0, NULL, 0),
                                                                                                                 (212, 21, 2, 1, 1, 2, 4, 0),
                                                                                                                 (213, 21, 2, 2, 2, 0, NULL, 0),
                                                                                                                 (214, 21, 3, 2, 0, 0, NULL, 0);

-- SECTOR2
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (220, 22, 4, 0, 1, 2, 5, 0),
                                                                                                                 (221, 22, 5, 0, 1, 0, NULL, 0),
                                                                                                                 (222, 22, 3, 1, 0, 0, NULL, 0),
                                                                                                                 (223, 22, 4, 1, 0, 0, NULL, 0),
                                                                                                                 (224, 22, 4, 2, 0, 0, NULL, 0),
                                                                                                                 (225, 22, 5, 2, 2, 0, NULL, 0);

-- SECTOR3
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (230, 23, 0, 3, 2, 0, NULL, 0),
                                                                                                                 (231, 23, 1, 3, 0, 0, NULL, 0),
                                                                                                                 (232, 23, -1, 4, 1, 2, 5, 0),
                                                                                                                 (233, 23, 0, 4, 0, 0, NULL, 0),
                                                                                                                 (234, 23, 0, 5, 1, 0, NULL, 0),
                                                                                                                 (235, 23, 1, 5, 0, 0, NULL, 0);

-- SECTOR4
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (240, 24, 2, 3, 3, 0, NULL, 0),
                                                                                                                 (241, 24, 1, 4, 3, 0, NULL, 0),
                                                                                                                 (242, 24, 2, 4, 3, 0, NULL, 0),
                                                                                                                 (243, 24, 2, 5, 3, 0, NULL, 0);

-- SECTOR5
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (250, 25, 4, 3, 0, 0, NULL, 0),
                                                                                                                 (251, 25, 5, 3, 0, 0, NULL, 0),
                                                                                                                 (252, 25, 4, 4, 0, 0, NULL, 0),
                                                                                                                 (253, 25, 5, 4, 2, 0, NULL, 0),
                                                                                                                 (254, 25, 4, 5, 1, 2, 6, 0),
                                                                                                                 (255, 25, 5, 5, 1, 0, NULL, 0);

-- SECTOR6
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (260, 26, 0, 6, 1, 0, NULL, 0),
                                                                                                                 (261, 26, 1, 6, 1, 2, 6, 0),
                                                                                                                 (262, 26, 0, 7, 2, 0, NULL, 0),
                                                                                                                 (263, 26, 1, 7, 0, 0, NULL, 0),
                                                                                                                 (264, 26, 0, 8, 0, 0, NULL, 0),
                                                                                                                 (265, 26, 1, 8, 0, 0, NULL, 0);

-- SECTOR7
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (270, 27, 2, 6, 0, 0, NULL, 0),
                                                                                                                 (271, 27, 3, 6, 1, 0, NULL, 0),
                                                                                                                 (272, 27, 2, 7, 2, 0, NULL, 0),
                                                                                                                 (273, 27, 2, 8, 0, 0, NULL, 0),
                                                                                                                 (274, 27, 3, 8, 1, 0, NULL, 0);

-- SECTOR8
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                                                                                                                 (280, 28, 4, 6, 0, 0, NULL, 0),
                                                                                                                 (281, 28, 5, 6, 0, 0, NULL, 0),
                                                                                                                 (282, 28, 3, 7, 0, 0, NULL, 0),
                                                                                                                 (283, 28, 4, 7, 2, 0, NULL, 0),
                                                                                                                 (284, 28, 4, 8, 1, 0, NULL, 0),
                                                                                                                 (285, 28, 5, 8, 1, 0, NULL, 0);

INSERT INTO friend_requests (id, sender_id, receiver_id, status) VALUES (1, 5, 4, 'PENDING'); -- MFG6187 -> player1
INSERT INTO friend_requests (id, sender_id, receiver_id, status) VALUES (2, 6, 4, 'PENDING'); -- FJK5023 -> player1

INSERT INTO friendships (user_id, friend_id) VALUES (4,5); -- player1 & MFG6187 are friends
INSERT INTO friendships (user_id, friend_id) VALUES (5,4); -- MFG6187 & player1 are friends
INSERT INTO friendships (user_id, friend_id) VALUES (4,6); -- player1 & FJK5023 are friends
INSERT INTO friendships (user_id, friend_id) VALUES (6,4); -- FJK5023 & player1 are friends
INSERT INTO friendships (user_id, friend_id) VALUES (5,6); -- MFG6187 & FJK5023 are friends
INSERT INTO friendships (user_id, friend_id) VALUES (6,5); -- FJK5023 & MFG6187 are friends
