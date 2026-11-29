package com.empresa.crm.plano;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private int velocidadeMbps;

    /** Preço base do plano, antes da estratégia de preço do segmento. */
    @Column(nullable = false)
    private double valor;

    protected Plano() {
        // exigido pelo JPA
    }

    public Plano(String nome, int velocidadeMbps, double valor) {
        this.nome = nome;
        this.velocidadeMbps = velocidadeMbps;
        this.valor = valor;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getVelocidadeMbps() {
        return velocidadeMbps;
    }

    public void setVelocidadeMbps(int velocidadeMbps) {
        this.velocidadeMbps = velocidadeMbps;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }
}
