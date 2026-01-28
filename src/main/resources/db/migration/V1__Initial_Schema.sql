-- V1__Initial_Schema.sql
-- Migração inicial para criar as tabelas do banco de dados

-- Criar tabela de papéis (roles)
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true
);

-- Inserir papéis padrão
INSERT INTO roles (name, description, active) VALUES
    ('USER', 'Usuário comum com acesso básico', true),
    ('ADMIN', 'Administrador com acesso total', true)
ON CONFLICT (name) DO NOTHING;

-- Criar tabela de usuários
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    profile_picture TEXT,
    bio TEXT,
    email_verified BOOLEAN NOT NULL DEFAULT false,
    two_factor_enabled BOOLEAN NOT NULL DEFAULT false,
    active BOOLEAN NOT NULL DEFAULT true,
    deleted BOOLEAN NOT NULL DEFAULT false,
    last_login_at TIMESTAMP NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_active ON users(active);

-- Criar tabela de mercados
CREATE TABLE IF NOT EXISTS mercados (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    descricao TEXT NOT NULL,
    endereco VARCHAR(255) NOT NULL,
    bairro VARCHAR(100),
    estado VARCHAR(2),
    cep VARCHAR(10),
    latitude NUMERIC NOT NULL,
    longitude NUMERIC NOT NULL,
    telefone_principal VARCHAR(20),
    telefone_secundario VARCHAR(20),
    email VARCHAR(255),
    website TEXT,
    foto_capa TEXT,
    foto_logo TEXT,
    avaliacao_media DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    total_avaliacoes INTEGER NOT NULL DEFAULT 0,
    ativo BOOLEAN NOT NULL DEFAULT true,
    deletado BOOLEAN NOT NULL DEFAULT false,
    aprovado BOOLEAN NOT NULL DEFAULT false,
    motivo_rejeicao VARCHAR(255),
    user_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_mercado_ativo ON mercados(ativo);
CREATE INDEX idx_mercado_usuario ON mercados(user_id);
CREATE INDEX idx_mercado_latitude ON mercados(latitude);
CREATE INDEX idx_mercado_longitude ON mercados(longitude);

-- Criar tabela de avaliações
CREATE TABLE IF NOT EXISTS avaliacoes (
    id BIGSERIAL PRIMARY KEY,
    estrelas INTEGER NOT NULL,
    comentario TEXT NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT true,
    user_id BIGINT NOT NULL REFERENCES users(id),
    mercado_id BIGINT NOT NULL REFERENCES mercados(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE(user_id, mercado_id)
);

CREATE INDEX idx_avaliacao_usuario ON avaliacoes(user_id);
CREATE INDEX idx_avaliacao_mercado ON avaliacoes(mercado_id);

-- Criar tabela de comentários
CREATE TABLE IF NOT EXISTS comentarios (
    id BIGSERIAL PRIMARY KEY,
    texto TEXT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT true,
    user_id BIGINT NOT NULL REFERENCES users(id),
    avaliacao_id BIGINT NOT NULL REFERENCES avaliacoes(id),
    comentario_pai_id BIGINT REFERENCES comentarios(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_comentario_usuario ON comentarios(user_id);
CREATE INDEX idx_comentario_avaliacao ON comentarios(avaliacao_id);
CREATE INDEX idx_comentario_pai ON comentarios(comentario_pai_id);

-- Criar tabela de favoritos
CREATE TABLE IF NOT EXISTS favoritos (
    id BIGSERIAL PRIMARY KEY,
    ativo BOOLEAN NOT NULL DEFAULT true,
    user_id BIGINT NOT NULL REFERENCES users(id),
    mercado_id BIGINT NOT NULL REFERENCES mercados(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE(user_id, mercado_id)
);

CREATE INDEX idx_favorito_usuario ON favoritos(user_id);
CREATE INDEX idx_favorito_mercado ON favoritos(mercado_id);

-- Criar tabela de notificações
CREATE TABLE IF NOT EXISTS notificacoes (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(100) NOT NULL,
    mensagem TEXT NOT NULL,
    tipo VARCHAR(50),
    url_destino VARCHAR(255),
    lida BOOLEAN NOT NULL DEFAULT false,
    ativa BOOLEAN NOT NULL DEFAULT true,
    user_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_notificacao_usuario ON notificacoes(user_id);
CREATE INDEX idx_notificacao_lida ON notificacoes(lida);

-- Criar tabela de promoções
CREATE TABLE IF NOT EXISTS promocoes (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    descricao TEXT NOT NULL,
    foto TEXT,
    desconto INTEGER NOT NULL,
    codigo VARCHAR(500),
    ativa BOOLEAN NOT NULL DEFAULT true,
    mercado_id BIGINT NOT NULL REFERENCES mercados(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_promocao_mercado ON promocoes(mercado_id);
CREATE INDEX idx_promocao_ativa ON promocoes(ativa);

-- Criar tabela de horários de funcionamento
CREATE TABLE IF NOT EXISTS horarios_funcionamento (
    id BIGSERIAL PRIMARY KEY,
    dia_semana VARCHAR(20) NOT NULL,
    hora_abertura VARCHAR(5) NOT NULL,
    hora_fechamento VARCHAR(5) NOT NULL,
    aberto BOOLEAN NOT NULL DEFAULT true,
    mercado_id BIGINT NOT NULL REFERENCES mercados(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_horario_mercado ON horarios_funcionamento(mercado_id);

-- Criar tabela de refresh tokens
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    token TEXT NOT NULL UNIQUE,
    ativo BOOLEAN NOT NULL DEFAULT true,
    user_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_refresh_token_usuario ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_token_token ON refresh_tokens(token);

-- Criar tabela de códigos 2FA
CREATE TABLE IF NOT EXISTS two_factor_codes (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(6) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT true,
    user_id BIGINT NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_2fa_usuario ON two_factor_codes(user_id);

-- Criar tabela de logs de auditoria
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL PRIMARY KEY,
    acao VARCHAR(100) NOT NULL,
    nome_entidade VARCHAR(100) NOT NULL,
    id_entidade BIGINT NOT NULL,
    alteracoes_antes TEXT,
    alteracoes_depois TEXT,
    status_operacao VARCHAR(50) NOT NULL,
    observacoes VARCHAR(500),
    user_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    updated_by VARCHAR(255) NOT NULL DEFAULT 'SISTEMA',
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_audit_usuario ON audit_logs(user_id);
CREATE INDEX idx_audit_acao ON audit_logs(acao);
CREATE INDEX idx_audit_entidade ON audit_logs(nome_entidade);

-- Criar tabela de relacionamento entre usuários e papéis
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id),
    role_id BIGINT NOT NULL REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

-- Adicionar um usuário administrador para testes
INSERT INTO users (email, username, full_name, password, active, email_verified, last_login_at)
VALUES ('admin@mercados.com', 'admin', 'Administrador', '$2a$10$N9qo8ucoathNYezXQsXEbeVrjLEMsqwG7Leutzz5KHGD1H8KE.H5m', true, true, NOW())
ON CONFLICT (email) DO NOTHING;

-- Associar admin ao papel ADMIN
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r 
WHERE u.email = 'admin@mercados.com' AND r.name = 'ADMIN'
ON CONFLICT DO NOTHING;
