# 💰 ControlFinance API

API REST para controle financeiro pessoal desenvolvida com Spring Boot.

## 🛠️ Tecnologias
- Java 17
- Spring Boot 4.0.6
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL
- Lombok
- Bean Validation
- Testes unitários
- Teste de integração

## 📦 Estrutura do Projeto
```
dev.gabriel.ControlFinance/
├── config/       # JWT e Security
├── controller/   # Endpoints REST
├── dto/          # Records de entrada e saída
├── exception/    # Tratamento global de erros
├── model/        # Entidades JPA
├── repository/   # Interfaces JPA
└── service/      # Regras de negócio
```

## ⚙️ Configuração

### Pré-requisitos
- Java 17+
- PostgreSQL
- Maven

### application.properties
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/controle_financeiro
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
spring.jpa.hibernate.ddl-auto=update

security.config.prefix=Bearer
security.config.key=sua-chave-secreta
security.config.expiration=3600000
```

## 🔗 Endpoints do API

### Auth
| Método | Rota | Descrição | Auth |
|--------|------|-----------|----|
| POST | /auth/register | Registrar usuário | ❌ |
| POST | /auth/login | Login e geração do token | ❌ |

### Categories
| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| POST | /categories | Criar categoria | ✅ |
| GET | /categories | Listar categorias | ✅ |
| PUT | /categories/{id} | Atualizar categoria | ✅ |
| DELETE | /categories/{id} | Deletar categoria | ✅ |

### Transactions
| Método | Rota | Descrição | Auth |
|--------|------|-----------|------|
| POST | /transactions | Criar transação | ✅ |
| GET | /transactions | Listar transações | ✅ |
| PUT | /transactions/{id} | Atualizar transação | ✅ |
| DELETE | /transactions/{id} | Deletar transação | ✅ |
| GET | /transactions/summary | Resumo financeiro | ✅ |
| GET | /transactions/period | Filtrar por período | ✅ |

## 📋 Exemplos de Uso

### Registrar usuário
POST /auth/register
```json
{
    "username": "gabriel",
    "password": "123456"
}
```

### Login
POST /auth/login
```json
{
    "username": "gabriel",
    "password": "123456"
}
```
Retorna o Token:
```json
{
    "token": "Bearer eyJhbGci..."
}
```
Copie o token, vá para categoria e transação

### Criar categoria
* POST /categories
* Authorization: Bearer {token}
```json
{
    "name": "Alimentação",
    "type": "EXPENSE"
}
```

### Criar transação
* POST /transactions
* Authorization: Bearer {token}
```json
{
    "description": "Almoço",
    "amount": 35.90,
    "date": "2026-05-08",
    "type": "EXPENSE",
    "categoryId": 1
}
```

### Resumo financeiro
* GET /transactions/summary
* Authorization: Bearer {token}
```json
{
    "income": 0.00,
    "expense": 35.90,
    "balance": -35.90
}
```

## 🔒 Autenticação

A API utiliza JWT. Após o login, inclua o token no header de todas as requisições:
```Authorization: Bearer {seu_token}```

## 📄 Licença
Desenvolvido por Gabriel Conceição