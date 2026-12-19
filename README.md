# EstoqueFacil

Sistema de Gerenciamento de Estoque desenvolvido como Projeto de Avaliação Profissional (APS). Uma aplicação web robusta para controlar inventário, requisições, fornecedores e movimentação de materiais.

## 📋 Visão Geral

**EstoqueFacil** é uma plataforma completa de gerenciamento de estoque que permite gerenciar:
- **Produtos** - Cadastro e controle de produtos com classificação e lotes
- **Fornecedores** - Gestão de fornecedores com informações de contato
- **Funcionários** - Cadastro de equipe com diferentes níveis de acesso
- **Requisições** - Solicitação e aprovação de materiais
- **Movimentação** - Entrada e saída de materiais com rastreamento
- **Relatórios** - Análises financeiras e de estoque
- **Inventário** - Controle físico e reconciliação de estoque

---

## 🏗️ Arquitetura

O EstoqueFacil é uma aplicação **Spring Boot em camadas** (controller → service → repository → PostgreSQL). Em Docker, a interface web roda em um container próprio, separada do backend, e um **Nginx** fica na frente como balanceador e proxy reverso. O backend continua sendo uma única aplicação (um só deploy, um só banco por instância); a distribuição é feita por **réplicas dessa aplicação** no modo cluster.

### Execução com Docker Compose (máquina única)

```mermaid
flowchart LR
    U["Navegador"] -->|"LB_PORT 8080"| LB["nginx-lb<br/>balanceador e proxy reverso"]
    LB -->|"frontend:80"| FE["frontend<br/>interface web"]
    LB -->|"backend-1:8080"| BE["backend-1<br/>Spring Boot (telas, API JWT, cluster)"]
    BE -->|"JDBC 5432"| DB[("db<br/>PostgreSQL 17")]
    U -.->|"NODE_PORT 8081 (acesso direto)"| BE
```

Os containers ficam em duas redes Docker: `frontend-net` (frontend e nginx-lb) e `backend-net` (db, backend-1 e nginx-lb). O `nginx-lb` é o único que participa das duas.

### Cluster Multi-Master (3 máquinas)

```mermaid
flowchart LR
    LB["Nginx / ALB"] --> N1["Nó 1<br/>EstoqueFacil"]
    LB --> N2["Nó 2<br/>EstoqueFacil"]
    LB --> N3["Nó 3<br/>EstoqueFacil"]
    N1 --- DB1[("PostgreSQL 1")]
    N2 --- DB2[("PostgreSQL 2")]
    N3 --- DB3[("PostgreSQL 3")]
    N1 <-->|"sincronização"| N2
    N2 <-->|"sincronização"| N3
    N1 <-->|"sincronização"| N3
```

Cada nó tem seu próprio PostgreSQL e troca eventos de alteração com os outros dois por endpoints internos (`/internal/**`), protegidos por um segredo compartilhado (`CLUSTER_SYNC_SECRET`).

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Descrição |
|-----------|--------|-----------|
| **Java** | 21 | Linguagem de programação principal |
| **Spring Boot** | 4.0.6 | Framework web e injeção de dependência |
| **PostgreSQL** | 17 | Banco de dados relacional |
| **Thymeleaf** | - | Template engine para views |
| **Jakarta Mail** | - | Envio de emails |
| **Maven** | - | Gerenciador de dependências |
| **Spring Security + JWT** | - | Login por sessão nas telas e API stateless com token JWT |
| **Flyway** | - | Migrações versionadas do banco de dados |
| **Docker / Docker Compose** | - | Execução em containers (banco, backend, frontend e balanceador) |
| **Nginx** | - | Balanceador de carga e proxy reverso |

---

## 📁 Estrutura do Projeto

```
EstoqueFacil/
├── src/
│   ├── main/
│   │   ├── java/com/EstoqueFacil/EstoqueFacil/
│   │   │   ├── model/              # Entidades JPA (Produto, Funcionario, etc)
│   │   │   ├── controller/         # Controllers Spring MVC e REST
│   │   │   ├── service/            # Lógica de negócio
│   │   │   ├── repository/         # Acesso a dados (JPA)
│   │   │   ├── cluster/            # Cluster multi-master (replicação, health, agendador)
│   │   │   ├── security/           # Autenticação JWT (filtro e serviço de token)
│   │   │   ├── utils/              # SecurityConfig, e-mails e helpers
│   │   │   ├── exception/          # Exceções customizadas
│   │   │   └── EstoqueFacilApplication.java
│   │   └── resources/
│   │       ├── application.properties   # Configurações Spring
│   │       ├── db/migration/            # Migrações Flyway (V1__baseline, V2__cluster_tables)
│   │       ├── static/css/              # Estilos CSS
│   │       └── templates/               # Páginas HTML Thymeleaf
│   │           ├── login.html
│   │           ├── recuperar-senha.html
│   │           ├── telas-almoxarife/    # Views do almoxarife
│   │           ├── telas-funcionario/   # Views do funcionário
│   │           └── telas-gerente/       # Views do gerente
│   └── test/
│       └── java/                    # Testes unitários e de integração
├── frontend/                        # Interface web em container próprio
├── nginx/                           # Balanceador / proxy reverso em container próprio
├── docs/                            # Guias do cluster e de deploy na AWS
│   ├── CLUSTER-MULTI-MASTER.md
│   ├── DEPLOY-AWS.md
│   └── DEPLOY-AWS-CLUSTER.md
├── sql/
│   └── EstoqueFacil.sql            # Script SQL do banco
├── certs/                           # Certificados de CA opcionais usados no build da imagem
├── .github/workflows/               # Teste automatizado do Docker Compose
├── Dockerfile                       # Imagem do backend
├── docker-compose.yml               # Máquina única: db + backend + frontend + nginx-lb
├── docker-compose.cluster-test.yml  # Cluster de 3 nós para teste local
├── docker-compose.aws.yml           # Deploy AWS em instância única (Caddy + HTTPS)
├── docker-compose.aws-cluster.yml   # Deploy AWS com 3 instâncias
├── .env.example                     # Modelo de variáveis de ambiente
├── pom.xml                          # Configuração Maven
├── mvnw / mvnw.cmd                 # Maven wrapper
├── run-app.ps1                     # Script para iniciar a aplicação
├── criar-gerente.ps1 / .sh         # Cria o gerente inicial de forma interativa
└── rebuild.ps1                     # Reconstrói o projeto e os containers (Windows)

```

---

## 🗄️ Modelo de Dados

### Principais Entidades:

- **Funcionario** - Usuários do sistema com cargos (GERENTE, FINANCEIRO, ALMOXARIFADO)
- **Fornecedor** - Fornecedores de produtos com CNPJ e contato
- **Produto** - Itens de estoque com classificação e preço
- **Lote** - Grupos de produtos com data de validade
- **Requisicao** - Solicitações de materiais com status
- **Movimentacao** - Entrada e saída de produtos
- **Setor** - Setores da empresa para alocação de funcionários
- **Endereco** - Informações de endereço compartilhadas
- **Relatorio** - Relatórios gerados do sistema
- **Telefone** - Telefones de funcionários e fornecedores
- **PasswordResetToken** - Tokens de recuperação de senha (armazenados como hash)

---

## ⚙️ Instalação e Configuração

### Pré-requisitos
 #### Execução com Docker
- Docker Engine ou Docker Desktop com Docker Compose
 #### Execução local
- Java 21+
- PostgreSQL 17+
- Maven 3.6+

### 1. Clonar e Configurar

```bash
git clone <url-do-repositorio>
cd EstoqueFacil
```

### 2. Configurar Banco de Dados

### Execução com Docker

O PostgreSQL é iniciado pelo Docker Compose. As migrações do Flyway (`V1__baseline.sql` e `V2__cluster_tables.sql`) criam a estrutura inicial e o Hibernate valida o esquema. O Compose para com uma mensagem clara se `DB_PASSWORD` ou `JWT_SECRET` estiverem vazios.

### Execução Local

Crie um banco PostgreSQL vazio e informe as credenciais no arquivo `.env`. Para execução local, use `DB_HOST=localhost`; o Compose configura o host `db` automaticamente.

Exemplo de configuração do banco:

```properties
DB_HOST=localhost
DB_NAME=estoquefacil
DB_USER=postgres
DB_PASSWORD=sua-senha
```

O esquema é gerenciado pelo **Flyway** (`classpath:db/migration`) com validação pelo Hibernate
(`spring.jpa.hibernate.ddl-auto=validate`). Mantenha o banco externo e o volume
PostgreSQL disponíveis antes de iniciar a aplicação.

### 3. Configurar Variáveis de Ambiente

Copie o modelo para `.env` na raiz do projeto e preencha todas as variáveis necessárias.

Linux/macOS:

```bash
cp .env.example .env
```

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

As variáveis incluem conexão PostgreSQL, SMTP, `JWT_SECRET` e, opcionalmente, configuração do cluster multi-master. `DB_PASSWORD` e `JWT_SECRET` são obrigatórios; a chave JWT deve ter pelo menos 32 bytes e ser a mesma em todas as instâncias.
Não é mais necessário informar dados de gerente ou setores no arquivo `.env`.
O modelo `.env.example` ainda não traz a linha do JWT: adicione `JWT_SECRET=<chave>` ao seu `.env` (o Docker Compose não inicia sem ela).

Gere os segredos antes de iniciar. No PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[BitConverter]::ToString($bytes).Replace('-', '').ToLowerInvariant()
$rng.Dispose()
```

Use um valor aleatório diferente para `DB_PASSWORD` e `JWT_SECRET`. No modo cluster, configure também `CLUSTER_SYNC_SECRET` com a mesma chave forte em todos os nós.
O inicializador portátil gera e guarda suas próprias credenciais no diretório de dados; para reutilizar uma base portátil antiga sem arquivo de credenciais, informe a senha anterior em `PORTABLE_DB_PASSWORD`.

### 3.1. Criar o Gerente Inicial e os Setores

Após iniciar o banco de dados (ou subir os containers com `docker compose up --build -d`), execute o script interativo na raiz do projeto:

```powershell
.\criar-gerente.ps1
```

O script solicita os dados do gerente no terminal (com máscara de senha), valida CPF/e-mail/senha forte com as regras do sistema e grava a senha com hash BCrypt. Em Docker, ele detecta sozinho o serviço do backend (`backend-1`, ou `app-1`/`app` em arranjos antigos).

Em seguida, faça login em `http://localhost:8080/login` com o gerente criado e acesse **Gerenciar Setores** (`/gerenciar-setores`) no menu lateral para cadastrar setores manualmente ou gerar os setores padrão (Gerência, Almoxarifado e Financeiro) com um clique. Ao cadastrar um setor manualmente o tipo é opcional: além de Gerência, Almoxarifado e Financeiro existem os tipos Operacional e Administrativo, e **Geral / Padrão** é usado quando nenhum tipo é escolhido.

### 4. Compilar a aplicação (Somente Execução Local)

```bash
./mvnw clean install
```

## 🚀 Executando a Aplicação

### Execução com Docker
```bash
docker compose up --build
```

O Compose sobe quatro containers:

| Serviço | Função | Porta no host |
|---------|--------|---------------|
| `db` | PostgreSQL 17 (volume `pg_data`) | - |
| `backend-1` | Aplicação Spring Boot | `NODE_PORT` (padrão 8081) |
| `frontend` | Interface web | - |
| `nginx-lb` | Balanceador e proxy reverso | `LB_PORT` (padrão 8080) |

O `nginx-lb` só inicia depois que o `backend-1` e o `frontend` estiverem saudáveis. O primeiro build pode demorar alguns minutos.

#### Cluster de 3 nós na mesma máquina (teste)

```bash
docker compose -f docker-compose.cluster-test.yml up --build
```

Sobe três nós (`app-1`, `app-2`, `app-3`), cada um com seu PostgreSQL, atrás do mesmo balanceador.

No Windows, o script `.\rebuild.ps1` reconstrói o projeto e os containers em etapas e acompanha os logs.

### Execução Local

#### Via Maven

```bash
./mvnw spring-boot:run
```

#### Via PowerShell (Windows)

```powershell
.\run-app.ps1
```

#### Via JAR

```bash
java -jar target/EstoqueFacil-0.0.1-SNAPSHOT.jar
```

Em Docker, acesse pelo balanceador em `http://localhost:8080` (`LB_PORT`). O backend também fica exposto diretamente em `http://localhost:8081` (`NODE_PORT`).

#### **A aplicação estará disponível em: http://localhost:8080**

---

## 🔐 Autenticação e Níveis de Acesso

O sistema possui três níveis de cargo:

| Cargo | Permissões |
|-------|-----------|
| **GERENTE** | Acesso total - Gerencia funcionários, fornecedores, relatórios e análises |
| **FINANCEIRO** | Gerencia entrada de materiais, requisições e relatórios financeiros |
| **ALMOXARIFADO** | Controle de estoque - Entrada/saída de materiais e movimentação |

O backend usa três cadeias de segurança:

- **Telas (Thymeleaf):** login por CPF e senha, com sessão e proteção CSRF.
- **API (`/api/auth/**`, `/api/v1/**`, `/api/dashboard/**`, `/api/cluster/**`):** stateless, com token **JWT** (Bearer) e as mesmas regras de cargo.
- **Cluster (`/internal/**`):** acessível apenas pelos outros nós, com segredo compartilhado.

---

## 📋 Funcionalidades Principais

### Dashboard
- Visão geral do sistema por perfil
- Métricas de estoque e requisições

### Gerenciamento de Produtos
- ✅ Cadastrar produtos com classificação
- ✅ Gerenciar lotes e validade
- ✅ Controlar quantidade em estoque
- ✅ Definir preços e custos

### Requisições
- ✅ Criar solicitações de materiais
- ✅ Aprovar/rejeitar requisições
- ✅ Acompanhar histórico

### Controle de Estoque
- ✅ Entrada de materiais de fornecedores
- ✅ Saída de materiais para setores
- ✅ Movimentação de produtos
- ✅ Inventário físico

### Relatórios
- ✅ Análise financeira
- ✅ Relatório de movimentação
- ✅ Histórico de requisições

### Gerenciamento de Dados
- ✅ Cadastro de funcionários
- ✅ Cadastro de fornecedores
- ✅ Gestão de setores (Gerência, Almoxarifado, Financeiro, Operacional, Administrativo e Geral/Padrão)
- ✅ Endereços

### Distribuição e Alta Disponibilidade
- ✅ Cluster Multi-Master peer-to-peer com até 3 nós, cada um com seu PostgreSQL, sincronizados automaticamente (`CLUSTER_ENABLED=true`)
- ✅ Tolerância a falhas: o nó que cair volta e se sincroniza sozinho (cenários descritos em `docs/CLUSTER-MULTI-MASTER.md`)
- ✅ Eleição de líder e modo quórum configuráveis (`CLUSTER_QUORUM_ENABLED`, heartbeat e timeouts)
- ✅ Balanceamento de carga e proxy reverso com Nginx
- ✅ Expurgo automático de eventos antigos de sincronização (30 dias por padrão) e pasta de backup configurável
- ✅ Deploy na AWS em instância única ou com 3 instâncias

---

## 🧪 Validações e Exceções

O projeto implementa validações robustas:

- **CampoPreenchimento** - Validação de campos obrigatórios
- **ErroDePreenchimentoInvalidoException** - Dados em formato inválido
- **TelefoneInvalidoException** - Telefone inválido (11 dígitos)
- **ValorEquivocado** - Valores inconsistentes
- **ObjetoNaoEncontrado** - Recurso não encontrado
- Endereço - CEP precisa ter 8 dígitos

---

## 📧 Notificações por Email

O sistema envia notificações automáticas:
- ✉️ Confirmação de requisições
- ✉️ Aviso de estoque baixo
- ✉️ Notificações para fornecedores
- ✉️ Recuperação de senha

---

## 📜 Estilos e Interface

Os estilos CSS estão organizados por funcionalidade:
- `login.css` - Página de login
- `dashboard.css` - Painéis do sistema
- `cadastrar-produto.css` - Formulário de produtos
- `controle-estoque.css` - Controle de estoque
- `relatorio-financeiro.css` - Relatórios
- E outros específicos por função
---

## 📝 Scripts Úteis

### Executar testes
```bash
./mvnw test
```

### Gerar JAR executável
```bash
./mvnw clean package
```

### Limpar e reconstruir
```bash
./mvnw clean install -DskipTests
```

### Reconstruir projeto e containers (Windows)
```powershell
.\rebuild.ps1
```

---

## 🔄 Endpoints Principais (Exemplos)

```
GET  /login                    - Página de login
GET  /gerenciar-setores        - Gestão de setores (gerente)
GET  /requisicao               - Requisições
GET  /api/cluster/status       - Estado do cluster (gerente, JWT)
GET  /actuator/health          - Saúde da aplicação (usado pelos healthchecks)
     /api/auth/**              - Autenticação da API (JWT)
     /api/v1/**                - API REST protegida por JWT
     /internal/**              - Sincronização entre nós do cluster (uso interno)
```

---

## 🛡️ Segurança

- Spring Security habilitado
- API stateless com JWT (`JWT_SECRET` com pelo menos 32 bytes, igual em todas as instâncias) e CORS configurável (`CORS_ALLOWED_ORIGINS`)
- Login por CPF e senha
- Autorização por perfis GERENTE, ALMOXARIFADO e FINANCEIRO
- Proteção CSRF ativa em formulários e requisições modificadoras
- Senha de usuários armazenada com BCrypt
- Token de recuperação de senha armazenado apenas como hash SHA-256
- Endpoints internos do cluster protegidos por segredo compartilhado
- Validação de entrada em todas as camadas
- Credenciais de banco e e-mail configuradas por variáveis de ambiente
- Validação de CPF/CNPJ

---

## 📞 Suporte e Contribuição

Para reportar bugs ou sugerir melhorias, entre em contato ou abra uma issue no repositório.

---

## 📄 Comandos Ùteis

```bash
# Iniciar e construir a aplicação
docker compose up --build

# Iniciar em segundo plano
docker compose up --build -d

# Ver status dos serviços
docker compose ps

# Acompanhar os logs da aplicação
docker compose logs -f backend-1

# Acompanhar todos os serviços (balanceador, backend e frontend)
docker compose logs -f nginx-lb backend-1 frontend

# Parar os serviços mantendo os dados
docker compose down

# Apagar também os dados persistidos do PostgreSQL
docker compose down -v
```



## 📄 Licença

Este projeto foi desenvolvido como trabalho acadêmico para a matéria de Análise e Projeto de Sistemas (APS) do curso de Análise e Desenvolvimento de Sistemas (ADS).

Projeto para o Instituto Federal De Pernambuco (IFPE - Campus Paulista).


# Desenvolvido por: Gabriel Veríssimo, Lucas Leandro, Matheus de Morais, Ronaldo Cesar e Thaynan Passos.

 Github dos desenvolvedores: GabVr, Lucas5812, Arkmetris, odlaanoR e Thaynan-Passos.

 Link pro GitHub de GabVr: https://github.com/GabVr

 Link pro GitHub de Thaynan-Passos:  https://github.com/Thaynan-passos

---

**Versão:** 0.0.1-SNAPSHOT  
**Status:** Em Desenvolvimento  
**Data Atualização:** 2026
