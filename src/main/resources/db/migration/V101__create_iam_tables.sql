-- Identity & Access Management: roles, cuentas de usuario y la relacion entre ambos.
-- role, user_account y user_role pertenecen al mismo bounded context, asi que user_role si tiene FKs fisicas.
-- Las filas de role las crea el seeder de IAM al iniciar la aplicacion (ApplicationReadyEventHandler).

CREATE TABLE role (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    CONSTRAINT uk_role_name UNIQUE (name),
    CONSTRAINT ck_role_name CHECK (name IN ('ROLE_FARMER', 'ROLE_OPERATOR'))
);

CREATE TABLE user_account (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL,
    email      VARCHAR(120) NOT NULL,
    password   VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL,
    version    BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_account_username UNIQUE (username),
    CONSTRAINT uk_user_account_email UNIQUE (email)
);

CREATE TABLE user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    CONSTRAINT pk_user_role PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user_account FOREIGN KEY (user_id) REFERENCES user_account (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES role (id)
);

CREATE INDEX idx_user_role_role_id ON user_role (role_id);
