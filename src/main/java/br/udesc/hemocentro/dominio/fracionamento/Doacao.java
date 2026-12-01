package br.udesc.hemocentro.dominio.fracionamento;

import br.udesc.hemocentro.dominio.Doador;
import br.udesc.hemocentro.dominio.Profissional;
import br.udesc.hemocentro.dominio.RegraNegocioException;
import br.udesc.hemocentro.dominio.ResultadoExame;
import br.udesc.hemocentro.dominio.ResultadoSorologia;
import br.udesc.hemocentro.dominio.SituacaoBolsa;
import br.udesc.hemocentro.dominio.TipoExame;
import br.udesc.hemocentro.dominio.bolsa.Bolsa;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Doacao {

    private final LocalDateTime dataHora;
    private final int volumeMl;
    private final Doador doador;
    private final Map<TipoExame, ResultadoExame> exames = new EnumMap<>(TipoExame.class);
    private final List<Bolsa> bolsas = new ArrayList<>();

    public Doacao(LocalDateTime dataHora, int volumeMl, Doador doador) {
        if (dataHora == null || doador == null || volumeMl <= 0) {
            throw new RegraNegocioException("Dados inválidos para criação da doação.");
        }
        this.dataHora = dataHora;
        this.volumeMl = volumeMl;
        this.doador = doador;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public Doador getDoador() {
        return doador;
    }

    public void registrarResultado(ResultadoExame resultado) {
        if (resultado == null) {
            throw new RegraNegocioException("Resultado de exame não pode ser nulo.");
        }
        Profissional liberadoPor = resultado.liberadoPor();
        if (liberadoPor == null || !liberadoPor.podeLiberarExame()) {
            throw new RegraNegocioException("Apenas biomédico ou técnico de laboratório pode liberar exame.");
        }
        exames.put(resultado.tipo(), resultado);
    }

    public boolean possuiReagente() {
        for (ResultadoExame exame : exames.values()) {
            if (exame.resultado() == ResultadoSorologia.REAGENTE) {
                return true;
            }
        }
        return false;
    }

    public boolean examesCompletosENegativos() {
        if (exames.size() < TipoExame.values().length) {
            return false;
        }
        for (TipoExame tipo : TipoExame.values()) {
            ResultadoExame exame = exames.get(tipo);
            if (exame == null || exame.resultado() != ResultadoSorologia.NAO_REAGENTE) {
                return false;
            }
        }
        return true;
    }

    public void processarResultados() {
        ResultadoExame primeiroReagente = buscarPrimeiroReagente();
        if (primeiroReagente != null) {
            String motivo = "Sorologia reagente (" + primeiroReagente.tipo() + ")";
            for (Bolsa bolsa : bolsas) {
                if (bolsa.getSituacao() != SituacaoBolsa.DESCARTADA && bolsa.getSituacao() != SituacaoBolsa.ENVIADA) {
                    bolsa.descartar(motivo);
                }
            }
            doador.bloquear(motivo);
            return;
        }

        if (examesCompletosENegativos()) {
            for (Bolsa bolsa : bolsas) {
                if (bolsa.getSituacao() == SituacaoBolsa.QUARENTENA) {
                    bolsa.liberar();
                }
            }
        }
    }

    public List<Bolsa> fracionar(List<FabricaHemocomponente> fabricas, LocalDate data) {
        if (fabricas == null || data == null) {
            throw new RegraNegocioException("Fábricas e data de fracionamento são obrigatórias.");
        }
        List<Bolsa> criadas = new ArrayList<>();
        for (FabricaHemocomponente fabrica : fabricas) {
            if (fabrica == null) {
                throw new RegraNegocioException("Fábrica de hemocomponente não pode ser nula.");
            }
            Bolsa bolsa = fabrica.criarBolsa(this, data);
            bolsas.add(bolsa);
            criadas.add(bolsa);
        }
        return Collections.unmodifiableList(criadas);
    }

    public List<Bolsa> getBolsas() {
        return Collections.unmodifiableList(bolsas);
    }

    private ResultadoExame buscarPrimeiroReagente() {
        for (ResultadoExame exame : exames.values()) {
            if (exame.resultado() == ResultadoSorologia.REAGENTE) {
                return exame;
            }
        }
        return null;
    }
}
