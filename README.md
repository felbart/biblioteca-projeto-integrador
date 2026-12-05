# Sistema de Gerenciamento de Biblioteca

Projeto Integrador I-B — Análise e Desenvolvimento de Sistemas, PUC Goiás, 2026.

Aplicação Java com interface no terminal e persistência em MySQL via JDBC.

## Funcionalidades

- Cadastro, consulta, atualização de título e exclusão de livros.
- Códigos de exibição como `LIV-007`, preservando o ID do banco.
- Cadastro de leitores com nome e e-mail único.
- Empréstimos com leitores ordenados por ID, confirmação dos dados e mensagem com livro e leitor.
- Verificação de disponibilidade do livro e transação com bloqueio para registrar empréstimos.
- Consulta do histórico de empréstimos e registro de devoluções.

## Execução

Requisitos: JDK 21, Maven e MySQL. Execute `sql/biblioteca.sql` no MySQL para criar a estrutura. O script não insere dados automaticamente.

No terminal, a partir da pasta do projeto:

```powershell
mvn package dependency:copy-dependencies
java -cp "target/classes;target/dependency/*" Main
```

A aplicação conecta ao banco `biblioteca` em `127.0.0.1:3306`, com usuário `root`, e solicita a senha sem exibi-la. Execute em um terminal interativo para disponibilizar `System.console()`.

## Banco de dados

O script define `livros`, `autores`, `livro_autor`, `usuarios` e `emprestimos`. A tabela `livro_autor` representa o relacionamento N:N entre livros e autores. Livros e usuários possuem relacionamentos 1:N com empréstimos. O menu atual não administra autores ou o ano de publicação.

## Roteiro de demonstração

Use dados fictícios em um banco de teste:

1. Cadastre um livro e consulte a listagem.
2. Atualize o título e consulte novamente.
3. Cadastre um leitor, por exemplo, Ana Souza e `ana@example.com`.
4. Registre um empréstimo, confira os dados e confirme com `s`.
5. Consulte os empréstimos e registre a devolução.
6. Cadastre outro livro sem empréstimos e exclua-o para demonstrar o DELETE. Livros com histórico de empréstimos têm exclusão impedida pela chave estrangeira.

Para demonstrar o relacionamento com autores, cadastre dados fictícios em `autores` e `livro_autor` pelo MySQL, usando os IDs reais dos registros.

O relatório acadêmico, DER e vídeo de demonstração são entregáveis separados do código. A proposta estabelece relatório de até cinco páginas, excluindo apêndices e anexos, e vídeo de até cinco minutos.
