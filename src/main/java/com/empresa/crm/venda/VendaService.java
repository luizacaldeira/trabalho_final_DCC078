package com.empresa.crm.venda;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.empresa.crm.cliente.Cliente;
import com.empresa.crm.cliente.ClienteRepository;
import com.empresa.crm.comum.RecursoNaoEncontradoException;
import com.empresa.crm.plano.Plano;
import com.empresa.crm.plano.PlanoRepository;
import com.empresa.crm.venda.dto.VendaRequest;
import com.empresa.crm.venda.dto.VendaResponse;
import com.empresa.crm.venda.preco.CalculoPreco;
import com.empresa.crm.venda.regra.RegrasVenda;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ClienteRepository clienteRepository;
    private final PlanoRepository planoRepository;
    private final Map<String, CalculoPreco> calculos;
    private final RegrasVenda regras;

    public VendaService(VendaRepository vendaRepository,
                        ClienteRepository clienteRepository,
                        PlanoRepository planoRepository,
                        Map<String, CalculoPreco> calculos,
                        RegrasVenda regras) {
        this.vendaRepository = vendaRepository;
        this.clienteRepository = clienteRepository;
        this.planoRepository = planoRepository;
        this.calculos = calculos;
        this.regras = regras;
    }

    @Transactional
    public VendaResponse criar(VendaRequest request) {
        double desconto = request.descontoPercentual() == null ? 0.0 : request.descontoPercentual();
        if (desconto > regras.descontoMaximoPercentual()) {
            throw new IllegalStateException(
                    "Desconto de " + desconto + "% acima do máximo de " + regras.descontoMaximoPercentual() + "%");
        }

        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
        Plano plano = planoRepository.findById(request.planoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano não encontrado"));

        double valor = calcularValor(cliente, plano) * (1 - desconto / 100);
        if (valor < regras.valorMinimo()) {
            throw new IllegalStateException(
                    "Valor da venda (" + valor + ") abaixo do mínimo de " + regras.valorMinimo());
        }

        return VendaResponse.de(vendaRepository.save(new Venda(cliente, plano, valor)));
    }

    @Transactional(readOnly = true)
    public List<VendaResponse> listar() {
        return vendaRepository.findAll().stream()
                .map(VendaResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public VendaResponse buscar(Long id) {
        return VendaResponse.de(buscarEntidade(id));
    }

    @Transactional
    public VendaResponse negociar(Long id) {
        return transicionar(id, Venda::negociar);
    }

    @Transactional
    public VendaResponse fechar(Long id) {
        return transicionar(id, Venda::fechar);
    }

    @Transactional
    public VendaResponse cancelar(Long id) {
        return transicionar(id, Venda::cancelar);
    }

    public boolean estaExpirada(Venda venda) {
        LocalDateTime limite = venda.getCriadaEm().plusDays(regras.prazoExpiracaoDias());
        return LocalDateTime.now().isAfter(limite);
    }

    private VendaResponse transicionar(Long id, Consumer<Venda> transicao) {
        Venda venda = buscarEntidade(id);
        if (estaExpirada(venda)) {
            throw new IllegalStateException("Venda expirada");
        }
        transicao.accept(venda);
        return VendaResponse.de(venda);
    }

    private double calcularValor(Cliente cliente, Plano plano) {
        CalculoPreco calculo = calculos.get(cliente.getSegmento().name());
        if (calculo == null) {
            throw new IllegalStateException("Sem cálculo de preço para o segmento " + cliente.getSegmento());
        }
        return calculo.calcular(plano.getValor());
    }

    private Venda buscarEntidade(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Venda não encontrada"));
    }
}
