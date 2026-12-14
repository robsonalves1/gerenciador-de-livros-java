# Documentação – Sistema de Biblioteca (Java + MySQL)

Aplicação de console para gerenciar o acervo de uma biblioteca, com persistência em MySQL via JDBC. O objetivo era aprender a utilizar o console com o Java e salvar os dados no banco MySQL.

## 1. Visão geral

O sistema permite cadastrar, listar, buscar, atualizar e remover livros, além de registrar empréstimos e devoluções. A interação acontece por um menu no terminal. Os dados ficam salvos em um banco MySQL, então permanecem após o encerramento do programa.

## 2. Tecnologias

| Item | Versão / Detalhe |
|---|---|
| Linguagem | Java 17+ (mínimo 14, por causa do `switch` com `->`) |
| Banco de dados | MySQL 8.x |
| Acesso ao banco | JDBC puro com MySQL Connector/J 8.x |
| Padrão de projeto | DAO (Data Access Object) |
| Interface | Console / terminal (`Scanner`) |
| Ferramenta de desenvolvimento | VS Code com Extension Pack for Java |

## 3. Estrutura do projeto

```
biblioteca/
├── schema.sql        # criação do banco e da tabela
├── lib/              # driver JDBC (.jar), se não usar Maven
└── src/
    ├── Conexao.java  # fábrica de conexões com o MySQL
    ├── Livro.java    # modelo (entidade)
    ├── LivroDAO.java # operações SQL
    └── Main.java     # menu e interação com o usuário
```

## 4. Arquitetura

O projeto é dividido em camadas simples, cada uma com uma responsabilidade:

- **Apresentação (`Main`)**: exibe o menu, lê a entrada do usuário, valida números e imprime os resultados. Não contém SQL.
- **Acesso a dados (`LivroDAO`)**: concentra todas as consultas SQL. Recebe e devolve objetos `Livro`.
- **Modelo (`Livro`)**: classe com os atributos de um livro, getters, setters e `toString()` para exibição.
- **Infraestrutura (`Conexao`)**: cria a conexão JDBC com URL, usuário e senha configurados.

Fluxo de uma operação: `Main` → `LivroDAO` → `Conexao` → MySQL.

## 5. Banco de dados

Tabela única `livros`:

| Coluna | Tipo | Descrição |
|---|---|---|
| `id` | INT, PK, auto incremento | Identificador do livro |
| `titulo` | VARCHAR(150), obrigatório | Título |
| `autor` | VARCHAR(100), obrigatório | Autor |
| `ano_publicacao` | INT | Ano de publicação |
| `disponivel` | BOOLEAN, padrão TRUE | Indica se o livro pode ser emprestado |
| `emprestado_para` | VARCHAR(100), opcional | Nome do leitor quando emprestado, ou `NULL` |

O banco se chama `biblioteca` e usa o conjunto de caracteres `utf8mb4`.

## 6. Classes e métodos

### `Conexao`

| Método | Função |
|---|---|
| `getConexao()` | Abre e retorna uma `Connection` com o MySQL |

URL, usuário e senha ficam em constantes no topo da classe.

### `Livro`

Atributos: `id`, `titulo`, `autor`, `anoPublicacao`, `disponivel`, `emprestadoPara`. O `toString()` mostra o status como "Disponível" ou "Emprestado para …".

### `LivroDAO`

| Método | Função |
|---|---|
| `inserir(Livro)` | Cadastra um novo livro (nasce disponível) |
| `listar()` | Retorna todos os livros, ordenados por título |
| `buscarPorTitulo(String)` | Busca parcial por título com `LIKE` |
| `atualizar(Livro)` | Altera título, autor e ano de um livro pelo `id` |
| `remover(int)` | Exclui um livro pelo `id` |
| `emprestar(int, String)` | Marca como emprestado, somente se estiver disponível |
| `devolver(int)` | Marca como disponível, somente se estiver emprestado |

Os métodos de alteração retornam `boolean`: `true` se alguma linha foi afetada, `false` caso o livro não exista ou o estado não permita a operação.

### `Main`

Mantém o laço do menu e chama o DAO conforme a opção escolhida. Os métodos utilitários `lerTexto` e `lerInt` tratam a entrada. `lerInt` repete a pergunta até receber um número válido.

## 7. Funcionalidades (menu)

| Opção | Ação |
|---|---|
| 1 | Cadastrar livro |
| 2 | Listar livros |
| 3 | Buscar por título |
| 4 | Atualizar livro |
| 5 | Remover livro |
| 6 | Emprestar livro |
| 7 | Devolver livro |
| 0 | Sair |

## 8. Regras de negócio

- Todo livro cadastrado começa como **disponível**.
- Um livro só pode ser **emprestado** se estiver disponível.
- Um livro só pode ser **devolvido** se estiver emprestado.
- Essas regras são verificadas no `WHERE` do próprio `UPDATE`, o que impede emprestar o mesmo livro duas vezes, mesmo com acessos simultâneos.
- Ao devolver, o campo `emprestado_para` volta a `NULL`.

## 9. Segurança e tratamento de erros

- Todas as consultas usam `PreparedStatement` com parâmetros, o que previne **SQL Injection**.
- Conexões, statements e result sets são fechados automaticamente com `try-with-resources`.
- Erros de banco (`SQLException`) são capturados no `Main` e exibidos como mensagem, sem derrubar o programa.
- Entradas numéricas inválidas são tratadas com `NumberFormatException`.

## 10. Configuração e execução

1. **Criar o banco:** execute o script no MySQL.
   ```bash
   mysql -u root -p < schema.sql
   ```
2. **Driver JDBC:** coloque o `mysql-connector-j-8.x.x.jar` na pasta `lib` ou adicione a dependência no `pom.xml` (Maven):
   ```xml
   <dependency>
       <groupId>com.mysql</groupId>
       <artifactId>mysql-connector-j</artifactId>
       <version>8.4.0</version>
   </dependency>
   ```
3. **Credenciais:** ajuste `URL`, `USUARIO` e `SENHA` em `Conexao.java`.
4. **Compilar e executar:**
   ```bash
   # Linux/Mac
   javac -cp .:mysql-connector-j-8.4.0.jar *.java
   java  -cp .:mysql-connector-j-8.4.0.jar Main

   # Windows
   javac -cp .;mysql-connector-j-8.4.0.jar *.java
   java  -cp .;mysql-connector-j-8.4.0.jar Main
   ```

No VS Code, basta abrir o `Main.java` e clicar em **Run** (ou `F5`). Se a leitura do teclado falhar, use `"console": "integratedTerminal"` no `launch.json`.

## 11. Problemas comuns

| Erro | Causa provável | Solução |
|---|---|---|
| `No suitable driver found` | `.jar` fora do classpath | Adicionar o driver em `referencedLibraries` ou no `pom.xml` |
| `Access denied for user` | Usuário ou senha incorretos | Revisar `Conexao.java` |
| `Unknown database 'biblioteca'` | Script não executado | Rodar o `schema.sql` |
| `Communications link failure` | MySQL parado ou porta errada | Iniciar o serviço e conferir a porta 3306 |

## 12. Limitações e melhorias futuras

- Não há histórico de empréstimos: apenas o estado atual do livro é guardado.
- Não existe cadastro de membros; o leitor é só um texto livre.
- Credenciais estão fixas no código. O ideal é usar variáveis de ambiente ou um arquivo de configuração.
- Mudar nome de variáveis e métodos para a língua inglesa
<!-- - Cada operação abre uma nova conexão. Um pool, como o HikariCP, melhoraria o desempenho.
- Sugestões de evolução: tabelas `membros` e `emprestimos` (com datas de retirada e devolução), prazo e multa por atraso, testes automatizados com JUnit e migração para Maven ou Gradle. -->