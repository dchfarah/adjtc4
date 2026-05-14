-- V1.0.1__insert_initial_data.sql

INSERT INTO feedbacks (id, description, rating, urgency, created_at)
VALUES (nextval('feedbacks_seq'), 'Great class! The cloud concepts were very clear.', 10, 'NORMAL', CURRENT_TIMESTAMP)
    ON CONFLICT DO NOTHING;

INSERT INTO feedbacks (id, description, rating, urgency, created_at)
VALUES (nextval('feedbacks_seq'), 'The serverless examples are not working in my region.', 2, 'CRITICAL', CURRENT_TIMESTAMP)
    ON CONFLICT DO NOTHING;

INSERT INTO feedbacks (id, description, rating, urgency, created_at)
VALUES (nextval('feedbacks_seq'), 'Good content, but the video quality could be better.', 6, 'NORMAL', CURRENT_TIMESTAMP)
    ON CONFLICT DO NOTHING;

INSERT INTO feedbacks (id, description, rating, urgency, created_at)
VALUES (nextval('feedbacks_seq'), 'I cannot access the Cloud SQL instance.', 1, 'CRITICAL', CURRENT_TIMESTAMP)
    ON CONFLICT DO NOTHING;

COMMIT;