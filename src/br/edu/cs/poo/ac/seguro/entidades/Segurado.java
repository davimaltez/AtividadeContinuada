package br.edu.cs.poo.ac.seguro.entidades;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;


public abstract class Segurado implements Registro{

    private static final long serialVersionUID = 1L;

	private String nome;
	private Endereco endereco;
	private LocalDate dataCriacao;
	private BigDecimal bonus;
	
	public abstract boolean isEmpresa();

	public Segurado(String nome, Endereco endereco, LocalDate dataCriacao, BigDecimal bonus) {
		this.nome = nome;
		this.endereco = endereco;
		this.dataCriacao = dataCriacao;
		this.bonus = bonus;
	}
	
	
	public int getIdade() {
		LocalDate atual = LocalDate.now();
		Period idade = Period.between(dataCriacao, atual);
		return idade.getYears();
	}
	
	public void creditarBonus(BigDecimal valor) {
		bonus = bonus.add(valor);
	}
	
	public void debitarBonus(BigDecimal valor) {
		bonus = bonus.subtract(valor);
	}


	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public Endereco getEndereco() {
		return endereco;
	}
	
	public void setEndereco(Endereco endereco) {
		this.endereco = endereco;
	}
	
	public BigDecimal getBonus() {
		return bonus;
	}

	protected LocalDate getDataCriacao() {
		return dataCriacao;
	}

	protected void setDataCriacao(LocalDate dataCriacao) {
		this.dataCriacao = dataCriacao;
	}
	
}
