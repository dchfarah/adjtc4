-- V1.0.0__initial_schema.sql

CREATE SEQUENCE IF NOT EXISTS feedbacks_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS feedbacks (
    id BIGSERIAL PRIMARY KEY,
    description TEXT NOT NULL,
    rating INTEGER NOT NULL,
    urgency VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_feedbacks_created_at ON feedbacks(created_at);
CREATE INDEX IF NOT EXISTS idx_feedbacks_urgency ON feedbacks(urgency);
CREATE INDEX IF NOT EXISTS idx_feedbacks_rating ON feedbacks(rating);