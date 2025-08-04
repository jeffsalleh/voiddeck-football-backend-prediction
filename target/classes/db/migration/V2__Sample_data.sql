-- Football Prediction Sample Data
-- Version 2.0.0 - Sample data for development and testing

-- Insert sample Singapore Premier League teams
INSERT INTO teams (name, league, country, external_id) VALUES
('Lion City Sailors FC', 'Singapore Premier League', 'Singapore', 'lion_city_sailors'),
('Albirex Niigata FC (S)', 'Singapore Premier League', 'Singapore', 'albirex_niigata'),
('Tampines Rovers FC', 'Singapore Premier League', 'Singapore', 'tampines_rovers'),
('Geylang International FC', 'Singapore Premier League', 'Singapore', 'geylang_international'),
('Hougang United FC', 'Singapore Premier League', 'Singapore', 'hougang_united'),
('Young Lions', 'Singapore Premier League', 'Singapore', 'young_lions'),
('Balestier Khalsa FC', 'Singapore Premier League', 'Singapore', 'balestier_khalsa'),
('Tanjong Pagar United FC', 'Singapore Premier League', 'Singapore', 'tanjong_pagar_united'),
('DPMM FC', 'Singapore Premier League', 'Singapore', 'dpmm_fc'),
('Brunei DPMM FC', 'Singapore Premier League', 'Singapore', 'brunei_dpmm');

-- Insert a sample season (2024-25 Singapore Premier League)
INSERT INTO seasons (name, start_date, end_date, is_active, league) 
VALUES ('Singapore Premier League 2024-25', '2024-03-01', '2024-10-31', true, 'Singapore Premier League');

-- Get the season ID for gameweeks
-- Insert sample gameweeks for the season (first 10 weeks)
INSERT INTO gameweeks (season_id, week_number, start_date, end_date, is_active) VALUES
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 1, '2024-03-01 00:00:00', '2024-03-07 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 2, '2024-03-08 00:00:00', '2024-03-14 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 3, '2024-03-15 00:00:00', '2024-03-21 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 4, '2024-03-22 00:00:00', '2024-03-28 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 5, '2024-03-29 00:00:00', '2024-04-04 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 6, '2024-04-05 00:00:00', '2024-04-11 23:59:59', true),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 7, '2024-04-12 00:00:00', '2024-04-18 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 8, '2024-04-19 00:00:00', '2024-04-25 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 9, '2024-04-26 00:00:00', '2024-05-02 23:59:59', false),
((SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 10, '2024-05-03 00:00:00', '2024-05-09 23:59:59', false);

-- Insert sample games for Gameweek 1
INSERT INTO games (home_team_id, away_team_id, gameweek_id, kickoff_time, status, home_score, away_score, is_result_verified, is_points_calculated) VALUES
-- Gameweek 1 (Finished games with results)
((SELECT id FROM teams WHERE name = 'Lion City Sailors FC'), (SELECT id FROM teams WHERE name = 'Albirex Niigata FC (S)'), 
 (SELECT id FROM gameweeks WHERE week_number = 1 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-03-01 19:30:00', 'FINISHED', 2, 1, true, true),

((SELECT id FROM teams WHERE name = 'Tampines Rovers FC'), (SELECT id FROM teams WHERE name = 'Geylang International FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 1 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-03-02 19:30:00', 'FINISHED', 1, 3, true, true),

((SELECT id FROM teams WHERE name = 'Hougang United FC'), (SELECT id FROM teams WHERE name = 'Young Lions'), 
 (SELECT id FROM gameweeks WHERE week_number = 1 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-03-03 19:30:00', 'FINISHED', 0, 2, true, true),

((SELECT id FROM teams WHERE name = 'Balestier Khalsa FC'), (SELECT id FROM teams WHERE name = 'Tanjong Pagar United FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 1 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-03-03 16:30:00', 'FINISHED', 1, 1, true, true),

((SELECT id FROM teams WHERE name = 'DPMM FC'), (SELECT id FROM teams WHERE name = 'Brunei DPMM FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 1 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-03-03 14:00:00', 'FINISHED', 3, 0, true, true);

-- Insert sample games for Gameweek 6 (Current active gameweek)
INSERT INTO games (home_team_id, away_team_id, gameweek_id, kickoff_time, status) VALUES
-- Gameweek 6 (Upcoming games)
((SELECT id FROM teams WHERE name = 'Lion City Sailors FC'), (SELECT id FROM teams WHERE name = 'Tampines Rovers FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 6 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-04-05 19:30:00', 'SCHEDULED'),

((SELECT id FROM teams WHERE name = 'Albirex Niigata FC (S)'), (SELECT id FROM teams WHERE name = 'Geylang International FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 6 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-04-06 19:30:00', 'SCHEDULED'),

((SELECT id FROM teams WHERE name = 'Hougang United FC'), (SELECT id FROM teams WHERE name = 'Balestier Khalsa FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 6 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-04-07 19:30:00', 'SCHEDULED'),

((SELECT id FROM teams WHERE name = 'Young Lions'), (SELECT id FROM teams WHERE name = 'Tanjong Pagar United FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 6 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-04-07 16:30:00', 'SCHEDULED'),

((SELECT id FROM teams WHERE name = 'DPMM FC'), (SELECT id FROM teams WHERE name = 'Brunei DPMM FC'), 
 (SELECT id FROM gameweeks WHERE week_number = 6 AND season_id = (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25')), 
 '2024-04-07 14:00:00', 'SCHEDULED');

-- Insert sample test users
INSERT INTO players (username, email, first_name, last_name, role) VALUES
('john_doe', 'john.doe@example.com', 'John', 'Doe', 'USER'),
('jane_smith', 'jane.smith@example.com', 'Jane', 'Smith', 'USER'),
('mike_wilson', 'mike.wilson@example.com', 'Mike', 'Wilson', 'USER'),
('sarah_jones', 'sarah.jones@example.com', 'Sarah', 'Jones', 'USER'),
('tom_brown', 'tom.brown@example.com', 'Tom', 'Brown', 'USER'),
('lisa_davis', 'lisa.davis@example.com', 'Lisa', 'Davis', 'USER'),
('alex_taylor', 'alex.taylor@example.com', 'Alex', 'Taylor', 'USER'),
('emma_white', 'emma.white@example.com', 'Emma', 'White', 'USER'),
('chris_martin', 'chris.martin@example.com', 'Chris', 'Martin', 'USER'),
('anna_garcia', 'anna.garcia@example.com', 'Anna', 'Garcia', 'USER');

-- Insert sample predictions for Gameweek 1 (already finished)
INSERT INTO predictions (player_id, game_id, predicted_home_score, predicted_away_score, points_awarded, is_processed) VALUES
-- John Doe's predictions
((SELECT id FROM players WHERE username = 'john_doe'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Lion City Sailors FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Albirex Niigata FC (S)')), 
 2, 1, 5, true), -- Exact score: 5 points

((SELECT id FROM players WHERE username = 'john_doe'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Tampines Rovers FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Geylang International FC')), 
 1, 2, 3, true), -- Correct result: 3 points

-- Jane Smith's predictions  
((SELECT id FROM players WHERE username = 'jane_smith'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Lion City Sailors FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Albirex Niigata FC (S)')), 
 1, 0, 3, true), -- Correct result: 3 points

((SELECT id FROM players WHERE username = 'jane_smith'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Tampines Rovers FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Geylang International FC')), 
 2, 2, 0, true), -- Wrong result: 0 points

-- Mike Wilson's predictions
((SELECT id FROM players WHERE username = 'mike_wilson'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Hougang United FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Young Lions')), 
 0, 2, 5, true), -- Exact score: 5 points

((SELECT id FROM players WHERE username = 'mike_wilson'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Balestier Khalsa FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Tanjong Pagar United FC')), 
 1, 1, 5, true); -- Exact score: 5 points

-- Insert sample predictions for Gameweek 6 (current active)
INSERT INTO predictions (player_id, game_id, predicted_home_score, predicted_away_score) VALUES
-- Current gameweek predictions (not yet processed)
((SELECT id FROM players WHERE username = 'john_doe'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Lion City Sailors FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Tampines Rovers FC')), 
 2, 1),

((SELECT id FROM players WHERE username = 'jane_smith'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Lion City Sailors FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Tampines Rovers FC')), 
 1, 2),

((SELECT id FROM players WHERE username = 'mike_wilson'), 
 (SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Albirex Niigata FC (S)') AND away_team_id = (SELECT id FROM teams WHERE name = 'Geylang International FC')), 
 3, 1);

-- Insert sample player gameweek stats for Gameweek 1
INSERT INTO player_gameweek_stats (player_id, gameweek_id, points, correct_results, exact_scores, predictions_made, weekly_rank) VALUES
((SELECT id FROM players WHERE username = 'john_doe'), 
 (SELECT id FROM gameweeks WHERE week_number = 1), 8, 1, 1, 2, 1),

((SELECT id FROM players WHERE username = 'jane_smith'), 
 (SELECT id FROM gameweeks WHERE week_number = 1), 3, 1, 0, 2, 3),

((SELECT id FROM players WHERE username = 'mike_wilson'), 
 (SELECT id FROM gameweeks WHERE week_number = 1), 10, 0, 2, 2, 1);

-- Insert sample player season stats
INSERT INTO player_season_stats (player_id, season_id, total_points, average_points, best_week_points, best_week_number, current_rank, games_predicted, correct_results_total, exact_scores_total) VALUES
((SELECT id FROM players WHERE username = 'john_doe'), 
 (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 8, 4.00, 8, 1, 2, 2, 1, 1),

((SELECT id FROM players WHERE username = 'jane_smith'), 
 (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 3, 1.50, 3, 1, 3, 2, 1, 0),

((SELECT id FROM players WHERE username = 'mike_wilson'), 
 (SELECT id FROM seasons WHERE name = 'Singapore Premier League 2024-25'), 10, 5.00, 10, 1, 1, 2, 0, 2);

-- Insert sample audit records
INSERT INTO game_result_audit (game_id, updated_by_player_id, action_type, new_home_score, new_away_score, new_status, reason, is_points_recalculated) VALUES
((SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Lion City Sailors FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Albirex Niigata FC (S)')), 
 (SELECT id FROM players WHERE username = 'admin'), 'RESULT_FINALIZED', 2, 1, 'FINISHED', 'Match result verified from official source', true),

((SELECT id FROM games WHERE home_team_id = (SELECT id FROM teams WHERE name = 'Tampines Rovers FC') AND away_team_id = (SELECT id FROM teams WHERE name = 'Geylang International FC')), 
 (SELECT id FROM players WHERE username = 'admin'), 'RESULT_FINALIZED', 1, 3, 'FINISHED', 'Match result verified from official source', true);