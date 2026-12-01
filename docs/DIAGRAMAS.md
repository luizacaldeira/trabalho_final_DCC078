# Diagramas da API de Vendas

Diagramas em [Mermaid](https://mermaid.js.org/) da aplicação e dos padrões de projeto usados. O GitHub renderiza os blocos `mermaid` direto nesta página; para editar, cole o código em <https://mermaid.live>.

| Padrão | Onde está | Diagramas |
|---|---|---|
| **Singleton** | `venda.regra.RegrasVenda` (bean único do Spring) e a `INSTANCIA` de cada estado | 1, 4 e 5 |
| **State** | `venda.status.EstadoVenda` e subclasses | 1, 2 e 3 |
| **Strategy** | `venda.preco.CalculoPreco`, `CalculoPrecoB2B`, `CalculoPrecoB2C` | 1 e 5 |
| **Factory** | `Map<String, CalculoPreco>` injetado no `VendaService` | 1 e 5 |
| **Proxy** (usado, não implementado à mão) | `@Transactional` no `VendaService` | 1 e 4 |

---

## 1. Diagrama de classes (visão geral)

Toda a aplicação, organizada em camadas `controller → service → repository`, com o estereótipo de cada padrão.

```mermaid
classDiagram
    direction TB

    %% ---------- Controllers ----------
    class ClienteController {
        <<RestController /clientes>>
        +criar(ClienteRequest) ClienteResponse
        +listar() List~ClienteResponse~
        +buscar(Long) ClienteResponse
        +atualizar(Long, ClienteRequest) ClienteResponse
        +remover(Long)
    }
    class PlanoController {
        <<RestController /planos>>
        +criar(PlanoRequest) PlanoResponse
        +listar() List~PlanoResponse~
        +buscar(Long) PlanoResponse
        +atualizar(Long, PlanoRequest) PlanoResponse
        +remover(Long)
    }
    class VendaController {
        <<RestController /vendas>>
        +criar(VendaRequest) VendaResponse
        +listar() List~VendaResponse~
        +buscar(Long) VendaResponse
        +negociar(Long) VendaResponse
        +fechar(Long) VendaResponse
        +cancelar(Long) VendaResponse
    }

    %% ---------- Services ----------
    class ClienteService {
        <<Service>>
        +criar(ClienteRequest) ClienteResponse
        +atualizar(Long, ClienteRequest) ClienteResponse
        -normalizarCpf(String) String
    }
    class PlanoService {
        <<Service>>
        +criar(PlanoRequest) PlanoResponse
        +atualizar(Long, PlanoRequest) PlanoResponse
    }
    class VendaService {
        <<Service · Proxy @Transactional>>
        -Map~String, CalculoPreco~ calculos
        -RegrasVenda regras
        +criar(VendaRequest) VendaResponse
        +negociar(Long) VendaResponse
        +fechar(Long) VendaResponse
        +cancelar(Long) VendaResponse
        +estaExpirada(Venda) boolean
        -calcularValor(Cliente, Plano) double
    }

    %% ---------- Singleton ----------
    class RegrasVenda {
        <<Singleton>>
        +int prazoExpiracaoDias
        +double descontoMaximoPercentual
        +double valorMinimo
    }

    %% ---------- Strategy ----------
    class CalculoPreco {
        <<interface · Strategy>>
        +calcular(double valorBase) double
    }
    class CalculoPrecoB2B {
        <<Component B2B>>
        +calcular(double valorBase) double
    }
    class CalculoPrecoB2C {
        <<Component B2C>>
        +calcular(double valorBase) double
    }

    %% ---------- Repositories ----------
    class ClienteRepository {
        <<JpaRepository>>
        +existsByCpf(String) boolean
        +existsByCpfAndIdNot(String, Long) boolean
    }
    class PlanoRepository {
        <<JpaRepository>>
    }
    class VendaRepository {
        <<JpaRepository>>
    }

    %% ---------- Entidades ----------
    class Cliente {
        <<Entity>>
        -Long id
        -String nome
        -String cpf
        -String email
        -Segmento segmento
    }
    class Segmento {
        <<enumeration>>
        B2B
        B2C
    }
    class Plano {
        <<Entity>>
        -Long id
        -String nome
        -int velocidadeMbps
        -double valor
    }
    class Venda {
        <<Entity · Context do State>>
        -Long id
        -double valor
        -LocalDateTime criadaEm
        -EstadoVenda estado
        +negociar()
        +fechar()
        +cancelar()
    }

    %% ---------- State ----------
    class EstadoVenda {
        <<abstract · State>>
        +negociar() EstadoVenda
        +fechar() EstadoVenda
        +cancelar() EstadoVenda
        +getCodigo() String
        #getNome() String
    }
    class EstadoAberta {
        +EstadoAberta INSTANCIA$
        +negociar() EstadoVenda
        +cancelar() EstadoVenda
    }
    class EstadoEmNegociacao {
        +EstadoEmNegociacao INSTANCIA$
        +fechar() EstadoVenda
        +cancelar() EstadoVenda
    }
    class EstadoFechada {
        +EstadoFechada INSTANCIA$
    }
    class EstadoCancelada {
        +EstadoCancelada INSTANCIA$
    }
    class EstadoVendaConverter {
        <<AttributeConverter>>
        +convertToDatabaseColumn(EstadoVenda) String
        +convertToEntityAttribute(String) EstadoVenda
    }

    %% ---------- Erros ----------
    class GlobalExceptionHandler {
        <<RestControllerAdvice>>
        400 validação
        404 RecursoNaoEncontradoException
        409 IllegalStateException
        409 DataIntegrityViolationException
    }

    %% ---------- Relações ----------
    ClienteController --> ClienteService
    PlanoController --> PlanoService
    VendaController --> VendaService

    ClienteService --> ClienteRepository
    PlanoService --> PlanoRepository
    VendaService --> VendaRepository
    VendaService --> ClienteRepository
    VendaService --> PlanoRepository

    VendaService --> RegrasVenda : regras (Singleton)
    VendaService o-- "2" CalculoPreco : Factory por segmento
    CalculoPreco <|.. CalculoPrecoB2B
    CalculoPreco <|.. CalculoPrecoB2C

    Venda --> "1" Cliente
    Venda --> "1" Plano
    Cliente --> Segmento
    Venda --> EstadoVenda : estado atual
    Venda ..> EstadoVendaConverter : @Convert

    EstadoVenda <|-- EstadoAberta
    EstadoVenda <|-- EstadoEmNegociacao
    EstadoVenda <|-- EstadoFechada
    EstadoVenda <|-- EstadoCancelada
    EstadoVendaConverter ..> EstadoVenda

    GlobalExceptionHandler ..> ClienteController : trata erros
    GlobalExceptionHandler ..> PlanoController : trata erros
    GlobalExceptionHandler ..> VendaController : trata erros
```

---

## 2. Diagrama de estados (State)

Máquina de estados da venda. O círculo preenchido é o início e o círculo com borda é o fim; cada seta é um método de `EstadoVenda`. Qualquer transição fora desta tabela lança `IllegalStateException` (409).

```mermaid
stateDiagram-v2
    direction LR

    state "Aberta" as Aberta
    state "Em negociação" as EmNegociacao
    state "Fechada" as Fechada
    state "Cancelada" as Cancelada

    [*] --> Aberta : POST /vendas
    Aberta --> EmNegociacao : negociar()
    Aberta --> Cancelada : cancelar()
    EmNegociacao --> Fechada : fechar()
    EmNegociacao --> Cancelada : cancelar()
    Fechada --> [*]
    Cancelada --> [*]

    note right of Aberta
        Toda transição exige que a venda
        esteja dentro do prazo de
        RegrasVenda.prazoExpiracaoDias
    end note

    note right of Fechada
        Estados terminais:
        nenhuma transição aceita
    end note
```

---

## 3. Diagrama de sequência: fechar uma venda (State)

O ator (o boneco) é quem usa a API. Mostra a entidade `Venda` (contexto) delegando a transição para o estado atual.

```mermaid
sequenceDiagram
    autonumber
    actor Vendedor
    participant C as VendaController
    participant S as VendaService
    participant R as VendaRepository
    participant V as Venda (contexto)
    participant E as EstadoEmNegociacao (State)

    Vendedor->>C: POST /vendas/{id}/fechar
    C->>S: fechar(id)
    S->>R: findById(id)
    R-->>S: venda (estado = EM_NEGOCIACAO)
    S->>S: estaExpirada(venda)
    S->>V: fechar()
    V->>E: fechar()
    E-->>V: EstadoFechada.INSTANCIA
    V->>V: estado = EstadoFechada
    S-->>C: VendaResponse
    C-->>Vendedor: 200 OK { "status": "FECHADA" }

    Note over V,E: Se o estado não aceitar fechar() (ex.: Aberta),<br/>EstadoVenda lança IllegalStateException → 409
```

---

## 4. Diagrama de sequência: transação e regras (Proxy + Singleton)

O mesmo fluxo visto pela infraestrutura: o `@Transactional` é aplicado por um Proxy do Spring, e o prazo vem do `RegrasVenda`, instância única carregada do `application.yml`.

```mermaid
sequenceDiagram
    autonumber
    actor Vendedor
    participant C as VendaController
    participant P as Proxy do Spring (@Transactional)
    participant S as VendaService
    participant G as RegrasVenda (Singleton)
    participant H as GlobalExceptionHandler

    Vendedor->>C: POST /vendas/{id}/fechar
    C->>P: fechar(id)
    P->>P: abre transação
    P->>S: fechar(id)
    S->>G: prazoExpiracaoDias()
    G-->>S: 7

    alt venda expirada ou transição inválida
        S--xP: IllegalStateException
        P->>P: rollback
        P--xC: IllegalStateException
        C->>H: exceção propagada
        H-->>Vendedor: 409 Conflict { "erro": "..." }
    else dentro do prazo e transição válida
        S-->>P: VendaResponse
        P->>P: commit (converter grava "FECHADA")
        P-->>C: VendaResponse
        C-->>Vendedor: 200 OK
    end
```

---

## 5. Diagrama de sequência: criar uma venda (Strategy + Factory + Singleton)

O `VendaService` escolhe a estratégia de preço pelo segmento do cliente (Factory pelo mapa de beans) e valida o desconto e o valor mínimo com o `RegrasVenda`.

```mermaid
sequenceDiagram
    autonumber
    actor Vendedor
    participant C as VendaController
    participant S as VendaService
    participant G as RegrasVenda (Singleton)
    participant M as Mapa de beans (Factory)
    participant B as CalculoPrecoB2B (Strategy)
    participant R as VendaRepository

    Vendedor->>C: POST /vendas { clienteId, planoId, descontoPercentual }
    C->>S: criar(request)
    S->>G: descontoMaximoPercentual()
    G-->>S: 15.0
    S->>S: busca cliente e plano (404 se não existir)
    S->>M: get(cliente.getSegmento().name())
    M-->>S: CalculoPrecoB2B (bean "B2B")
    S->>B: calcular(plano.getValor())
    B-->>S: valorBase × 0,90
    S->>S: aplica descontoPercentual
    S->>G: valorMinimo()
    G-->>S: 50.0

    alt desconto acima do máximo ou valor abaixo do mínimo
        S--xC: IllegalStateException
        C-->>Vendedor: 409 Conflict
    else valores válidos
        S->>R: save(new Venda(cliente, plano, valor))
        Note right of R: a venda nasce em<br/>EstadoAberta.INSTANCIA
        R-->>S: venda
        S-->>C: VendaResponse
        C-->>Vendedor: 201 Created
    end
```
