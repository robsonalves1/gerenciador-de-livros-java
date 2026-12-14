CREATE DATABASE IF NOT EXISTS biblioteca CHARACTER SET utf8mb4;
USE biblioteca;

CREATE TABLE IF NOT EXISTS livros (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    titulo          VARCHAR(150) NOT NULL,
    autor           VARCHAR(100) NOT NULL,
    ano_publicacao  INT,
    disponivel      BOOLEAN NOT NULL DEFAULT TRUE,
    emprestado_para VARCHAR(100)
);