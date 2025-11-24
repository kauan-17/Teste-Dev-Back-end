# Support Dashboard + Receitas boas

Aplicação composta por:
- API de chamados (`backend`) em Spring Boot
- Microserviço de receitas (`backend-receitas`) em Spring Boot
- Frontend Angular (`frontend`)

## Requisitos
- Java 17 + Maven
- Node.js 18+ e npm
- Angular CLI (opcional, usamos `npx ng serve`)
- MySQL 8+ (ajuste credenciais em `backend/src/main/resources/application.properties`)

## Estrutura de pastas
- `backend/` — API de chamados (porta `8080`)
- `backend-receitas/` — Microserviço de receitas (porta `8081`)
- `frontend/` — Aplicação Angular (porta `4200`)

## Banco de Dados (MySQL)
Crie o schema e tabelas com os nomes e colunas abaixo:
```
CREATE TABLE CLIENTE (
  ID INT NOT NULL AUTO_INCREMENT,
  NOME VARCHAR(255) NOT NULL,
  PRIMARY KEY (ID)
);

CREATE TABLE MODULO (
  ID INT NOT NULL AUTO_INCREMENT,
  NOME VARCHAR(255) NOT NULL,
  PRIMARY KEY (ID)
);

CREATE TABLE TICKET (
  ID INT NOT NULL AUTO_INCREMENT,
  TITULO VARCHAR(255) NOT NULL,
  CODCLIENTE INT NOT NULL,
  CODMODULO INT NOT NULL,
  DATAABERTURA DATETIME NOT NULL,
  DATAENCERRAMENTO DATETIME NULL,
  PRIMARY KEY (ID),
  FOREIGN KEY (CODCLIENTE) REFERENCES CLIENTE(ID),
  FOREIGN KEY (CODMODULO) REFERENCES MODULO(ID)
);
```

Configure `application.properties` do backend conforme seu ambiente:
- `spring.datasource.url=jdbc:mysql://localhost:3306/sistema_tickets?...`
- `spring.datasource.username=root`
- `spring.datasource.password=123`

## Como rodar
1) Backend (API de chamados):
```
cd backend
mvn spring-boot:run
```
Acessível em `http://localhost:8080`.

2) Microserviço de receitas:
```
cd backend-receitas
mvn spring-boot:run
```
Acessível em `http://localhost:8081`.

3) Frontend Angular:
```
cd frontend
npm install
npm start
```
Acessível em `http://localhost:4200`.

## Endpoints principais
- API de chamados (`backend`):
  - `GET /api/dashboard?month={1..12}&year={YYYY}` — dados do dashboard
  - `GET /api/dashboard/count?month={1..12}&year={YYYY}` — contagem por período
  - `GET /api/tickets` — lista tickets
  - `POST /api/tickets` — cria ticket
    - Body: `{ titulo, codCliente, codModulo, dataAbertura, dataEncerramento? }`

- Microserviço de receitas (`backend-receitas`):
  - `GET /api/receitas?dish=pizza` — busca receitas na Forkify API
  - Erros em PT-BR com detalhes e lista de consultas válidas quando aplicável

## Frontend
- Tela principal com dois botões:
  - `Chamados de Suporte` → rota `/chamados`
  - `Receitas boas` → rota `/receitas`
- Tela Receitas boas: busca por prato e lista os resultados (link para fonte)

## Problemas comuns
- `ERR_CONNECTION_REFUSED` ao buscar receitas: inicie o microserviço em `8081`.
- Erro de banco relacionado a `codigo`: garanta que a tabela `TICKET` não possui coluna `codigo`.

## Contato
- Suporte: `kauan17neves@gmail.com`