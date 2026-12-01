# Diagrama da API de Vendas

Diagrama de classes em [Mermaid](https://mermaid.js.org/) com a visão geral da aplicação e os padrões de projeto usados. O GitHub renderiza o bloco `mermaid` direto nesta página; para editar, cole o código em <https://mermaid.live>.

| Padrão | Onde está |
|---|---|
| **Singleton** | `venda.regra.RegrasVenda` (bean único do Spring) e a `INSTANCIA` de cada estado |
| **State** | `venda.status.EstadoVenda` e subclasses |
| **Strategy** | `venda.preco.CalculoPreco`, `CalculoPrecoB2B`, `CalculoPrecoB2C` |
| **Factory** | `Map<String, CalculoPreco>` injetado no `VendaService` |
| **Proxy** (usado, não implementado à mão) | `@Transactional` no `VendaService` |

## Visão geral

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
