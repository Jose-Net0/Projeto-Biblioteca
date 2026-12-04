# Sistema de Gestão de Biblioteca — API REST com Spring Boot

API REST e interface web desenvolvidas em **Java 21** e **Spring Boot 3** para gerenciamento completo de acervo, usuários, empréstimos, devoluções, reservas e controle de bloqueios de uma biblioteca acadêmica.

---

## Contexto do Projeto

Projeto desenvolvido na disciplina **Projeto e Desenvolvimento de Sistemas** no **IFTM (Instituto Federal do Triângulo Mineiro)**, construído sobre a configuração inicial da disciplina e expandido com a modelagem completa do domínio, regras de negócio transacionais, geração de comprovantes em PDF, carga inicial de dados (`data.sql`), endpoints RESTful e página web integrada de consulta.

---

## Principais Funcionalidades e Regras de Negócio

- **Gestão de Usuários (`/usuarios`):** cadastro, atualização, remoção e busca filtrada por ID, nome, CPF, matrícula, e-mail, tipo de usuário e status (`ATIVO` / `INATIVO`).
- **Consulta de Acervo (`/livros`):** listagem geral e pesquisa dinâmica por código, título, autor, categoria ou disponibilidade (`Disponível`, `Emprestado`, `Reservado`, `Em manutenção`).
- **Controle de Empréstimos (`/emprestimos` e `/itens-emprestimo`):**
  - Validação automática de **usuário ativo** e ausência de **bloqueios ou atrasos pendentes**.
  - Limite máximo de **3 empréstimos ativos simultâneos** por usuário.
  - Verificação de estoque de exemplares e atualização automática da quantidade disponível.
  - Cálculo de data prevista de devolução considerando **dias úteis** (ignorando sábados e domingos).
  - Emissão de comprovante de empréstimo e suporte à geração de **PDF** via `OpenPDF` (`ComprovantePdfGenerator`).
- **Interface Web Integrada (`/`):** página responsiva servida em `src/main/resources/static/index.html` para pesquisa rápida no sistema.
- **Documentação Interativa:** endpoints documentados e testáveis pelo navegador via **Swagger UI (SpringDoc OpenAPI)** e banco em memória **H2** já populado automaticamente ao iniciar (`data.sql`).

---

## Arquitetura em Camadas

```text
Projeto-Biblioteca/
├── src/main/java/org/iftm/modelo_api_rest/
│   ├── controllers/        # Endpoints REST (Usuario, Livro, Emprestimo, ItemEmprestimo)
│   ├── services/           # Regras de negócio, validações e geração de PDF
│   ├── repositories/       # Persistência com Spring Data JPA e consultas customizadas
│   ├── entities/           # Modelo de domínio (7 entidades JPA inter-relacionadas)
│   └── ModeloApiRestApplication.java
├── src/main/resources/
│   ├── static/index.html   # Interface web responsiva de pesquisa
│   ├── application.properties
│   └── data.sql            # Massa de dados inicial carregada automaticamente
└── pom.xml                 # Configuração Maven e dependências
```

### Entidades do Domínio
`Usuario` • `Livro` • `Emprestimo` • `ItemEmprestimo` • `Reserva` • `Bloqueio` • `RegraEmprestimo`

---

## Principais Endpoints da API

| Recurso | Método | Rota | Descrição |
| :--- | :---: | :--- | :--- |
| **Livros** | `GET` | `/livros` | Lista todos os livros do acervo |
| **Livros** | `GET` | `/livros/search` | Filtra por `id`, `titulo`, `autor`, `categoria` ou `status` |
| **Usuários** | `GET` | `/usuarios` | Lista todos os usuários cadastrados |
| **Usuários** | `GET` | `/usuarios/search` | Filtra por `nome`, `cpf`, `matricula`, `email`, `tipoUsuario` ou `status` |
| **Usuários** | `POST` / `PUT` / `DELETE` | `/usuarios` e `/usuarios/{id}` | Criação, atualização e exclusão de usuários |
| **Empréstimos** | `GET` / `POST` | `/emprestimos` | Lista e registra empréstimos validando regras de negócio |
| **Empréstimos** | `GET` | `/emprestimos/search` | Pesquisa por `id`, `usuarioId` ou `itemId` |
| **Itens de Empréstimo** | `GET` / `POST` / `DELETE` | `/itens-emprestimo` | Gerencia itens emprestados e consulta por `status`, `emprestimoId` ou `cpf` |

---

## Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 3.3.3** (`Spring Web`, `Spring Data JPA`, `Spring Validation`, `Spring Actuator`)
- **H2 Database** (banco em memória padrão para execução imediata) & **MySQL Connector** (pronto para produção)
- **SpringDoc OpenAPI 2.6 (Swagger UI)** — documentação e testes interativos da API
- **OpenPDF** — geração de comprovantes em PDF
- **HTML5, CSS3 & JavaScript** — interface web estática integrada
- **Maven Wrapper (`mvnw`)** — compilação e execução sem exigir Maven instalado globalmente

---

## Como Executar Localmente

### Pré-requisitos
- **JDK 21** (ou JDK 17+, ajustando `<java.version>` no `pom.xml` se necessário)
- **Git**

### Passo a passo

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/Jose-Net0/Projeto-Biblioteca.git
   cd Projeto-Biblioteca
   ```

2. **Inicie a aplicação usando o Maven Wrapper:**
   - **Windows (PowerShell / CMD):**
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - **Linux / macOS:**
     ```bash
     ./mvnw spring-boot:run
     ```

3. **Acesse no navegador (porta padrão `8080`):**
   - **Interface Web:** `http://localhost:8080/index.html`
   - **Swagger UI (Testar API):** `http://localhost:8080/swagger-ui/index.html`
   - **Console do Banco H2:** `http://localhost:8080/h2-console` *(JDBC URL: `jdbc:h2:mem:testdb`, User: `sa`, sem senha)*
