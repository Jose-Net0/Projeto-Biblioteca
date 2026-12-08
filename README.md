# 📚 Bibliotecar — Sistema de Gestão de Biblioteca

Sistema web completo de gestão de biblioteca (**API RESTful + Painel Web SPA adaptativo por perfil**), concebido na disciplina de **Projeto e Desenvolvimento de Sistemas** no **IFTM (Instituto Federal do Triângulo Mineiro)** para a *Biblioteca Aurora do Saber* e construído em **Java 21** e **Spring Boot 3.5**.

---

## 📸 Interface do Sistema

### Tela de Login (`UC001`)
Login institucional com validação por e-mail e acesso rápido para os três perfis (**Administrador**, **Bibliotecário** e **Aluno**):

![Tela de Login do Bibliotecar](docs/images/01-login.png)

### Visão Geral — Dashboard
Indicadores em tempo real de acervo disponível, itens em circulação, atrasos com devolução rápida e emissão de comprovantes em PDF:

![Visão Geral do Bibliotecar](docs/images/02-dashboard.png)

### Principais Módulos Operacionais e Portal do Aluno

| Balcão de Empréstimo (`UC003`) | Devoluções, Renovações e Multas |
| :---: | :---: |
| ![Balcão de Empréstimo](docs/images/03-balcao-emprestimo.png) | ![Devoluções e Multas](docs/images/04-devolucoes-multas.png) |

| Acervo de Livros (`UC007`) | Relatórios Gerenciais em PDF e Excel (`UC008`) |
| :---: | :---: |
| ![Acervo de Livros](docs/images/05-acervo-livros.png) | ![Relatórios Gerenciais](docs/images/06-relatorios-gerenciais.png) |

#### Portal do Aluno (`RF11`)
Visão exclusiva para estudantes acompanharem seus empréstimos ativos, notificações de vencimento próximo e fila de reservas:

![Portal do Aluno](docs/images/07-portal-aluno.png)

---

## 🎯 Casos de Uso Implementados (UC001 a UC010)

O sistema implementa integralmente os requisitos funcionais e regras de negócio da Especificação Funcional para os **3 atores** (**Aluno**, **Bibliotecário** e **Administrador**):

| Caso de Uso | Funcionalidade | Principais Regras de Negócio Aplicadas |
| :---: | :--- | :--- |
| **UC001** | **Autenticar-se** | Login por **e-mail** (`RNF01`) ou usuário, senha com hash `BCrypt` (`RN02`), sessão JWT por perfil (`RNF02`) e bloqueio temporário de **5 min após 3 falhas** consecutivas (`RN03`). |
| **UC002** | **Consultar Catálogo** | Pesquisa por título, autor, categoria, status ou ISBN e visualização de detalhes da obra. |
| **UC003** | **Registrar Empréstimos** | Valida aptidão do leitor (sem atraso/bloqueio/multa), limite padrão de **3 livros** (`RN01`), prazo em **dias úteis** (`RN02`), baixa automática de estoque e gravação do bibliotecário responsável. |
| **UC004** | **Configurar Regras e Multas** | Exclusivo do `Administrador` (`RN01`), validando consistência de prazo, limites, renovações, multa diária e teto máximo (`RN04`). |
| **UC005** | **Bloquear Usuário** | Impede duplicidade de bloqueio ativo, bloqueia automaticamente atrasos > 10 dias ou multas > R$ 50,00 (`RN01`) e exige quitação de pendências antes do desbloqueio (`RN03`). |
| **UC006** | **Gerenciar Usuários** | Cadastro, edição e exclusão/inativação com CPF único na máscara `NNN.NNN.NNN-NN` (`RN02`), impedindo baixa com empréstimos ou multas ativas (`RN01`). |
| **UC007** | **Gerenciar Livros** | CRUD completo do acervo com título único (`RN01`), controle de exemplares livres/totais, modo manutenção e proteção contra exclusão de obras emprestadas (`RN02`). |
| **UC008** | **Gerar Relatórios** | Exclusivo do `Administrador` (`RN01`): pré-visualização e exportação em **PDF** e **Excel (`.xls`)** de *Usuários*, *Livros* e *Movimentações* por período, com data/hora de emissão (`RN02`) e omissão de usuários bloqueados (`RN03`). |
| **UC009** | **Reservar Livro** | Fila de espera para obras emprestadas com cálculo da **posição na fila**, limite de **3 reservas ativas** por leitor (`RN01`) e aviso caso haja exemplar livre na estante. |
| **UC010** | **Emitir Comprovante PDF** | Geração de recibo em **PDF** (`OpenPDF`) com código da transação, leitor, livros, datas e operador responsável. |

Além disso, o **Portal do Aluno** exibe notificações automáticas de prazos próximos de devolução (`RF11`).

---

## 🏗️ Arquitetura

```mermaid
flowchart LR
    UI["Painel Web SPA\n(Visão Admin / Biblio / Aluno)"] -->|JSON + Bearer JWT| C["Controllers REST\n(/api/** + @Valid)"]
    C <-->|DTOs| S["Services\n(@Transactional + Regras)"]
    S --> D["Domínio\n(7 Entidades + Enums)"]
    S --> R["Repositories\n(Spring Data JPA)"]
    R --> DB[("H2 em memória\nou MySQL 8\n(Flyway Migrations)")]
```

### Entidades do Domínio
`Usuario` • `Livro` • `Emprestimo` • `ItemEmprestimo` • `Reserva` • `Bloqueio` • `RegraEmprestimo`

---

## 🚀 Como Executar e Testar Localmente

### Opção 1 — Rodar direto com um comando (Banco H2 em memória)
Pré-requisito: **JDK 21+**.

```powershell
# Windows (PowerShell / CMD)
.\mvnw.cmd spring-boot:run
```
```bash
# Linux / macOS
./mvnw spring-boot:run
```

Acesse no navegador:
- **Sistema Bibliotecar (Painel Web):** http://localhost:8080
- **Swagger UI (Documentação interativa da API):** http://localhost:8080/swagger-ui/index.html

#### Contas de Demonstração (botões de 1 clique na tela de login)
| Ator | E-mail / Login | Senha | O que vê no sistema |
| :--- | :---: | :---: | :--- |
| **Administrador** | `carla@iftm.edu.br` *(ou `admin`)* | `admin123` | Painel completo + **Relatórios PDF/Excel (UC008)** + edição de **Regras (UC004)** + equipe |
| **Bibliotecário** | `marcos@iftm.edu.br` *(ou `biblio`)* | `biblio123` | Dashboard, Balcão de Empréstimo, Devoluções/Multas, Livros, Usuários, Reservas e Bloqueios |
| **Aluno** | `andre@aluno.iftm.edu.br` | `aluno123` | **Portal do Aluno:** Meus Empréstimos, avisos de vencimento, Catálogo e Minhas Reservas |

*(Como o perfil padrão usa H2 em memória, basta reiniciar o servidor para restaurar a massa inicial de demonstração.)*

---

### Opção 2 — Subir com MySQL 8 via Docker Compose

```bash
docker compose up --build
```

---

### Executar os Testes Automatizados

```powershell
.\mvnw.cmd test
```

---

## 🛠️ Tecnologias Utilizadas

- **Java 21** & **Spring Boot 3.5** (`Spring Web`, `Spring Data JPA`, `Bean Validation`, `Spring Security`, `OAuth2 Resource Server JWT`, `Actuator`)
- **Flyway** + **H2 Database** / **MySQL 8**
- **OpenPDF** & **SpreadsheetML** (comprovantes e relatórios em PDF e Excel)
- **SpringDoc OpenAPI 2.8 (Swagger UI)**
- **HTML5, CSS3 & Vanilla JavaScript** (SPA responsiva sem etapa de build externa)
- **JUnit 5 & MockMvc** + **Docker** + **GitHub Actions CI**

---

## 👥 Equipe e Créditos

Projeto desenvolvido como trabalho acadêmico na disciplina **Projeto de Desenvolvimento de Sistemas** no **IFTM (Instituto Federal do Triângulo Mineiro)**:

- **Professor Orientador:** [Prof. Bruno Queiroz](https://github.com/brunoqp78) (`@brunoqp78`)
- **Desenvolvedores (Alunos):**
  - [José Antônio Ranieri Neto](https://github.com/Jose-Net0) (`@Jose-Net0`)
  - [Andressa Vieira](https://github.com/Andressafv) (`@Andressafv`)
  - [Mayco Vinicius](https://github.com/Mayco425) (`@Mayco425`)
