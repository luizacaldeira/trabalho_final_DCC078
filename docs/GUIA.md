# API de Vendas – Guia de Implementação

API básica de vendas de planos de internet, em Java 17 com Spring Boot. O escopo é propositalmente simples: **sem integrações externas, sem envio de e-mail ou SMS**. Os padrões de projeto entram apenas onde resolvem um problema real da aplicação.

## Stack

- Java 17 ou superior
- Spring Boot 3 (Web, Data JPA, Validation)
- H2 em desenvolvimento (qualquer banco relacional em produção)
- JUnit 5 e Mockito para testes

## Estrutura de pacotes

Organização **por funcionalidade**: cada pasta reúne tudo de um assunto (entidade, repositório, service, controller e DTOs).

```
com.empresa.crm
├── CrmApplication.java
├── cliente
│   ├── Cliente.java
│   ├── ClienteRepository.java
│   ├── ClienteService.java
│   ├── ClienteController.java
│   └── dto
├── plano
│   ├── Plano.java
│   ├── PlanoRepository.java
│   ├── PlanoService.java
│   ├── PlanoController.java
│   └── dto
├── venda
│   ├── Venda.java
│   ├── VendaRepository.java
│   ├── VendaService.java
│   ├── VendaController.java
│   ├── dto
│   ├── regra        ← Singleton
│   ├── status       ← State
│   └── preco        ← Strategy + Factory
└── comum
    ├── GlobalExceptionHandler.java
    └── RecursoNaoEncontradoException.java
```

O pacote `comum` deve ficar pequeno: só o que é realmente compartilhado.

---

## Passos de implementação

### 1. Criar o projeto

No Spring Initializr, adicionar as dependências **Spring Web**, **Spring Data JPA**, **Validation** e **H2 Database**.

### 2. Criar a estrutura de pacotes

Criar os pacotes `cliente`, `plano`, `venda` e `comum`, conforme a árvore acima.

### 3. Entidades e repositórios

Criar `Cliente`, `Plano` e `Venda` (com cliente, plano, valor, status e data de criação) e um `JpaRepository` para cada uma.

### 4. DTOs e Bean Validation

Separar o que entra e sai da API do modelo do banco, usando `record` e anotações de validação:

```java
public record ClienteRequest(
        @NotBlank(message = "Nome é obrigatório")
        String nome,

        @NotBlank(message = "CPF é obrigatório")
        @CPF(message = "CPF inválido")
        String cpf,

        @Email(message = "E-mail inválido")
        String email
) {}
```

Ativar a validação no controller com `@Valid`:

```java
@PostMapping
public ResponseEntity<ClienteResponse> criar(@Valid @RequestBody ClienteRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(request));
}
```

A validação cobre apenas o **formato** dos dados recebidos. Regras que dependem de consulta ou do estado da venda ficam no service.

### 5. Services e controllers

Implementar o fluxo `controller → service → repository` para cliente, plano e venda. As regras de negócio ficam no service, nunca no controller.

### 6. Tratamento de erros

Centralizar as respostas de erro em um `@RestControllerAdvice`:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> erros.put(erro.getField(), erro.getDefaultMessage()));
        return ResponseEntity.badRequest().body(erros);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> tratarConflito(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", ex.getMessage()));
    }
}
```

### 7. Regras configuráveis da venda (Singleton)

Criar `RegrasVenda` e as propriedades no `application.yml` (detalhes na seção de padrões).

### 8. Status da venda (State)

Criar as classes de estado, o converter JPA e a ligação com a entidade `Venda` (sem enum de status).

### 9. Cálculo de preço (Strategy + Factory)

Criar a interface `CalculoPreco`, uma implementação por segmento e a seleção pelo mapa de beans do Spring.

### 10. Testes

- **Unitários** para os estados, as estratégias e as regras (sem subir o Spring).
- **Slice de web** (`@WebMvcTest`) para validar as respostas de erro dos endpoints.

---

## Padrões implementados

### Singleton: regras comerciais da venda

**Problema:** algumas regras valem para todas as vendas (prazo de expiração, desconto máximo, valor mínimo) e não devem ser duplicadas nem alteradas por cada parte do código.

**Solução:** uma única instância compartilhada, guardando essas regras. Em Spring, o bean já é único por padrão, então não é preciso escrever `getInstance()` com construtor privado.

```yaml
venda:
  prazo-expiracao-dias: 7
  desconto-maximo-percentual: 15.0
  valor-minimo: 50.0
```

```java
@ConfigurationProperties(prefix = "venda")
public record RegrasVenda(
        int prazoExpiracaoDias,
        double descontoMaximoPercentual,
        double valorMinimo
) {}
```

Registrar com `@ConfigurationPropertiesScan` na classe `CrmApplication`.

Uso no service:

```java
public boolean estaExpirada(Venda venda) {
    LocalDateTime limite = venda.getCriadaEm().plusDays(regras.prazoExpiracaoDias());
    return LocalDateTime.now().isAfter(limite);
}
```

O desconto máximo limita o desconto opcional informado na criação da venda (`descontoPercentual` no `VendaRequest`). O desconto é aplicado sobre o valor já calculado pela estratégia do segmento, e o valor final ainda precisa respeitar o valor mínimo:

```java
double desconto = request.descontoPercentual() == null ? 0.0 : request.descontoPercentual();
if (desconto > regras.descontoMaximoPercentual()) {
    throw new IllegalStateException("Desconto acima do máximo");
}
double valor = calcularValor(cliente, plano) * (1 - desconto / 100);
```

**Vantagens:** por ser um `record`, é imutável (nenhum código altera a regra em execução) e fácil de testar: `new RegrasVenda(7, 15.0, 50.0)`.

**Limite:** mudar um valor exige reiniciar a aplicação. Se a regra precisar mudar em tempo de execução, o caminho é guardá-la numa tabela do banco.

---

### State: status da venda

**Problema:** a venda passa por status com transições válidas (por exemplo, uma venda fechada não pode ser cancelada). Sem o padrão, o service acumula `if/else` sobre o status.

**Solução:** cada status vira uma classe que sabe quais transições aceita e para qual estado cada uma leva. A entidade guarda o próprio `EstadoVenda`, sem enum de status. Para persistir, um `AttributeConverter` do JPA grava o código do estado (`"ABERTA"`, `"FECHADA"`...) na coluna `status` e, ao ler, devolve a instância correspondente.

```java
public abstract class EstadoVenda {

    public EstadoVenda negociar() { throw naoPermitido("negociar"); }
    public EstadoVenda fechar()   { throw naoPermitido("fechar"); }
    public EstadoVenda cancelar() { throw naoPermitido("cancelar"); }

    public abstract String getCodigo();    // gravado no banco e exposto na API
    protected abstract String getNome();   // usado nas mensagens de erro

    private IllegalStateException naoPermitido(String acao) {
        return new IllegalStateException("Não é possível " + acao + " uma venda " + getNome());
    }
}
```

Os estados não guardam dados, então basta uma instância de cada:

```java
public final class EstadoAberta extends EstadoVenda {

    public static final EstadoAberta INSTANCIA = new EstadoAberta();

    private EstadoAberta() {}

    @Override
    public EstadoVenda negociar() { return EstadoEmNegociacao.INSTANCIA; }

    @Override
    public EstadoVenda cancelar() { return EstadoCancelada.INSTANCIA; }

    @Override
    public String getCodigo() { return "ABERTA"; }

    @Override
    protected String getNome() { return "aberta"; }
}
```

`EstadoEmNegociacao` aceita `fechar` e `cancelar`; `EstadoFechada` e `EstadoCancelada` não aceitam nenhuma transição (estados terminais) e só implementam `getCodigo()` e `getNome()`.

O converter é o único lugar que liga o texto do banco às classes:

```java
@Converter
public class EstadoVendaConverter implements AttributeConverter<EstadoVenda, String> {

    private static final Map<String, EstadoVenda> ESTADOS = Stream.of(
                    EstadoAberta.INSTANCIA, EstadoEmNegociacao.INSTANCIA,
                    EstadoFechada.INSTANCIA, EstadoCancelada.INSTANCIA)
            .collect(Collectors.toMap(EstadoVenda::getCodigo, Function.identity()));

    @Override
    public String convertToDatabaseColumn(EstadoVenda estado) {
        return estado.getCodigo();
    }

    @Override
    public EstadoVenda convertToEntityAttribute(String codigo) {
        EstadoVenda estado = ESTADOS.get(codigo);
        if (estado == null) {
            throw new IllegalArgumentException("Status desconhecido: " + codigo);
        }
        return estado;
    }
}
```

Na entidade:

```java
@Convert(converter = EstadoVendaConverter.class)
@Column(name = "status", nullable = false)
private EstadoVenda estado = EstadoAberta.INSTANCIA;

public void fechar() {
    this.estado = this.estado.fechar();
}
```

**Tabela de transições:**

| Estado atual | negociar | fechar | cancelar |
|---|---|---|---|
| Aberta | → Em negociação | não | → Cancelada |
| Em negociação | não | → Fechada | → Cancelada |
| Fechada | não | não | não |
| Cancelada | não | não | não |

**Vantagens:** não há `switch` nem enum duplicando os estados; um status novo é uma classe nova mais uma linha no converter. Nenhum objeto é criado a cada transição.

**Cuidados:** a API expõe o status como texto (`estado.getCodigo()` no `VendaResponse`), e consultas por status recebem a instância (`findByEstado(EstadoFechada.INSTANCIA)`).

**Observação:** se as regras de cada status forem poucas e simples, um `enum` em que cada constante implementa as transições já resolve. O State com classes compensa quando cada status ganha comportamento próprio.

---

### Strategy: cálculo de preço

**Problema:** o valor final da venda muda conforme o segmento do cliente (B2B ou B2C). Um `if/else` sobre o segmento cresce a cada regra nova.

**Solução:** uma interface comum e uma classe por forma de cálculo, trocáveis sem alterar o código que as usa.

```java
public interface CalculoPreco {
    double calcular(double valorBase);
}
```

```java
@Component("B2C")
public class CalculoPrecoB2C implements CalculoPreco {

    @Override
    public double calcular(double valorBase) {
        return valorBase;
    }
}
```

```java
@Component("B2B")
public class CalculoPrecoB2B implements CalculoPreco {

    @Override
    public double calcular(double valorBase) {
        return valorBase * 0.90;   // exemplo: 10% de desconto corporativo
    }
}
```

Para criar uma regra nova, basta uma nova classe `@Component` que implemente `CalculoPreco`, sem alterar as existentes.

---

### Factory: escolha da estratégia

**Problema:** decidir qual estratégia usar a partir do segmento da venda, sem `if/else` nem `new` espalhado.

**Solução:** o Spring injeta todas as implementações de `CalculoPreco` em um `Map`, indexado pelo nome do bean. A "fábrica" é um simples `get` nesse mapa.

```java
@Service
public class VendaService {

    private final Map<String, CalculoPreco> calculos;

    public VendaService(Map<String, CalculoPreco> calculos /* , demais dependências */) {
        this.calculos = calculos;
    }

    private double calcularValor(Cliente cliente, Plano plano) {
        CalculoPreco calculo = calculos.get(cliente.getSegmento().name());
        return calculo.calcular(plano.getValor());
    }
}
```

Aqui a injeção de dependências faz o papel do Factory Method: não é preciso `Class.forName` nem reflection manual, como nos exercícios.

---

### Fluxo completo: fechar uma venda

```java
@Transactional
public VendaResponse fechar(Long id) {
    Venda venda = vendaRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada"));

    if (estaExpirada(venda)) {           // Singleton (regras)
        throw new IllegalStateException("Venda expirada");
    }

    venda.fechar();                      // State (valida a transição)
    return VendaResponse.de(venda);
}
```

O `@Transactional` funciona via **Proxy** do Spring: o padrão é usado, mas não implementado à mão.

---

## Padrões opcionais

| Padrão | Quando usar |
|---|---|
| **Builder** | Se `Cliente` ou `Venda` tiverem muitos campos opcionais (por exemplo, com `@Builder` do Lombok). Para os DTOs, `record` já resolve. |
| **Decorator** | Se os adicionais do plano (segurança, backup, telefone) forem combináveis e somarem no preço. Com poucos adicionais, uma lista dentro do plano é mais simples. |

## Padrões fora do escopo

| Padrão | Motivo |
|---|---|
| Adapter | Serve para converter formato de sistema externo, e não há integrações. |
| Observer | Seria para disparar notificações e eventos, que não existem no escopo. |
| Facade | Pressupõe subsistemas separados para orquestrar. Aqui o `VendaService` já cumpre esse papel. |
| Memento | Histórico de status precisa sobreviver entre requisições, então vira tabela de auditoria no banco. |
| Bridge, Mediator, Command, Visitor, Iterator, Prototype, Flyweight, Composite | Sem problema concreto no escopo atual. |

## Ordem sugerida

1. CRUD de cliente, plano e venda, com validação e tratamento de erros.
2. Regras da venda (Singleton).
3. Status da venda (State).
4. Cálculo de preço (Strategy + Factory).
5. Testes de cada parte.

Cada padrão só entra quando o problema aparece: aplicar um padrão antes da hora costuma complicar mais do que ajudar.
