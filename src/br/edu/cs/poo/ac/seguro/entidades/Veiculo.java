package br.edu.cs.poo.ac.seguro.entidades;
import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Getter @Setter
public class Veiculo implements Registro {

    private static final long serialVersionUID = 1L;

    private String placa;
    private int ano;
    // 1a melhoria: um unico atributo do supertipo Segurado (SeguradoEmpresa ou SeguradoPessoa)
    private Segurado proprietario;
    private CategoriaVeiculo categoria;

    @Override
    public String getIdUnico(){
        return placa;
    }

}
