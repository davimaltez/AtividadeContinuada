package br.edu.cs.poo.ac.seguro.daos;
import br.edu.cs.poo.ac.seguro.entidades.SeguradoEmpresa;


//Relação de Herança, onde SeguradoEmpresa DAO depende de DAOGenerico
public class SeguradoEmpresaDAO extends DAOGenerico {

    @Override
    public Class getClasseEntidade(){
        return SeguradoEmpresa.class;
    }
}
