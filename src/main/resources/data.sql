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

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
(1, 1, 2, 50, 'RED', 0,0, true),
(2, 1, 3, 30, 'BLUE', 1,0, false),
(3, 1, 4, 10, 'PURPLE', 2,0, false),
(4, 2, 2, 0, 'RED', 0,0, false),
(5, 2, 3, 0, 'BLUE', 1,0, false),
(6, 2, 4, 0, 'PURPLE', 2,0, false),
(7, 3, 2, 0, 'RED', 0,0, false),
(8, 3, 3, 0, 'BLUE', 1,0, false),
(9, 3, 4, 0, 'PURPLE', 2,0, false),
(10, 4, 2, 0, 'RED', 0,0, false);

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


-- -- Create Examplary match Board for easier testing
-- INSERT INTO board_sector (id, match_id, template_name, board_index, flippable) VALUES
--                                                                                    (20, 2, 'SECTOR0', 0, true),
--                                                                                    (21, 2, 'SECTOR1', 1, true),
--                                                                                    (22, 2, 'SECTOR2', 2, true),
--                                                                                    (23, 2, 'SECTOR3', 3, true),
--                                                                                    (24, 2, 'SECTOR4', 4, true),
--                                                                                    (25, 2, 'SECTOR5', 5, true),
--                                                                                    (26, 2, 'SECTOR6', 6, true),
--                                                                                    (27, 2, 'SECTOR7', 7, true),
--                                                                                    (28, 2, 'SECTOR8', 8, true);

-- -- SECTOR0
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (200, 20, 0, 0, 2, 0, NULL, 0),
--                                                                                                                  (201, 20, 1, 0, 0, 0, NULL, 0),
--                                                                                                                  (202, 20, 0, 1, 1, 2, 4, 0),
--                                                                                                                  (203, 20, 1, 1, 0, 0, NULL, 0),
--                                                                                                                  (204, 20, 0, 2, 0, 0, NULL, 0),
--                                                                                                                  (205, 20, 1, 2, 1, 0, NULL, 0);

-- -- SECTOR1
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (210, 21, 2, 0, 1, 0, NULL, 0),
--                                                                                                                  (211, 21, 3, 0, 0, 0, NULL, 0),
--                                                                                                                  (212, 21, 2, 1, 1, 2, 4, 0),
--                                                                                                                  (213, 21, 2, 2, 2, 0, NULL, 0),
--                                                                                                                  (214, 21, 3, 2, 0, 0, NULL, 0);

-- -- SECTOR2
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (220, 22, 4, 0, 1, 2, 5, 0),
--                                                                                                                  (221, 22, 5, 0, 1, 0, NULL, 0),
--                                                                                                                  (222, 22, 3, 1, 0, 0, NULL, 0),
--                                                                                                                  (223, 22, 4, 1, 0, 0, NULL, 0),
--                                                                                                                  (224, 22, 4, 2, 0, 0, NULL, 0),
--                                                                                                                  (225, 22, 5, 2, 2, 0, NULL, 0);

-- -- SECTOR3
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (230, 23, 0, 3, 2, 0, NULL, 0),
--                                                                                                                  (231, 23, 1, 3, 0, 0, NULL, 0),
--                                                                                                                  (232, 23, -1, 4, 1, 2, 5, 0),
--                                                                                                                  (233, 23, 0, 4, 0, 0, NULL, 0),
--                                                                                                                  (234, 23, 0, 5, 1, 0, NULL, 0),
--                                                                                                                  (235, 23, 1, 5, 0, 0, NULL, 0);

-- -- SECTOR4
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (240, 24, 2, 3, 3, 0, NULL, 0),
--                                                                                                                  (241, 24, 1, 4, 3, 0, NULL, 0),
--                                                                                                                  (242, 24, 2, 4, 3, 0, NULL, 0),
--                                                                                                                  (243, 24, 2, 5, 3, 0, NULL, 0);

-- -- SECTOR5
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (250, 25, 4, 3, 0, 0, NULL, 0),
--                                                                                                                  (251, 25, 5, 3, 0, 0, NULL, 0),
--                                                                                                                  (252, 25, 4, 4, 0, 0, NULL, 0),
--                                                                                                                  (253, 25, 5, 4, 2, 0, NULL, 0),
--                                                                                                                  (254, 25, 4, 5, 1, 2, 6, 0),
--                                                                                                                  (255, 25, 5, 5, 1, 0, NULL, 0);

-- -- SECTOR6
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (260, 26, 0, 6, 1, 0, NULL, 0),
--                                                                                                                  (261, 26, 1, 6, 1, 2, 6, 0),
--                                                                                                                  (262, 26, 0, 7, 2, 0, NULL, 0),
--                                                                                                                  (263, 26, 1, 7, 0, 0, NULL, 0),
--                                                                                                                  (264, 26, 0, 8, 0, 0, NULL, 0),
--                                                                                                                  (265, 26, 1, 8, 0, 0, NULL, 0);

-- -- SECTOR7
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (270, 27, 2, 6, 0, 0, NULL, 0),
--                                                                                                                  (271, 27, 3, 6, 1, 0, NULL, 0),
--                                                                                                                  (272, 27, 2, 7, 2, 0, NULL, 0),
--                                                                                                                  (273, 27, 2, 8, 0, 0, NULL, 0),
--                                                                                                                  (274, 27, 3, 8, 1, 0, NULL, 0);

-- -- SECTOR8
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                                                                                                                  (280, 28, 4, 6, 0, 0, NULL, 0),
--                                                                                                                  (281, 28, 5, 6, 0, 0, NULL, 0),
--                                                                                                                  (282, 28, 3, 7, 0, 0, NULL, 0),
--                                                                                                                  (283, 28, 4, 7, 2, 0, NULL, 0),
--                                                                                                                  (284, 28, 4, 8, 1, 0, NULL, 0),
--                                                                                                                  (285, 28, 5, 8, 1, 0, NULL, 0);



-- Match 5: Ready to transition AFTER PERFORM_EXTERMINATE
INSERT INTO match (
    id, name, creator_id, password,
    phase, round, start_player_index,
    current_perform_index, placement_round,
    start, finish, card_index
) VALUES (
             5,
             'Test Match – Post Exterminate (All Expand)',
             2,
             NULL,
             'PERFORM_EXPAND',
             3,
             0,
             2,
             0,
             '2025-10-20 10:00:00',
             NULL,
             2
         );

-- Game players
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                  (11, 5, 2, 0, 'RED',    0, 1, false),
                                                                                                  (12, 5, 3, 0, 'BLUE',   1, 1, false),
                                                                                                  (13, 5, 4, 0, 'PURPLE', 2, 1, false);

-- All plans committed: EXPAND, EXPAND, EXPAND
INSERT INTO game_player_plans (game_player_id, plan_order, command) VALUES
                                                                        (11, 0, 'EXPAND'),
                                                                        (11, 1, 'EXPAND'),
                                                                        (11, 2, 'EXPAND'),

                                                                        (12, 0, 'EXPAND'),
                                                                        (12, 1, 'EXPAND'),
                                                                        (12, 2, 'EXPAND'),

                                                                        (13, 0, 'EXPAND'),
                                                                        (13, 1, 'EXPAND'),
                                                                        (13, 2, 'EXPAND');


-- -- ============================================================
-- -- FULL BOARD FOR MATCH 5 (Post Exterminate Test Match)
-- -- With ownership & ships for exploit/scoring tests
-- -- ============================================================

-- -- Board sectors (SECTOR0 - SECTOR8)
-- INSERT INTO board_sector (id, match_id, template_name, board_index, flippable) VALUES
--                                                                                    (300, 5, 'SECTOR0', 0, true),
--                                                                                    (301, 5, 'SECTOR1', 1, true),
--                                                                                    (302, 5, 'SECTOR2', 2, true),
--                                                                                    (303, 5, 'SECTOR3', 3, true),
--                                                                                    (304, 5, 'SECTOR4', 4, true),
--                                                                                    (305, 5, 'SECTOR5', 5, true),
--                                                                                    (306, 5, 'SECTOR6', 6, true),
--                                                                                    (307, 5, 'SECTOR7', 7, true),
--                                                                                    (308, 5, 'SECTOR8', 8, true);

-- -- =========================
-- -- SECTOR0 (Mixed control)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3000, 300, 0, 0, 2, 3, 11, 0),
--                           (3001, 300, 1, 0, 0, 0, NULL, 0),
--                           (3002, 300, 0, 1, 1, 2, 12, 0),
--                           (3003, 300, 1, 1, 0, 0, NULL, 0),
--                           (3004, 300, 0, 2, 0, 0, NULL, 0),
--                           (3005, 300, 1, 2, 1, 1, 11, 0);

-- -- =========================
-- -- SECTOR1 (Blue dominance)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3010, 301, 2, 0, 1, 1, 12, 0),
--                           (3011, 301, 3, 0, 0, 0, NULL, 0),
--                           (3012, 301, 2, 1, 1, 3, 12, 0),
--                           (3013, 301, 2, 2, 2, 2, 12, 0),
--                           (3014, 301, 3, 2, 0, 0, NULL, 0);

-- -- =========================
-- -- SECTOR2 (Purple foothold)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3020, 302, 4, 0, 1, 2, 13, 0),
--                           (3021, 302, 5, 0, 1, 1, 13, 0),
--                           (3022, 302, 3, 1, 0, 0, NULL, 0),
--                           (3023, 302, 4, 1, 0, 0, NULL, 0),
--                           (3024, 302, 4, 2, 0, 0, NULL, 0),
--                           (3025, 302, 5, 2, 2, 1, 13, 0);

-- -- =========================
-- -- SECTOR3 (Contested)
-- -- =========================
-- INSERT INTO board_hex (id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships)VALUES
--                           (3030, 303, 0, 3, 2, 1, 11, 0),
--                           (3031, 303, 1, 3, 0, 0, NULL, 0),
--                           (3032, 303, -1, 4, 1, 2, 12, 0),
--                           (3033, 303, 0, 4, 0, 0, NULL, 0),
--                           (3034, 303, 0, 5, 1, 1, 13, 0),
--                           (3035, 303, 1, 5, 0, 0, NULL, 0);

-- -- =========================
-- -- SECTOR4 (TRI-PRIME – RED controls)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3040, 304, 2, 3, 3, 4, 11, 0),
--                           (3041, 304, 1, 4, 3, 1, 11, 0),
--                           (3042, 304, 2, 4, 3, 1, 11, 0),
--                           (3043, 304, 2, 5, 3, 1, 11, 0);

-- -- =========================
-- -- SECTOR5 (Purple pressure)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3050, 305, 4, 3, 0, 0, NULL, 0),
--                           (3051, 305, 5, 3, 0, 0, NULL, 0),
--                           (3052, 305, 4, 4, 0, 0, NULL, 0),
--                           (3053, 305, 5, 4, 2, 2, 13, 0),
--                           (3054, 305, 4, 5, 1, 2, 13, 0),
--                           (3055, 305, 5, 5, 1, 1, 13, 0);

-- -- =========================
-- -- SECTOR6 (Sparse)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3060, 306, 0, 6, 1, 1, 12, 0),
--                           (3061, 306, 1, 6, 1, 2, 13, 0),
--                           (3062, 306, 0, 7, 2, 0, NULL, 0),
--                           (3063, 306, 1, 7, 0, 0, NULL, 0),
--                           (3064, 306, 0, 8, 0, 0, NULL, 0),
--                           (3065, 306, 1, 8, 0, 0, NULL, 0);

-- -- =========================
-- -- SECTOR7 (Neutral)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3070, 307, 2, 6, 0, 0, NULL, 0),
--                           (3071, 307, 3, 6, 1, 0, NULL, 0),
--                           (3072, 307, 2, 7, 2, 0, NULL, 0),
--                           (3073, 307, 2, 8, 0, 0, NULL, 0),
--                           (3074, 307, 3, 8, 1, 0, NULL, 0);

-- -- =========================
-- -- SECTOR8 (Light red presence)
-- -- =========================
-- INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
--                           (3080, 308, 4, 6, 0, 0, NULL, 0),
--                           (3081, 308, 5, 6, 0, 0, NULL, 0),
--                           (3082, 308, 3, 7, 0, 0, NULL, 0),
--                           (3083, 308, 4, 7, 2, 1, 11, 0),
--                           (3084, 308, 4, 8, 1, 1, 11, 0),
--                           (3085, 308, 5, 8, 1, 0, NULL, 0);


-- =================================================================================
--  ADDITIONAL STATISTICS DATA (PERSONAL & GLOBAL)
-- =================================================================================

-- 1. NEMESIS CREATION: Matches where Player 1 (id=2) plays and LOSES to Player 2 (id=3)
-- Match 10: Player 2 dominates
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (10, 'Ranked Match #10', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-01 10:00:00', '2025-10-01 10:45:00', 0); -- 45 mins

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (101, 10, 2, 20, 'RED', 0, 0, false),   -- Player 1 Loses
                                                                                                             (102, 10, 3, 60, 'BLUE', 1, 0, true),    -- Player 2 Wins (Nemesis +1)
                                                                                                             (103, 10, 4, 15, 'PURPLE', 2, 0, false);

-- Match 11: Player 2 wins again
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (11, 'Ranked Match #11', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-02 14:00:00', '2025-10-02 14:50:00', 0); -- 50 mins

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (111, 11, 2, 35, 'RED', 0, 0, false),   -- Player 1 Loses
                                                                                                             (112, 11, 3, 55, 'BLUE', 1, 0, true),    -- Player 2 Wins (Nemesis +2)
                                                                                                             (113, 11, 5, 20, 'YELLOW', 2, 0, false);

-- Match 12: Player 2 wins yet again
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (12, 'Ranked Match #12', 3, NULL, 'FINISHED', 8, 0, 0, 0, '2025-10-05 18:00:00', '2025-10-05 18:40:00', 0); -- 40 mins

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (121, 12, 2, 10, 'RED', 0, 0, false),   -- Player 1 Loses
                                                                                                             (122, 12, 3, 45, 'BLUE', 1, 0, true),    -- Player 2 Wins (Nemesis +3)
                                                                                                             (123, 12, 6, 12, 'GREEN', 2, 0, false);


-- 2. GLORY MOMENTS: Matches where Player 1 (id=2) shines
-- Match 13: High Score & Fast Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (13, 'Speed Run Match', 2, NULL, 'FINISHED', 6, 0, 0, 0, '2025-10-08 09:00:00', '2025-10-08 09:20:00', 0); -- 20 mins (Fastest Win)

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (131, 13, 2, 95, 'RED', 0, 0, true),    -- Player 1 Wins BIG (95 pts)
                                                                                                             (132, 13, 4, 20, 'PURPLE', 1, 0, false),
                                                                                                             (133, 13, 5, 10, 'YELLOW', 2, 0, false);

-- Match 14: Standard Win for Activity Graph
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (14, 'Evening Casual', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-15 20:00:00', '2025-10-15 21:00:00', 0); -- 1 hour

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (141, 14, 2, 50, 'RED', 0, 0, true),    -- Player 1 Wins
                                                                                                             (142, 14, 3, 48, 'BLUE', 1, 0, false),
                                                                                                             (143, 14, 6, 30, 'GREEN', 2, 0, false);


-- 3. GLOBAL STATS FILLER: Matches without Player 1 to diversify global data
-- Match 15: Purple Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (15, 'Global Stats A', 5, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-16 12:00:00', '2025-10-16 13:15:00', 0);

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (151, 15, 5, 10, 'YELLOW', 0, 0, false),
                                                                                                             (152, 15, 4, 70, 'PURPLE', 1, 0, true),  -- Purple Win
                                                                                                             (153, 15, 6, 25, 'GREEN', 2, 0, false);

-- Match 16: Green Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (16, 'Global Stats B', 6, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-18 15:00:00', '2025-10-18 16:30:00', 0);

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (161, 16, 6, 65, 'GREEN', 0, 0, true),   -- Green Win
                                                                                                             (162, 16, 3, 40, 'BLUE', 1, 0, false),
                                                                                                             (163, 16, 5, 30, 'YELLOW', 2, 0, false);


-- 4. PLANS (To populate "Most Played Card")
-- We insert some dummy history plans for these finished games
-- Heavily favoring 'EXPAND' and 'EXTERMINATE'

-- Plans for Match 10
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (101, 0, 'EXPAND'), (101, 1, 'EXPLORE'), (101, 2, 'EXTERMINATE'),
                                                                       (102, 0, 'EXPAND'), (102, 1, 'EXPAND'), (102, 2, 'EXTERMINATE'), -- Winner used double Expand
                                                                       (103, 0, 'EXPLORE'), (103, 1, 'EXPLORE'), (103, 2, 'EXPAND');

-- Plans for Match 13 (High Score P1)
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (131, 0, 'EXTERMINATE'), (131, 1, 'EXTERMINATE'), (131, 2, 'EXPAND'), -- Aggressive P1
                                                                       (132, 0, 'EXPLORE'), (132, 1, 'EXPAND'), (132, 2, 'EXPLORE'),
                                                                       (133, 0, 'EXPAND'), (133, 1, 'EXPAND'), (133, 2, 'EXPLORE');

-- Plans for Match 15
INSERT INTO game_player_plans(game_player_id, plan_order, command) VALUES
                                                                       (152, 0, 'EXPAND'), (152, 1, 'EXPAND'), (152, 2, 'EXPAND'); -- Purple Expand Strategy

