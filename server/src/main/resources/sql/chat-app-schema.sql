-- TABLES

CREATE TABLE users
(
    user_id            INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    phone_number       VARCHAR(15)  NOT NULL UNIQUE,
    user_name          VARCHAR(100) NOT NULL,
    password_hash      VARCHAR(255) NOT NULL,
    email              VARCHAR(255) UNIQUE NULL,
    gender             ENUM('MALE','FEMALE') NULL,
    country            VARCHAR(50) NULL,
    date_of_birth      DATE NULL,
    bio                TEXT,
    profile_picture    TEXT NULL,
    user_status        ENUM('OFFLINE','AVAILABLE','BUSY','AWAY')  NOT NULL DEFAULT 'AVAILABLE',
    is_appear_offline  BOOLEAN      NOT NULL DEFAULT FALSE, -- Real offline when statue = offline and appear_offline = false
    is_chatbot_enabled BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE contacts
(
    owner_id          INT UNSIGNED NOT NULL,
    contact_user_id   INT UNSIGNED NOT NULL,
    invitation_status ENUM('PENDING','ACCEPTED','REJECTED') NULL DEFAULT 'PENDING',
    category          VARCHAR(50) NULL,
    is_blocked        BOOLEAN NOT NULL DEFAULT FALSE,

    PRIMARY KEY (owner_id, contact_user_id),
    FOREIGN KEY (owner_id) REFERENCES users (user_id) ON DELETE CASCADE,
    FOREIGN KEY (contact_user_id) REFERENCES users (user_id) ON DELETE CASCADE,
    CHECK (owner_id <> contact_user_id) -- Prevents a user adding themselves as a contact
);

CREATE TABLE chat_rooms
(
    chat_id   INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    chat_type ENUM('DIRECT','GROUP') NOT NULL DEFAULT 'DIRECT'
);

CREATE TABLE chat_users
(
    chat_id INT UNSIGNED NOT NULL,
    user_id INT UNSIGNED NOT NULL,

    PRIMARY KEY (chat_id, user_id),
    FOREIGN KEY (chat_id) REFERENCES chat_rooms (chat_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);

CREATE TABLE group_chats
(
    group_id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    group_name        VARCHAR(100) NOT NULL,
    group_picture     TEXT NULL,
    group_description TEXT NULL,
    admin_id          INT UNSIGNED NOT NULL,
    chat_id           INT UNSIGNED NOT NULL UNIQUE,

    FOREIGN KEY (admin_id) REFERENCES users (user_id),
    FOREIGN KEY (chat_id) REFERENCES chat_rooms (chat_id) ON DELETE CASCADE
);

CREATE TABLE messages
(
    message_id      INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    chat_id         INT UNSIGNED NOT NULL,
    sender_id       INT UNSIGNED NOT NULL,
    message_type    ENUM('TEXT','FILE') NOT NULL DEFAULT 'TEXT',
    message_content TEXT      NOT NULL,
    file_path       VARCHAR(255),
    is_seen         BOOLEAN   NOT NULL DEFAULT FALSE,
    sent_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    message_format  TEXT               DEFAULT NULL, -- font, color, bold, italic, underline, emoji

    FOREIGN KEY (chat_id) REFERENCES chat_rooms (chat_id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users (user_id)
);

CREATE TABLE notifications
(
    notification_id   INT AUTO_INCREMENT PRIMARY KEY,
    receiver_id       INT UNSIGNED NOT NULL,
    sender_id         INT UNSIGNED NULL,
    notification_type ENUM('status','message','invitation') NOT NULL DEFAULT 'message',
    content           TEXT NOT NULL,
    message_id        INT UNSIGNED NULL,
    is_read           BOOLEAN   DEFAULT FALSE,
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (receiver_id) REFERENCES users (user_id),
    FOREIGN KEY (sender_id) REFERENCES users (user_id),
    FOREIGN KEY (message_id) REFERENCES messages (message_id)
);

CREATE TABLE user_sessions
(
    session_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT UNSIGNED NOT NULL,
    mac_address VARCHAR(45) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at  TIMESTAMP   NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (user_id),
    UNIQUE KEY uq_user_device (user_id, mac_address)
);

CREATE TABLE admins
(
    user_id       INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    phone_number  VARCHAR(15)  NOT NULL UNIQUE,
    user_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    email         VARCHAR(255) UNIQUE,
    first_time    BOOLEAN      NOT NULL DEFAULT TRUE
);

-- INDEXES

-- contacts
CREATE INDEX idx_contacts_contact_user
    ON contacts (contact_user_id);

-- notifications
CREATE INDEX idx_notifications_receiver
    ON notifications (receiver_id);

CREATE INDEX idx_notifications_sender
    ON notifications (sender_id);

-- messages
CREATE INDEX idx_messages_chat
    ON messages (chat_id);

CREATE INDEX idx_messages_chat_time
    ON messages (chat_id, sent_at);

-- notifications
CREATE INDEX idx_notifications_receiver
    ON notifications (receiver_id);

CREATE INDEX idx_notifications_sender
    ON notifications (sender_id);

-- chat_users
CREATE INDEX idx_chat_users_user
    ON chat_users (user_id);

-- user_sessions
CREATE INDEX idx_user_sessions_user
    ON user_sessions (user_id);