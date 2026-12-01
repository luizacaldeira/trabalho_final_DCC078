# API de Vendas (CRM) – Trabalho Final DCC078

API básica de vendas de planos de internet em Java 17 + Spring Boot 3 (Web, Data JPA, Validation, H2).

O guia completo de implementação e os padrões de projeto adotados estão em [docs/GUIA.md](docs/GUIA.md).
O diagrama de classes com a visão geral e os padrões de projeto (Mermaid) está em [docs/DIAGRAMAS.md](docs/DIAGRAMAS.md).
As tarefas estão nas issues do repositório (labels `bloqueante` / `não bloqueante`).

## Executar

```bash
mvn spring-boot:run
```

Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:crm`, usuário `sa`).

## Testes

```bash
mvn test
```

## Estrutura

Organização por funcionalidade (`cliente`, `plano`, `venda`, `comum`) em `src/main/java/com/empresa/crm`.
Dentro de `venda`: `regra` (Singleton), `status` (State) e `preco` (Strategy + Factory).
