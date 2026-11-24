package br.edu.cs.poo.ac.seguro.entidades;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

import java.io.Serial;
import java.io.Serializable;



@AllArgsConstructor
@Getter @Setter
public class Veiculo implements Registro {

    private String placa;
    private int ano;
    private CategoriaVeiculo categoria;
    private Segurado propietario;

    @Override
    public String getIdUnico(){
        return placa;
    }

}
