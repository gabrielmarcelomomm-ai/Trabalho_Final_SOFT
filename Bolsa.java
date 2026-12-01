package br.udesc.hemocentro.dominio.bolsa;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.RegraNegocioException;
import br.udesc.hemocentro.dominio.SituacaoBolsa;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.fracionamento.Doacao;
import java.time.LocalDate;

public class Bolsa {

    public static final String MOTIVO_OBRIGATORIO = "Motivo de descarte é obrigatório.";

    private final Doacao origem;
    private final Componente componente;
    private final int volumeMl;
    private final LocalDate dataProducao;
    private final LocalDate dataValidade;
    private SituacaoBolsa situacao;
    private String motivoDescarte;

    public Bolsa(Doacao origem, Componente componente, int volumeMl, LocalDate dataProducao) {
        if (origem == null || componente == null || dataProducao == null || volumeMl <= 0) {
            throw new RegraNegocioException("Parâmetros inválidos para criação da bolsa.");
        }
        this.origem = origem;
        this.componente = componente;
        this.volumeMl = volumeMl;
        this.dataProducao = dataProducao;
        this.dataValidade = dataProducao.plusDays(componente.validadeDias());
        this.situacao = SituacaoBolsa.QUARENTENA;
    }

    public void liberar() {
        if (situacao != SituacaoBolsa.QUARENTENA) {
            throw new RegraNegocioException("Apenas bolsas em QUARENTENA podem ser liberadas.");
        }
        if (!origem.examesCompletosENegativos()) {
            throw new RegraNegocioException("Bolsa só pode ser liberada com os 6 exames completos e não reagentes.");
        }
        this.situacao = SituacaoBolsa.LIBERADA;
    }

    public void descartar(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException(MOTIVO_OBRIGATORIO);
        }
        if (situacao != SituacaoBolsa.QUARENTENA
                && situacao != SituacaoBolsa.LIBERADA
                && situacao != SituacaoBolsa.VENCIDA) {
            throw new RegraNegocioException("Bolsa não pode ser descartada na situação atual: " + situacao);
        }
        this.motivoDescarte = motivo;
        this.situacao = SituacaoBolsa.DESCARTADA;
    }

    public void enviar(Componente pedido, TipoSanguineo receptor, LocalDate hoje) {
        if (hoje == null || pedido == null || receptor == null) {
            throw new RegraNegocioException("Dados de envio são obrigatórios.");
        }
        verificarValidade(hoje);
        if (situacao != SituacaoBolsa.LIBERADA) {
            throw new RegraNegocioException("Apenas bolsas LIBERADAS podem ser enviadas.");
        }
        if (pedido != componente) {
            throw new RegraNegocioException("Componente da bolsa difere do componente solicitado.");
        }
        if (!componente.regra().compativel(getTipo(), receptor)) {
            throw new RegraNegocioException("Tipo sanguíneo incompatível com o receptor.");
        }
        this.situacao = SituacaoBolsa.ENVIADA;
    }

    public void verificarValidade(LocalDate hoje) {
        if (hoje == null) {
            throw new RegraNegocioException("Data de referência é obrigatória para verificar validade.");
        }
        if ((situacao == SituacaoBolsa.QUARENTENA || situacao == SituacaoBolsa.LIBERADA)
                && hoje.isAfter(dataValidade)) {
            this.situacao = SituacaoBolsa.VENCIDA;
        }
    }

    public TipoSanguineo getTipo() {
        return origem.getDoador().getTipo();
    }

    public SituacaoBolsa getSituacao() {
        return situacao;
    }

    public Componente getComponente() {
        return componente;
    }

    public int getVolumeMl() {
        return volumeMl;
    }

    public LocalDate getDataProducao() {
        return dataProducao;
    }

    public LocalDate getDataValidade() {
        return dataValidade;
    }

    public String getMotivoDescarte() {
        return motivoDescarte;
    }
}
