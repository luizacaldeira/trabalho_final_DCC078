package com.empresa.crm.venda;

import java.time.LocalDateTime;

import com.empresa.crm.cliente.Cliente;
import com.empresa.crm.plano.Plano;
import com.empresa.crm.venda.status.EstadoAberta;
import com.empresa.crm.venda.status.EstadoVenda;
import com.empresa.crm.venda.status.EstadoVendaConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private Plano plano;

    /** Valor final, já calculado pela estratégia de preço do segmento do cliente. */
    @Column(nullable = false)
    private double valor;

    /** Estado atual (padrão State), gravado como código na coluna status. */
    @Convert(converter = EstadoVendaConverter.class)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoVenda estado = EstadoAberta.INSTANCIA;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadaEm;

    protected Venda() {
        // exigido pelo JPA
    }

    public Venda(Cliente cliente, Plano plano, double valor) {
        this.cliente = cliente;
        this.plano = plano;
        this.valor = valor;
        this.criadaEm = LocalDateTime.now();
    }

    public void negociar() {
        this.estado = this.estado.negociar();
    }

    public void fechar() {
        this.estado = this.estado.fechar();
    }

    public void cancelar() {
        this.estado = this.estado.cancelar();
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Plano getPlano() {
        return plano;
    }

    public double getValor() {
        return valor;
    }

    public EstadoVenda getEstado() {
        return estado;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
