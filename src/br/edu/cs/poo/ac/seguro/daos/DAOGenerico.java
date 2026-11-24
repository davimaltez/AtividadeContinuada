package br.edu.cs.poo.ac.seguro.daos;

import br.edu.cesarschool.next.oo.persistenciaobjetos.CadastroObjetos;
import br.edu.cs.poo.ac.seguro.entidades.Registro;

import java.io.Serializable;

public abstract class DAOGenerico {

    //Relação de Associação, onde DAOGenerico depende de CadastroObjetos
    private CadastroObjetos cadastro;

    public abstract Class getClasseEntidade();

    public DAOGenerico() {
        cadastro = new CadastroObjetos(getClasseEntidade());
    }

    public Registro[] buscarTodos() {

        Serializable[] objetos = cadastro.buscarTodos();

        Registro[] registros = new Registro[objetos.length];

        for (int i = 0; i < objetos.length; i++) {
            registros[i] = (Registro) objetos[i];
        }

        return registros;
    }

    public Registro buscar(String id){
        return (Registro)cadastro.buscar(id);
    };

    public boolean incluir(Registro registro){

        if(buscar(registro.getIdUnico()) != null){
            return false;
        }
        else{
            cadastro.incluir(registro, registro.getIdUnico());
            return true;
        }
    }

    public boolean alterar(Registro registro){

        if(buscar(registro.getIdUnico()) == null){
            return false;
        }

        else{
            cadastro.alterar(registro, registro.getIdUnico());
            return true;
        }
    }

    public boolean excluir(Registro registro) {

        if(buscar(registro.getIdUnico()) == null) {
            return false;
        }
        else{
            cadastro.excluir(registro.getIdUnico());
            return true;
        }
    }


}
