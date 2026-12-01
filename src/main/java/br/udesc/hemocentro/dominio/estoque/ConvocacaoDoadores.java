package br.udesc.hemocentro.dominio.estoque;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.Doador;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.Unidade;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ConvocacaoDoadores implements EstoqueObserver {

    private final List<Doador> cadastro;
    private final List<Doador> convocados = new ArrayList<>();

    public ConvocacaoDoadores(List<Doador> cadastro) {
        this.cadastro = cadastro != null ? new ArrayList<>(cadastro) : new ArrayList<>();
    }

    @Override
    public void estoqueCritico(Unidade unidade, Componente componente, TipoSanguineo tipo, int quantidade) {
        for (Doador doador : cadastro) {
            if (!doador.isBloqueado()
                    && Objects.equals(doador.getTipo(), tipo)
                    && !convocados.contains(doador)) {
                convocados.add(doador);
            }
        }
    }

    public List<Doador> getConvocados() {
        return Collections.unmodifiableList(convocados);
    }
}
