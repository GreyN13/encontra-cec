CREATE TABLE categoria (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL,
    CONSTRAINT uk_categoria_nome UNIQUE (nome)
);

CREATE TABLE local (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    bloco VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL,
    CONSTRAINT uk_local_nome_bloco UNIQUE (nome, bloco)
);

CREATE TABLE item (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NOT NULL,
    data_encontrado DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    imagem_url VARCHAR(500),
    categoria_id BIGINT NOT NULL,
    local_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_item_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    CONSTRAINT fk_item_local FOREIGN KEY (local_id) REFERENCES local(id),
    CONSTRAINT uk_item_nome_data_local UNIQUE (nome, data_encontrado, local_id)
);

CREATE TABLE devolucao (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    nome_recebedor VARCHAR(100) NOT NULL,
    turma_ou_setor VARCHAR(100) NOT NULL,
    data_devolucao DATE NOT NULL,
    observacao VARCHAR(255),
    CONSTRAINT fk_devolucao_item FOREIGN KEY (item_id) REFERENCES item(id),
    CONSTRAINT uk_devolucao_item UNIQUE (item_id)
);
