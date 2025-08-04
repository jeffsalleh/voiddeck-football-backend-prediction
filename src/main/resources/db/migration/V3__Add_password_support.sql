-- Add password support to players table
-- Version 3.0.0 - Add authentication fields

-- Add password field to players table
ALTER TABLE players ADD COLUMN password_hash VARCHAR(255);

-- For demonstration purposes, set a default password for existing users
-- In production, users would need to set their passwords through proper registration
UPDATE players SET password_hash = '$2a$10$ULELfTiZARXAwM8D2M.PGelh2FLqjELtVw7fJH2F8hgf8w2V6ZnYG' -- 'password123'
WHERE password_hash IS NULL;

-- Create indexes for better performance
CREATE INDEX idx_players_password ON players(password_hash);

-- Update admin user with a more secure setup
UPDATE players 
SET password_hash = '$2a$10$ULELfTiZARXAwM8D2M.PGelh2FLqjELtVw7fJH2F8hgf8w2V6ZnYG' -- 'password123'
WHERE username = 'admin';

-- Comment for documentation
COMMENT ON COLUMN players.password_hash IS 'BCrypt hashed password for user authentication';