-- Football Prediction Database Schema
-- Version 1.0.0 - Initial schema creation

-- Create players table
CREATE TABLE players (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    is_active BOOLEAN DEFAULT true NOT NULL,
    role VARCHAR(20) DEFAULT 'USER' NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create index on username and email for faster lookups
CREATE INDEX idx_players_username ON players(username);
CREATE INDEX idx_players_email ON players(email);
CREATE INDEX idx_players_active ON players(is_active);

-- Create seasons table
CREATE TABLE seasons (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN DEFAULT false NOT NULL,
    league VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create index on season dates and active status
CREATE INDEX idx_seasons_dates ON seasons(start_date, end_date);
CREATE INDEX idx_seasons_active ON seasons(is_active);

-- Create gameweeks table
CREATE TABLE gameweeks (
    id BIGSERIAL PRIMARY KEY,
    season_id BIGINT NOT NULL REFERENCES seasons(id) ON DELETE CASCADE,
    week_number INTEGER NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT false NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    UNIQUE(season_id, week_number)
);

-- Create indexes on gameweeks
CREATE INDEX idx_gameweeks_season ON gameweeks(season_id);
CREATE INDEX idx_gameweeks_dates ON gameweeks(start_date, end_date);
CREATE INDEX idx_gameweeks_active ON gameweeks(is_active);

-- Create teams table
CREATE TABLE teams (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    league VARCHAR(50),
    country VARCHAR(50),
    logo_url VARCHAR(255),
    external_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create indexes on teams
CREATE INDEX idx_teams_name ON teams(name);
CREATE INDEX idx_teams_league ON teams(league);
CREATE INDEX idx_teams_external_id ON teams(external_id);

-- Create games table
CREATE TABLE games (
    id BIGSERIAL PRIMARY KEY,
    home_team_id BIGINT NOT NULL REFERENCES teams(id),
    away_team_id BIGINT NOT NULL REFERENCES teams(id),
    gameweek_id BIGINT NOT NULL REFERENCES gameweeks(id),
    kickoff_time TIMESTAMP NOT NULL,
    status VARCHAR(20) DEFAULT 'SCHEDULED' NOT NULL,
    home_score INTEGER CHECK (home_score >= 0),
    away_score INTEGER CHECK (away_score >= 0),
    external_id VARCHAR(100),
    is_result_verified BOOLEAN DEFAULT false NOT NULL,
    verified_by_player_id BIGINT REFERENCES players(id),
    verified_at TIMESTAMP,
    admin_notes TEXT,
    is_points_calculated BOOLEAN DEFAULT false NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create indexes on games
CREATE INDEX idx_games_gameweek ON games(gameweek_id);
CREATE INDEX idx_games_home_team ON games(home_team_id);
CREATE INDEX idx_games_away_team ON games(away_team_id);
CREATE INDEX idx_games_kickoff ON games(kickoff_time);
CREATE INDEX idx_games_status ON games(status);
CREATE INDEX idx_games_verification ON games(is_result_verified);
CREATE INDEX idx_games_calculation ON games(is_points_calculated);

-- Create predictions table
CREATE TABLE predictions (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    predicted_home_score INTEGER NOT NULL CHECK (predicted_home_score >= 0),
    predicted_away_score INTEGER NOT NULL CHECK (predicted_away_score >= 0),
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    points_awarded INTEGER,
    is_processed BOOLEAN DEFAULT false NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    UNIQUE(player_id, game_id)
);

-- Create indexes on predictions
CREATE INDEX idx_predictions_player ON predictions(player_id);
CREATE INDEX idx_predictions_game ON predictions(game_id);
CREATE INDEX idx_predictions_submitted ON predictions(submitted_at);
CREATE INDEX idx_predictions_processed ON predictions(is_processed);

-- Create player_gameweek_stats table
CREATE TABLE player_gameweek_stats (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    gameweek_id BIGINT NOT NULL REFERENCES gameweeks(id) ON DELETE CASCADE,
    points INTEGER DEFAULT 0 NOT NULL CHECK (points >= 0),
    correct_results INTEGER DEFAULT 0 NOT NULL CHECK (correct_results >= 0),
    exact_scores INTEGER DEFAULT 0 NOT NULL CHECK (exact_scores >= 0),
    predictions_made INTEGER DEFAULT 0 NOT NULL CHECK (predictions_made >= 0),
    weekly_rank INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    UNIQUE(player_id, gameweek_id)
);

-- Create indexes on player_gameweek_stats
CREATE INDEX idx_player_gameweek_stats_player ON player_gameweek_stats(player_id);
CREATE INDEX idx_player_gameweek_stats_gameweek ON player_gameweek_stats(gameweek_id);
CREATE INDEX idx_player_gameweek_stats_points ON player_gameweek_stats(points DESC);
CREATE INDEX idx_player_gameweek_stats_rank ON player_gameweek_stats(weekly_rank);

-- Create player_season_stats table
CREATE TABLE player_season_stats (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    season_id BIGINT NOT NULL REFERENCES seasons(id) ON DELETE CASCADE,
    total_points INTEGER DEFAULT 0 NOT NULL CHECK (total_points >= 0),
    average_points DECIMAL(5,2) DEFAULT 0 NOT NULL CHECK (average_points >= 0),
    best_week_points INTEGER DEFAULT 0 CHECK (best_week_points >= 0),
    best_week_number INTEGER,
    current_rank INTEGER,
    games_predicted INTEGER DEFAULT 0 NOT NULL CHECK (games_predicted >= 0),
    correct_results_total INTEGER DEFAULT 0 NOT NULL CHECK (correct_results_total >= 0),
    exact_scores_total INTEGER DEFAULT 0 NOT NULL CHECK (exact_scores_total >= 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    UNIQUE(player_id, season_id)
);

-- Create indexes on player_season_stats
CREATE INDEX idx_player_season_stats_player ON player_season_stats(player_id);
CREATE INDEX idx_player_season_stats_season ON player_season_stats(season_id);
CREATE INDEX idx_player_season_stats_points ON player_season_stats(total_points DESC);
CREATE INDEX idx_player_season_stats_rank ON player_season_stats(current_rank);

-- Create game_result_audit table
CREATE TABLE game_result_audit (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    updated_by_player_id BIGINT NOT NULL REFERENCES players(id),
    action_type VARCHAR(30) NOT NULL,
    previous_home_score INTEGER,
    previous_away_score INTEGER,
    previous_status VARCHAR(20),
    new_home_score INTEGER,
    new_away_score INTEGER,
    new_status VARCHAR(20),
    reason VARCHAR(500),
    is_points_recalculated BOOLEAN DEFAULT false NOT NULL,
    action_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Create indexes on game_result_audit
CREATE INDEX idx_game_result_audit_game ON game_result_audit(game_id);
CREATE INDEX idx_game_result_audit_admin ON game_result_audit(updated_by_player_id);
CREATE INDEX idx_game_result_audit_timestamp ON game_result_audit(action_timestamp);
CREATE INDEX idx_game_result_audit_type ON game_result_audit(action_type);

-- Insert default admin user
INSERT INTO players (username, email, first_name, last_name, role) 
VALUES ('admin', 'admin@voiddeckfootball.com', 'System', 'Administrator', 'ADMIN');

-- Create comments for documentation
COMMENT ON TABLE players IS 'Registered users who can make predictions';
COMMENT ON TABLE seasons IS 'Football seasons (e.g., Premier League 2024-25)';
COMMENT ON TABLE gameweeks IS 'Weekly periods within a season';
COMMENT ON TABLE teams IS 'Football teams participating in predictions';
COMMENT ON TABLE games IS 'Individual football matches';
COMMENT ON TABLE predictions IS 'User predictions for game outcomes';
COMMENT ON TABLE player_gameweek_stats IS 'Weekly performance statistics for players';
COMMENT ON TABLE player_season_stats IS 'Season-long performance statistics for players';
COMMENT ON TABLE game_result_audit IS 'Audit trail for all game result changes';

-- Create a view for active season games
CREATE VIEW active_season_games AS
SELECT g.*, 
       ht.name as home_team_name, 
       at.name as away_team_name,
       gw.week_number,
       s.name as season_name
FROM games g
JOIN teams ht ON g.home_team_id = ht.id
JOIN teams at ON g.away_team_id = at.id
JOIN gameweeks gw ON g.gameweek_id = gw.id
JOIN seasons s ON gw.season_id = s.id
WHERE s.is_active = true;

-- Create a view for current leaderboard
CREATE VIEW current_season_leaderboard AS
SELECT pss.*, p.username, p.first_name, p.last_name, s.name as season_name
FROM player_season_stats pss
JOIN players p ON pss.player_id = p.id
JOIN seasons s ON pss.season_id = s.id
WHERE s.is_active = true AND p.is_active = true
ORDER BY pss.total_points DESC, pss.average_points DESC;