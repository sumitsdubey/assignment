INSERT INTO users (id, name, email, phone, device_token) VALUES
(1, 'Alice Smith', 'alice@example.com', '1234567890', 'device-token-1'),
(2, 'Bob Johnson', 'bob@example.com', '0987654321', 'device-token-2'),
(3, 'Charlie Brown', 'charlie@example.com', '5555555555', 'device-token-3');

INSERT INTO user_preferences (user_id, email_enabled, sms_enabled, push_enabled, in_app_enabled) VALUES
(1, true, true, true, true),
(2, true, false, true, false),
(3, false, false, false, false);
