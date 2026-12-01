package br.udesc.hemocentro.dominio.estoque;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.Unidade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AlertaUnidade implements EstoqueObserver {

    private final List<String> alertas = new ArrayList<>();

    @Override
    public void estoqueCritico(Unidade unidade, Componente componente, TipoSanguineo tipo, int quantidade) {
        String mensagem = String.format(
                "Estoque crítico na unidade %s (%d): %s %s com %d unidade(s).",
                unidade.nome(),
                unidade.codigo(),
                componente,
                tipo,
                quantidade
        );
        alertas.add(mensagem);
    }

    public List<String> getAlertas() {
        return Collections.unmodifiableList(alertas);
    }
}
