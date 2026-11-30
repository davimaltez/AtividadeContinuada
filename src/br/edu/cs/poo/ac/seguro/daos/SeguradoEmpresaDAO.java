package br.edu.cs.poo.ac.seguro.daos;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;


//Relação de Herança, onde SeguradoEmpresa DAO depende de DAOGenerico
public class SeguradoEmpresaDAO extends SeguradoDAO {

    @Override
    public Class getClasseEntidade(){
        return SeguradoEmpresa.class;
    }

    @Override
    public SeguradoEmpresa buscar(String numero){
        return (SeguradoEmpresa) super.buscar(numero);
    }
}
