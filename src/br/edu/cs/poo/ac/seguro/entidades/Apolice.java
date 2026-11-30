package br.edu.cs.poo.ac.seguro.entidades;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;


@AllArgsConstructor
@Setter
@Getter
public class Apolice implements Registro {

    private static final long serialVersionUID = 1L;
    private String numero;
    private Veiculo veiculo;
    private BigDecimal valorFranquia;
    private BigDecimal valorPremio;
    private BigDecimal valorMaximoSegurado;
    // Usado pelo SinistroMediator: a apolice vale por 1 ano a partir desta data
    private LocalDate dataInicioVigencia;

    @Override
    public String getIdUnico(){
        return numero;
    }
}
