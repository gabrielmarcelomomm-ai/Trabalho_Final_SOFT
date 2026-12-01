package br.udesc.hemocentro.dominio.estoque;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.Unidade;

public interface EstoqueObserver {

    void estoqueCritico(Unidade unidade, Componente componente, TipoSanguineo tipo, int quantidade);
}
