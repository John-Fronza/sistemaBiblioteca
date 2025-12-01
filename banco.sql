-- ============================
-- BANCO DE DADOS - BIBLIOTECA
-- ============================

CREATE DATABASE IF NOT EXISTS sistema_biblioteca;
USE sistema_biblioteca;

-- ============================
-- TABELA: usuario
-- ============================
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    telefone VARCHAR(20),
    ativo BOOLEAN DEFAULT TRUE
);

-- ============================
-- TABELA: livro
-- ============================
CREATE TABLE IF NOT EXISTS livro (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    isbn VARCHAR(30),
    disponivel BOOLEAN DEFAULT TRUE
);

-- ============================
-- TABELA: emprestimo
-- ============================
CREATE TABLE IF NOT EXISTS emprestimo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    livro_id INT NOT NULL,
    data_emprestimo DATE NOT NULL,
    data_devolucao_prevista DATE NOT NULL,
    data_devolucao_real DATE,
    devolvido BOOLEAN DEFAULT FALSE,
    renovado BOOLEAN DEFAULT FALSE,

    CONSTRAINT fk_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuario(id),

    CONSTRAINT fk_livro
        FOREIGN KEY (livro_id)
        REFERENCES livro(id)
);

-- ============================
-- DADOS DE EXEMPLO (OPCIONAL)
-- ============================

INSERT INTO usuario (nome, email, telefone, ativo) VALUES
('Ana Silva', 'ana@email.com', '1199999-1111', TRUE),
('João Pereira', 'joao@email.com', '1199999-2222', TRUE),
('Carlos Souza', 'carlos@email.com', '1199999-3333', TRUE);

INSERT INTO livro (titulo, autor, isbn, disponivel) VALUES
('Dom Casmurro', 'Machado de Assis', '978-85-1234-100-0', TRUE),
('O Senhor dos Anéis', 'J. R. R. Tolkien', '978-85-1234-200-0', TRUE),
('Clean Code', 'Robert C. Martin', '978-85-1234-300-0', TRUE);
