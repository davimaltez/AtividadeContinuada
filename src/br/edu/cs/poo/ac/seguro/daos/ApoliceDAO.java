package br.edu.cs.poo.ac.seguro.daos;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;

//Relação de Herança, e ApoliDAO depende de DAOGenerico
public class ApoliceDAO extends DAOGenerico  {

    @Override
    public Class getClasseEntidade(){
        return Apolice.class;
    }


}
