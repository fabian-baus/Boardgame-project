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


INSERT INTO achievement(id, name, description, threshold, badge_image, metric)
VALUES (1, 'Beginner', 'Play 10 matches', 10.0, 'https://cdn-icons-png.flaticon.com/512/5243/5243423.png', 'GAMES_PLAYED');

INSERT INTO achievement(id, name, description, threshold, badge_image, metric)
VALUES (2, 'Explorer', 'Play 25 matches', 25.0, 'https://cdn-icons-png.flaticon.com/512/603/603855.png', 'GAMES_PLAYED');

INSERT INTO achievement(id, name, description, threshold, badge_image, metric)
VALUES (3, 'Expert', 'Win 20 matches', 20.0, 'https://...png', 'VICTORIES');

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


-- ============================================================
-- FULL BOARD FOR MATCH 5 (Post Exterminate Test Match)
-- With ownership & ships for exploit/scoring tests
-- ============================================================

-- Board sectors (SECTOR0 - SECTOR8)
INSERT INTO board_sector (id, match_id, template_name, board_index, flippable) VALUES
                                                                                   (300, 5, 'SECTOR0', 0, true),
                                                                                   (301, 5, 'SECTOR1', 1, true),
                                                                                   (302, 5, 'SECTOR2', 2, true),
                                                                                   (303, 5, 'SECTOR3', 3, true),
                                                                                   (304, 5, 'SECTOR4', 4, true),
                                                                                   (305, 5, 'SECTOR5', 5, true),
                                                                                   (306, 5, 'SECTOR6', 6, true),
                                                                                   (307, 5, 'SECTOR7', 7, true),
                                                                                   (308, 5, 'SECTOR8', 8, true);

-- =========================
-- SECTOR0 (Mixed control)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3000, 300, 0, 0, 2, 3, 11, 0),
                          (3001, 300, 1, 0, 0, 0, NULL, 0),
                          (3002, 300, 0, 1, 1, 2, 12, 0),
                          (3003, 300, 1, 1, 0, 0, NULL, 0),
                          (3004, 300, 0, 2, 0, 0, NULL, 0),
                          (3005, 300, 1, 2, 1, 1, 11, 0);

-- =========================
-- SECTOR1 (Blue dominance)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3010, 301, 2, 0, 1, 1, 12, 0),
                          (3011, 301, 3, 0, 0, 0, NULL, 0),
                          (3012, 301, 2, 1, 1, 3, 12, 0),
                          (3013, 301, 2, 2, 2, 2, 12, 0),
                          (3014, 301, 3, 2, 0, 0, NULL, 0);

-- =========================
-- SECTOR2 (Purple foothold)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3020, 302, 4, 0, 1, 2, 13, 0),
                          (3021, 302, 5, 0, 1, 1, 13, 0),
                          (3022, 302, 3, 1, 0, 0, NULL, 0),
                          (3023, 302, 4, 1, 0, 0, NULL, 0),
                          (3024, 302, 4, 2, 0, 0, NULL, 0),
                          (3025, 302, 5, 2, 2, 1, 13, 0);

-- =========================
-- SECTOR3 (Contested)
-- =========================
INSERT INTO board_hex (id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships)VALUES
                          (3030, 303, 0, 3, 2, 1, 11, 0),
                          (3031, 303, 1, 3, 0, 0, NULL, 0),
                          (3032, 303, -1, 4, 1, 2, 12, 0),
                          (3033, 303, 0, 4, 0, 0, NULL, 0),
                          (3034, 303, 0, 5, 1, 1, 13, 0),
                          (3035, 303, 1, 5, 0, 0, NULL, 0);

-- =========================
-- SECTOR4 (TRI-PRIME – RED controls)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3040, 304, 2, 3, 3, 4, 11, 0),
                          (3041, 304, 1, 4, 3, 1, 11, 0),
                          (3042, 304, 2, 4, 3, 1, 11, 0),
                          (3043, 304, 2, 5, 3, 1, 11, 0);

-- =========================
-- SECTOR5 (Purple pressure)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3050, 305, 4, 3, 0, 0, NULL, 0),
                          (3051, 305, 5, 3, 0, 0, NULL, 0),
                          (3052, 305, 4, 4, 0, 0, NULL, 0),
                          (3053, 305, 5, 4, 2, 2, 13, 0),
                          (3054, 305, 4, 5, 1, 2, 13, 0),
                          (3055, 305, 5, 5, 1, 1, 13, 0);

-- =========================
-- SECTOR6 (Sparse)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3060, 306, 0, 6, 1, 1, 12, 0),
                          (3061, 306, 1, 6, 1, 2, 13, 0),
                          (3062, 306, 0, 7, 2, 0, NULL, 0),
                          (3063, 306, 1, 7, 0, 0, NULL, 0),
                          (3064, 306, 0, 8, 0, 0, NULL, 0),
                          (3065, 306, 1, 8, 0, 0, NULL, 0);

-- =========================
-- SECTOR7 (Neutral)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3070, 307, 2, 6, 0, 0, NULL, 0),
                          (3071, 307, 3, 6, 1, 0, NULL, 0),
                          (3072, 307, 2, 7, 2, 0, NULL, 0),
                          (3073, 307, 2, 8, 0, 0, NULL, 0),
                          (3074, 307, 3, 8, 1, 0, NULL, 0);

-- =========================
-- SECTOR8 (Light red presence)
-- =========================
INSERT INTO board_hex(id, sector_id, hex_defx, hex_defy, level, ships, owner_player_id, already_moved_ships) VALUES
                          (3080, 308, 4, 6, 0, 0, NULL, 0),
                          (3081, 308, 5, 6, 0, 0, NULL, 0),
                          (3082, 308, 3, 7, 0, 0, NULL, 0),
                          (3083, 308, 4, 7, 2, 1, 11, 0),
                          (3084, 308, 4, 8, 1, 1, 11, 0),
                          (3085, 308, 5, 8, 1, 0, NULL, 0);


-- =================================================================================
--  ADDITIONAL STATISTICS DATA (PERSONAL & GLOBAL)
-- =================================================================================

-- 1. NEMESIS CREATION: Matches where Player 1 (id=2) plays and LOSES to Player 2 (id=3)
-- Match 10: Player 2 dominates
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (10, 'Ranked Match #10', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-01 10:00:00', '2025-10-01 10:45:00', 0); -- 45 mins

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (901, 10, 2, 20, 'RED', 0, 0, false),   -- Player 1 Loses
                                                                                                             (902, 10, 3, 60, 'BLUE', 1, 0, true),    -- Player 2 Wins (Nemesis +1)
                                                                                                             (903, 10, 4, 15, 'PURPLE', 2, 0, false);

-- Match 11: Player 2 wins again
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (11, 'Ranked Match #11', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-02 14:00:00', '2025-10-02 14:50:00', 0); -- 50 mins

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (911, 11, 2, 35, 'RED', 0, 0, false),   -- Player 1 Loses
                                                                                                             (912, 11, 3, 55, 'BLUE', 1, 0, true),    -- Player 2 Wins (Nemesis +2)
                                                                                                             (913, 11, 5, 20, 'YELLOW', 2, 0, false);

-- Match 12: Player 2 wins yet again
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (12, 'Ranked Match #12', 3, NULL, 'FINISHED', 8, 0, 0, 0, '2025-10-05 18:00:00', '2025-10-05 18:40:00', 0); -- 40 mins

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (921, 12, 2, 10, 'RED', 0, 0, false),   -- Player 1 Loses
                                                                                                             (922, 12, 3, 45, 'BLUE', 1, 0, true),    -- Player 2 Wins (Nemesis +3)
                                                                                                             (923, 12, 6, 12, 'GREEN', 2, 0, false);


-- 2. GLORY MOMENTS: Matches where Player 1 (id=2) shines
-- Match 13: High Score & Fast Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (13, 'Speed Run Match', 2, NULL, 'FINISHED', 6, 0, 0, 0, '2025-10-08 09:00:00', '2025-10-08 09:20:00', 0); -- 20 mins (Fastest Win)

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (931, 13, 2, 95, 'RED', 0, 0, true),    -- Player 1 Wins BIG (95 pts)
                                                                                                             (932, 13, 4, 20, 'PURPLE', 1, 0, false),
                                                                                                             (933, 13, 5, 10, 'YELLOW', 2, 0, false);

-- Match 14: Standard Win for Activity Graph
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (14, 'Evening Casual', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-15 20:00:00', '2025-10-15 21:00:00', 0); -- 1 hour

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (941, 14, 2, 50, 'RED', 0, 0, true),    -- Player 1 Wins
                                                                                                             (942, 14, 3, 48, 'BLUE', 1, 0, false),
                                                                                                             (943, 14, 6, 30, 'GREEN', 2, 0, false);


-- 3. GLOBAL STATS FILLER: Matches without Player 1 to diversify global data
-- Match 15: Purple Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (15, 'Global Stats A', 5, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-16 12:00:00', '2025-10-16 13:15:00', 0);

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (951, 15, 5, 10, 'YELLOW', 0, 0, false),
                                                                                                             (952, 15, 4, 70, 'PURPLE', 1, 0, true),  -- Purple Win
                                                                                                             (953, 15, 6, 25, 'GREEN', 2, 0, false);

-- Match 16: Green Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (16, 'Global Stats B', 6, NULL, 'FINISHED', 9, 0, 0, 0, '2025-10-18 15:00:00', '2025-10-18 16:30:00', 0);

INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (961, 16, 6, 65, 'GREEN', 0, 0, true),   -- Green Win
                                                                                                             (962, 16, 3, 40, 'BLUE', 1, 0, false),
                                                                                                             (963, 16, 5, 30, 'YELLOW', 2, 0, false);

-- ... [Your existing data goes here] ...

-- =================================================================================
--  WEEKLY ACTIVITY DATA (User 2 - player1)
--  Target Date: 14.01.2026 | Looking back 7 Weeks
-- =================================================================================

-- WEEK 7: (Nov 20 - Nov 26, 2025) -> 3 Games Played, 1 Win
-- Match 17: Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (17, 'Week 7 Match A', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-11-22 10:00:00', '2025-11-22 11:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (200, 17, 2, 80, 'RED', 0, 0, true),
                                                                                                             (201, 17, 3, 40, 'BLUE', 1, 0, false);

-- Match 18: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (18, 'Week 7 Match B', 3, NULL, 'FINISHED', 9, 0, 0, 0, '2025-11-23 14:00:00', '2025-11-23 15:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (202, 18, 2, 30, 'RED', 0, 0, false),
                                                                                                             (203, 18, 3, 75, 'BLUE', 1, 0, true);

-- Match 19: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (19, 'Week 7 Match C', 4, NULL, 'FINISHED', 9, 0, 0, 0, '2025-11-24 18:00:00', '2025-11-24 19:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (204, 19, 2, 20, 'RED', 0, 0, false),
                                                                                                             (205, 19, 4, 60, 'PURPLE', 1, 0, true);


-- WEEK 6: (Nov 27 - Dec 3, 2025) -> 1 Game Played, 1 Win (100% Win Rate)
-- Match 20: Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (20, 'Week 6 Tactical Win', 2, NULL, 'FINISHED', 7, 0, 0, 0, '2025-11-30 09:00:00', '2025-11-30 09:45:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (206, 20, 2, 90, 'RED', 0, 0, true),
                                                                                                             (207, 20, 5, 10, 'YELLOW', 1, 0, false);


-- WEEK 5: (Dec 4 - Dec 10, 2025) -> 2 Games Played, 0 Wins (Bad week)
-- Match 21: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (21, 'Week 5 Struggle A', 6, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-05 20:00:00', '2025-12-05 21:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (208, 21, 2, 45, 'RED', 0, 0, false),
                                                                                                             (209, 21, 6, 50, 'GREEN', 1, 0, true);

-- Match 22: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (22, 'Week 5 Struggle B', 3, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-08 12:00:00', '2025-12-08 13:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (210, 22, 2, 20, 'RED', 0, 0, false),
                                                                                                             (211, 22, 3, 80, 'BLUE', 1, 0, true);


-- WEEK 4: (Dec 11 - Dec 17, 2025) -> 4 Games Played, 2 Wins (High Activity)
-- Match 23: Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (23, 'Week 4 Marathon A', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-12 10:00:00', '2025-12-12 11:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (212, 23, 2, 65, 'RED', 0, 0, true),
                                                                                                             (213, 23, 4, 60, 'PURPLE', 1, 0, false);

-- Match 24: Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (24, 'Week 4 Marathon B', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-13 15:00:00', '2025-12-13 16:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (214, 24, 2, 70, 'RED', 0, 0, true),
                                                                                                             (215, 24, 5, 20, 'YELLOW', 1, 0, false);

-- Match 25: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (25, 'Week 4 Marathon C', 4, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-14 18:00:00', '2025-12-14 19:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (216, 25, 2, 30, 'RED', 0, 0, false),
                                                                                                             (217, 25, 4, 55, 'PURPLE', 1, 0, true);

-- Match 26: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (26, 'Week 4 Marathon D', 3, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-15 21:00:00', '2025-12-15 22:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (218, 26, 2, 10, 'RED', 0, 0, false),
                                                                                                             (219, 26, 3, 90, 'BLUE', 1, 0, true);


-- WEEK 3: (Dec 18 - Dec 24, 2025) -> 0 Games Played
-- (Holiday break - this gap is important for testing the graph logic for empty weeks)


-- WEEK 2: (Dec 25 - Dec 31, 2025) -> 1 Game Played, 1 Win
-- Match 27: Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (27, 'New Years Eve Eve Match', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-30 14:00:00', '2025-12-30 15:30:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (220, 27, 2, 88, 'RED', 0, 0, true),
                                                                                                             (221, 27, 3, 40, 'BLUE', 1, 0, false),
                                                                                                             (222, 27, 4, 30, 'PURPLE', 2, 0, false);


-- WEEK 1: (Jan 1 - Jan 7, 2026) -> 3 Games Played, 0 Wins (Rough start to the year)
-- Match 28: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (28, 'Jan 2nd Match', 5, NULL, 'FINISHED', 9, 0, 0, 0, '2026-01-02 10:00:00', '2026-01-02 11:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (223, 28, 2, 20, 'RED', 0, 0, false),
                                                                                                             (224, 28, 5, 50, 'YELLOW', 1, 0, true);

-- Match 29: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (29, 'Jan 4th Match', 6, NULL, 'FINISHED', 9, 0, 0, 0, '2026-01-04 14:00:00', '2026-01-04 15:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (225, 29, 2, 35, 'RED', 0, 0, false),
                                                                                                             (226, 29, 6, 60, 'GREEN', 1, 0, true);

-- Match 30: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (30, 'Jan 6th Match', 3, NULL, 'FINISHED', 9, 0, 0, 0, '2026-01-06 20:00:00', '2026-01-06 21:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (227, 30, 2, 15, 'RED', 0, 0, false),
                                                                                                             (228, 30, 3, 95, 'BLUE', 1, 0, true);


-- WEEK 0: (Jan 8 - Jan 14, 2026) -> 2 Games Played, 1 Win (Current Week)
-- Match 31: Win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (31, 'Current Week Win', 2, NULL, 'FINISHED', 9, 0, 0, 0, '2026-01-10 18:00:00', '2026-01-10 19:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (229, 31, 2, 75, 'RED', 0, 0, true),
                                                                                                             (230, 31, 4, 40, 'PURPLE', 1, 0, false);

-- Match 32: Loss
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (32, 'Current Week Loss', 3, NULL, 'FINISHED', 9, 0, 0, 0, '2026-01-12 12:00:00', '2026-01-12 13:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (231, 32, 2, 55, 'RED', 0, 0, false),
                                                                                                             (232, 32, 3, 60, 'BLUE', 1, 0, true);

-- =================================================================================
--  PAGINATION TESTING DATA
--  Adding 6 new users and ensuring they all satisfy the leaderboard condition
--  (is_winner = true) so they populate multiple pages.
--  FIX: All matches now have 3 players.
-- =================================================================================

-- 1. Create New Users (Ids 10-15)
INSERT INTO appusers (age, authority, id, join_date, email_adress, nationality, password, username) VALUES
                                                                                                        (30, 2, 10, '2025-11-01', 'starlord@galaxy.com', 'terran', '$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e', 'StarLord'),
                                                                                                        (45, 2, 11, '2025-11-01', 'vader@empire.com', 'imperial', '$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e', 'DarthVader'),
                                                                                                        (28, 2, 12, '2025-11-02', 'ripley@nostromo.com', 'usa', '$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e', 'Ripley'),
                                                                                                        (120, 2, 13, '2025-11-03', 'spock@vulcan.com', 'vulcan', '$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e', 'Spock'),
                                                                                                        (35, 2, 14, '2025-11-03', 'kirk@enterprise.com', 'usa', '$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e', 'Kirk'),
                                                                                                        (60, 2, 15, '2025-11-04', 'picard@enterprise.com', 'france', '$2a$10$DaS6KIEfF5CRTFrxIoGc7emY3BpZZ0.fVjwA3NiJ.BjpGNmocaS3e', 'Picard');


-- 2. Create Matches to populate leaderboard (Ids 40-45)

-- Match 40: DarthVader dominates (High Score)
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (40, 'Death Star Test', 11, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-01 10:00:00', '2025-12-01 11:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (400, 40, 11, 120, 'RED', 0, 0, true),    -- Vader Wins
                                                                                                             (401, 40, 14, 20, 'BLUE', 1, 0, false),  -- Kirk Loses
                                                                                                             (4001, 40, 3, 10, 'GREEN', 2, 0, false); -- Filler (Player2) Loses

-- Match 41: StarLord gets a win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (41, 'Guardians Game', 10, NULL, 'FINISHED', 8, 0, 0, 0, '2025-12-02 12:00:00', '2025-12-02 12:45:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (402, 41, 10, 65, 'PURPLE', 0, 0, true), -- StarLord Wins
                                                                                                             (403, 41, 11, 50, 'RED', 1, 0, false),   -- Vader Loses
                                                                                                             (4002, 41, 3, 10, 'GREEN', 2, 0, false); -- Filler Loses

-- Match 42: Ripley survives and wins
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (42, 'Nostromo Escape', 12, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-03 14:00:00', '2025-12-03 15:30:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (404, 42, 12, 45, 'GREEN', 0, 0, true),   -- Ripley Wins
                                                                                                             (405, 42, 10, 40, 'PURPLE', 1, 0, false), -- StarLord Loses
                                                                                                             (4003, 42, 3, 5, 'RED', 2, 0, false);     -- Filler Loses

-- Match 43: Spock calculates victory
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (43, 'Logic Puzzle', 13, NULL, 'FINISHED', 7, 0, 0, 0, '2025-12-04 09:00:00', '2025-12-04 09:40:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (406, 43, 13, 70, 'BLUE', 0, 0, true),     -- Spock Wins
                                                                                                             (407, 43, 14, 60, 'YELLOW', 1, 0, false),  -- Kirk Loses
                                                                                                             (4004, 43, 3, 15, 'RED', 2, 0, false);     -- Filler Loses

-- Match 44: Kirk fights back
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (44, 'Kobayashi Maru', 14, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-05 16:00:00', '2025-12-05 17:15:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (408, 44, 14, 55, 'YELLOW', 0, 0, true),  -- Kirk Wins
                                                                                                             (409, 44, 15, 50, 'RED', 1, 0, false),    -- Picard Loses
                                                                                                             (4005, 44, 3, 10, 'BLUE', 2, 0, false);   -- Filler Loses

-- Match 45: Picard diplomacy win
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (45, 'Ten Forward', 15, NULL, 'FINISHED', 9, 0, 0, 0, '2025-12-06 18:00:00', '2025-12-06 19:00:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (410, 45, 15, 80, 'RED', 0, 0, true),     -- Picard Wins
                                                                                                             (411, 45, 12, 30, 'GREEN', 1, 0, false),  -- Ripley Loses
                                                                                                             (4006, 45, 3, 10, 'BLUE', 2, 0, false);   -- Filler Loses

-- Match 46: Vader wins again (To boost him to Page 1)
INSERT INTO match (id, name, creator_id, password, phase, round, start_player_index, current_perform_index, placement_round, start, finish, card_index) VALUES
    (46, 'Empire Strikes Back', 11, NULL, 'FINISHED', 5, 0, 0, 0, '2025-12-07 20:00:00', '2025-12-07 20:30:00', 0);
INSERT INTO game_player (id, match_id, user_id, score, colour, perform_index, moves_commited, is_winner) VALUES
                                                                                                             (412, 46, 11, 100, 'RED', 0, 0, true),    -- Vader Wins (2nd Win)
                                                                                                             (413, 46, 13, 20, 'BLUE', 1, 0, false),   -- Spock Loses
                                                                                                             (4007, 46, 3, 5, 'GREEN', 2, 0, false);   -- Filler Loses

