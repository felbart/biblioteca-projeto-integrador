CREATE DATABASE IF NOT EXISTS biblioteca
    CHARACTER SET utf8mb4;

USE biblioteca;

CREATE TABLE IF NOT EXISTS livros (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    ano_publicacao SMALLINT UNSIGNED
);

CREATE TABLE IF NOT EXISTS autores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS livro_autor (
    livro_id INT NOT NULL,
    autor_id INT NOT NULL,
    PRIMARY KEY (livro_id, autor_id),
    FOREIGN KEY (livro_id) REFERENCES livros (id) ON DELETE CASCADE,
    FOREIGN KEY (autor_id) REFERENCES autores (id)
);

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS emprestimos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    livro_id INT NOT NULL,
    usuario_id INT NOT NULL,
    data_emprestimo DATE NOT NULL,
    data_devolucao DATE,
    FOREIGN KEY (livro_id) REFERENCES livros (id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    CHECK (data_devolucao IS NULL OR data_devolucao >= data_emprestimo)
);

-- Os livros devem ser cadastrados pelo menu da aplicação.
-- Este script cria somente a estrutura, sem inserir dados de exemplo.
