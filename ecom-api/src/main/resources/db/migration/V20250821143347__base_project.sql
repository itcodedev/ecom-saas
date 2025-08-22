CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =========================
-- Tenancy & Billing
-- =========================
CREATE TABLE IF NOT EXISTS tenant
(
    id            UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    name          VARCHAR(120) NOT NULL,
    subdomain     VARCHAR(80)  NOT NULL UNIQUE,
    custom_domain VARCHAR(255),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS plan
(
    id          UUID PRIMARY KEY     DEFAULT uuid_generate_v4(),
    code        VARCHAR(40) NOT NULL UNIQUE,
    name        VARCHAR(80) NOT NULL,
    price_cents INT         NOT NULL,
    currency    VARCHAR(10) NOT NULL DEFAULT 'BRL',
    limits      JSONB,
    active      BOOLEAN     NOT NULL DEFAULT TRUE,
    CHECK (price_cents >= 0)
);

CREATE TABLE IF NOT EXISTS subscription
(
    id                       UUID PRIMARY KEY     DEFAULT uuid_generate_v4(),
    tenant_id                UUID        NOT NULL REFERENCES tenant (id) ON DELETE CASCADE,
    plan_id                  UUID        NOT NULL REFERENCES plan (id),
    status                   VARCHAR(20) NOT NULL,
    provider                 VARCHAR(40) NOT NULL,
    provider_customer_id     VARCHAR(80),
    provider_subscription_id VARCHAR(80),
    started_at               TIMESTAMP   NOT NULL DEFAULT NOW(),
    current_period_end       TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_subscription_tenant ON subscription (tenant_id);

-- =========================
-- Users & Roles
-- =========================
CREATE TABLE IF NOT EXISTS role
(
    id   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS app_user
(
    id            UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    tenant_id     UUID, -- usuário pode existir antes da loja
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_role
(
    user_id UUID NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES role (id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- =========================
-- Catálogo (UUID everywhere)
-- =========================
CREATE TABLE IF NOT EXISTS category
(
    id         UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    tenant_id  UUID         NOT NULL,
    name       VARCHAR(120) NOT NULL,
    slug       VARCHAR(140) NOT NULL,
    parent_id  UUID,
    position   INT          NOT NULL DEFAULT 0,
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, slug),
    FOREIGN KEY (parent_id) REFERENCES category (id) ON DELETE SET NULL
);
CREATE INDEX IF NOT EXISTS idx_category_tenant ON category (tenant_id);
CREATE INDEX IF NOT EXISTS idx_category_slug ON category (tenant_id, slug);

CREATE TABLE IF NOT EXISTS product
(
    id          UUID PRIMARY KEY      DEFAULT uuid_generate_v4(),
    tenant_id   UUID         NOT NULL,
    category_id UUID, -- opcional
    name        VARCHAR(160) NOT NULL,
    slug        VARCHAR(180) NOT NULL,
    description TEXT,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, slug),
    FOREIGN KEY (category_id) REFERENCES category (id) ON DELETE SET NULL
);
CREATE INDEX IF NOT EXISTS idx_product_tenant ON product (tenant_id);
CREATE INDEX IF NOT EXISTS idx_product_category ON product (category_id);
CREATE INDEX IF NOT EXISTS idx_product_slug ON product (tenant_id, slug);

CREATE TABLE IF NOT EXISTS product_variant
(
    id          UUID PRIMARY KEY     DEFAULT uuid_generate_v4(),
    tenant_id   UUID        NOT NULL,
    product_id  UUID        NOT NULL,
    sku         VARCHAR(80) NOT NULL,
    price_cents INTEGER     NOT NULL,
    currency    VARCHAR(3)  NOT NULL DEFAULT 'BRL',
    stock_qty   INTEGER     NOT NULL DEFAULT 0,
    active      BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP   NOT NULL DEFAULT NOW(),
    UNIQUE (tenant_id, sku),
    FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE,
    CHECK (price_cents >= 0),
    CHECK (stock_qty >= 0)
);
CREATE INDEX IF NOT EXISTS idx_variant_tenant ON product_variant (tenant_id);
CREATE INDEX IF NOT EXISTS idx_variant_product ON product_variant (product_id);

CREATE TABLE IF NOT EXISTS product_image
(
    id         UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id  UUID NOT NULL,
    product_id UUID NOT NULL,
    url        TEXT NOT NULL,
    position   INT  NOT NULL    DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS idx_image_product ON product_image (product_id);

-- =========================
-- Pedidos & Pagamentos
-- =========================
CREATE TABLE IF NOT EXISTS "order"
(
    id          UUID PRIMARY KEY     DEFAULT uuid_generate_v4(),
    tenant_id   UUID        NOT NULL,
    customer_id UUID,
    status      VARCHAR(20) NOT NULL,
    total_cents INT         NOT NULL,
    created_at  TIMESTAMP   NOT NULL DEFAULT NOW(),
    CHECK (total_cents >= 0)
);
CREATE INDEX IF NOT EXISTS idx_order_tenant ON "order" (tenant_id);

CREATE TABLE IF NOT EXISTS order_item
(
    id               UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id         UUID NOT NULL REFERENCES "order" (id) ON DELETE CASCADE,
    variant_id       UUID NOT NULL REFERENCES product_variant (id),
    quantity         INT  NOT NULL,
    unit_price_cents INT  NOT NULL,
    CHECK (quantity > 0),
    CHECK (unit_price_cents >= 0)
);
CREATE INDEX IF NOT EXISTS idx_order_item_order ON order_item (order_id);

CREATE TABLE IF NOT EXISTS payment
(
    id                  UUID PRIMARY KEY     DEFAULT uuid_generate_v4(),
    order_id            UUID        NOT NULL REFERENCES "order" (id) ON DELETE CASCADE,
    provider            VARCHAR(40) NOT NULL,
    provider_payment_id VARCHAR(80),
    status              VARCHAR(20) NOT NULL,
    amount_cents        INT         NOT NULL,
    payload             JSONB,
    created_at          TIMESTAMP   NOT NULL DEFAULT NOW(),
    CHECK (amount_cents >= 0)
);
CREATE INDEX IF NOT EXISTS idx_payment_order ON payment (order_id);

-- =========================
-- Webhook & Integrações
-- =========================
CREATE TABLE IF NOT EXISTS webhook_event
(
    id          UUID PRIMARY KEY     DEFAULT uuid_generate_v4(),
    provider    VARCHAR(40) NOT NULL,
    event_type  VARCHAR(80) NOT NULL,
    external_id VARCHAR(120),
    payload     JSONB,
    processed   BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS bling_mapping
(
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id   UUID         NOT NULL,
    local_type  VARCHAR(30)  NOT NULL, -- ex.: 'product', 'order'
    local_id    UUID         NOT NULL,
    external_id VARCHAR(120) NOT NULL,
    UNIQUE (tenant_id, local_type, local_id),
    UNIQUE (tenant_id, local_type, external_id)
);

-- =========================
-- Seeds
-- =========================
INSERT INTO plan (code, name, price_cents, currency, limits, active)
VALUES ('BASIC', 'Plano Basic', 2990, 'BRL', '{
  "skus": 500,
  "users": 2
}', TRUE),
       ('PRO', 'Plano Pro', 7990, 'BRL', '{
         "skus": 5000,
         "users": 10
       }', TRUE)
ON CONFLICT (code) DO NOTHING;

CREATE TABLE IF NOT EXISTS email_verification_code
(
    id           UUID PRIMARY KEY    DEFAULT uuid_generate_v4(),
    user_id      UUID       NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    code         VARCHAR(6) NOT NULL,
    expires_at   TIMESTAMP  NOT NULL,
    attempts     INT        NOT NULL DEFAULT 0,
    max_attempts INT        NOT NULL DEFAULT 5,
    used_at      TIMESTAMP  NULL,
    created_at   TIMESTAMP  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_evc_user ON email_verification_code (user_id);
CREATE INDEX IF NOT EXISTS idx_evc_expires ON email_verification_code (expires_at);

-- garante a coluna do usuário (se ainda não existir)
ALTER TABLE app_user
    ADD COLUMN IF NOT EXISTS email_verified_at TIMESTAMP NULL;


