# API de Votação

API REST, em Java com Spring Boot, para gerenciar sessões de votação de assembleias de cooperativas: cadastro de pautas, abertura de sessões com tempo limitado, recebimento de votos dos associados e apuração do resultado.

> 📄 Confira o enunciado original deste desafio em [CHALLENGE.md](./CHALLENGE.md).

## 🛠️ Tecnologias

- Java 21
- Spring Boot 4.1.2
- MySQL
- Maven
- Swagger UI
- Docker e Docker Compose

## 🚀 Como executar

### Pré-requisitos

- Java 21
- Docker e Docker Compose

### Passo a passo

1. Suba o banco de dados:

   ```bash
   docker compose up
   ```

2. Execute a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

3. A API fica disponível em `http://localhost:8080`.

4. A documentação (Swagger UI) fica em `http://localhost:8080/swagger-ui.html`.

### Configuração do banco

Os valores de conexão (host, usuário, senha e nome do banco) podem ser ajustados no `application.properties` e no `docker-compose.yml`.

## ✨ Funcionalidades

- Cadastrar e listar pautas.
- Abrir uma sessão de votação em uma pauta, com duração informada na abertura ou **1 minuto por padrão**.
- Receber votos `SIM` ou `NAO` dos associados, **um voto por associado por pauta**.
- Contabilizar os votos e informar o resultado da pauta, disponível após o encerramento da sessão.

## 🔗 Endpoints

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| `POST` | `/pautas` | Cadastra uma pauta | `201` |
| `GET` | `/pautas` | Lista as pautas | `200` |
| `POST` | `/pautas/{pautaId}/sessao` | Abre a sessão de votação da pauta | `201` |
| `POST` | `/pautas/{pautaId}/votos` | Registra o voto de um associado | `201` |
| `GET` | `/pautas/{pautaId}/resultado` | Apura o resultado da votação | `200` |

Os detalhes de cada endpoint (corpos de requisição e respostas) estão na documentação do Swagger.

## 📋 Regras de negócio

- Cada pauta tem **no máximo uma sessão** de votação.
- A sessão fica aberta de `abertura` até `fechamento`. No instante exato do fechamento, ela já conta como encerrada.
- O voto só é aceito com a sessão **aberta**.
- Cada associado vota **uma única vez por pauta**, garantido por uma constraint única `(pauta_id, associado_id)` no banco.
- O resultado só é exibido **depois do encerramento da sessão**. Antes disso, a consulta retorna `409`.
- Apuração por maioria simples: mais `SIM` que `NAO` resulta em `APROVADA`, o contrário em `REPROVADA`, e igualdade em `EMPATE`.
- A contagem é feita pelo próprio banco (`count`), sem carregar os votos na memória.

## ⚠️ Tratamento de erros

Todos os erros seguem o mesmo formato:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos",
  "camposInvalidos": [
    { "campo": "titulo", "mensagem": "O título é obrigatório" }
  ]
}
```

O campo `camposInvalidos` aparece apenas nos erros de validação.

| Status | Quando acontece |
|---|---|
| `400` | Campos inválidos no corpo, ou id em formato incorreto na URL |
| `404` | Pauta ou sessão não encontrada, ou rota inexistente |
| `409` | Já existe sessão para a pauta; associado já votou na pauta; resultado consultado com a sessão ainda aberta |
| `422` | Voto enviado depois do encerramento da sessão |

