--liquibase formatted sql

--changeset program:001-create-table-users
--comment: Создание таблицы users
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    surname VARCHAR(30) NOT NULL,
    birth_date DATE NOT NULL,
    email VARCHAR(50) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

--rollback DROP TABLE IF EXISTS users;

--changeset program:002-create-table-payment-cards
--comment: Создание таблицы payment_cards и добавление внешнего ключа
CREATE TABLE IF NOT EXISTS payment_cards (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    number VARCHAR(16) NOT NULL UNIQUE,
    holder VARCHAR(60) NOT NULL,
    expiration_date DATE NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE
);

--rollback DROP TABLE IF EXISTS payment_cards;


--changeset program:003-create-index-on-payment-cards-user-id
--comment: Создание индекса на колонку user_id для ускорения поиска карт по пользователю
CREATE INDEX IF NOT EXISTS idx_payment_cards_user_id ON payment_cards(user_id);

--rollback DROP INDEX IF EXISTS idx_payment_cards_user_id;


--changeset program:004-add-keycloak-id-to-users
--comment: Добавление колонки keycloak_id для связи с Keycloak и создание индекса для неё
ALTER TABLE users
    ADD COLUMN keycloak_id VARCHAR(255);

CREATE UNIQUE INDEX IF NOT EXISTS idx_users_keycloak_id ON users(keycloak_id);
--rollback ALTER TABLE users DROP COLUMN keycloak_id;


--changeset program:005-create-table-orders
--comment: Создание таблицы orders и добавление внешнего ключа
CREATE TABLE IF NOT EXISTS orders (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    deleted TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE
    );
--rollback DROP TABLE IF EXISTS orders;


--changeset program:006-create-table-items
--comment: Создание таблицы items
CREATE TABLE IF NOT EXISTS items(
    id SERIAL PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE,
    price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
--rollback DROP TABLE IF EXISTS items;


--changeset program:007-create-table-order-items
--comment: Создание таблицы order_items и добавление 2 внешнего ключа
CREATE TABLE IF NOT EXISTS order_items (
    id SERIAL PRIMARY KEY,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY(item_id) REFERENCES items(id) ON DELETE CASCADE ON UPDATE CASCADE
    );
--rollback DROP TABLE IF EXISTS order_items;


--changeset program:008-create-index-on-orders-user-id
--comment: Создание индекса на колонку user_id в orders
CREATE INDEX IF NOT EXISTS idx_orders_user_id ON orders(user_id);
--rollback DROP INDEX IF EXISTS idx_orders_user_id;


--changeset program:009-create-index-on-orders-status
--comment: Создание индекса на колонку status в orders
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
--rollback DROP INDEX IF EXISTS idx_orders_status;


--changeset program:010-create-index-on-orders-created-at
--comment: Создание индекса на колонку created_at в orders
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders(created_at);
--rollback DROP INDEX IF EXISTS idx_orders_created_at;


--changeset program:011-create-index-on-order-items-order-id
--comment: Создание индекса на колонку order_id в order_items
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);
--rollback DROP INDEX IF EXISTS idx_order_items_order_id;


--changeset program:012-create-index-on-order-items-item-id
--comment: Создание индекса на колонку item_id в order_items
CREATE INDEX IF NOT EXISTS idx_order_items_item_id ON order_items(item_id);
--rollback DROP INDEX IF EXISTS idx_order_items_item_id;