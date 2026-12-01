package br.udesc.hemocentro.dominio.estoque;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.RegraNegocioException;
import br.udesc.hemocentro.dominio.SituacaoBolsa;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.Unidade;
import br.udesc.hemocentro.dominio.bolsa.Bolsa;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Estoque {

    private record ChaveEstoque(Componente componente, TipoSanguineo tipo) { }

    private final Unidade unidade;
    private final Map<ChaveEstoque, Integer> minimos = new HashMap<>();
    private final List<EstoqueObserver> observers = new ArrayList<>();
    private final List<Bolsa> bolsasDisponiveis = new ArrayList<>();

    public Estoque(Unidade unidade) {
        if (unidade == null) {
            throw new RegraNegocioException("Unidade do estoque é obrigatória.");
        }
        this.unidade = unidade;
    }

    public void definirMinimo(Componente componente, TipoSanguineo tipo, int minimo) {
        if (componente == null || tipo == null || minimo < 0) {
            throw new RegraNegocioException("Parâmetros inválidos para definir estoque mínimo.");
        }
        minimos.put(new ChaveEstoque(componente, tipo), minimo);
    }

    public void adicionarObserver(EstoqueObserver o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    public void removerObserver(EstoqueObserver o) {
        observers.remove(o);
    }

    public void entrada(Bolsa b) {
        if (b == null) {
            throw new RegraNegocioException("Bolsa não pode ser nula na entrada do estoque.");
        }
        if (b.getSituacao() != SituacaoBolsa.LIBERADA) {
            throw new RegraNegocioException("Apenas bolsas LIBERADAS podem dar entrada no estoque.");
        }
        if (!bolsasDisponiveis.contains(b)) {
            bolsasDisponiveis.add(b);
        }
    }

    public void saida(Bolsa b) {
        if (b == null || !bolsasDisponiveis.remove(b)) {
            throw new RegraNegocioException("Bolsa não encontrada no estoque para saída.");
        }
        Componente componente = b.getComponente();
        TipoSanguineo tipo = b.getTipo();
        int atual = quantidade(componente, tipo);

        Integer minimo = minimos.get(new ChaveEstoque(componente, tipo));
        if (minimo != null && atual < minimo) {
            for (EstoqueObserver observer : new ArrayList<>(observers)) {
                observer.estoqueCritico(unidade, componente, tipo, atual);
            }
        }
    }

    public int quantidade(Componente componente, TipoSanguineo tipo) {
        if (componente == null || tipo == null) {
            return 0;
        }
        int total = 0;
        for (Bolsa bolsa : bolsasDisponiveis) {
            if (bolsa.getSituacao() == SituacaoBolsa.LIBERADA
                    && bolsa.getComponente() == componente
                    && Objects.equals(bolsa.getTipo(), tipo)) {
                total++;
            }
        }
        return total;
    }

    public Unidade getUnidade() {
        return unidade;
    }
}
