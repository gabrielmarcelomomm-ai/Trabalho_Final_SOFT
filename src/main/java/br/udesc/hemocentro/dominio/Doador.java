package br.udesc.hemocentro.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Doador {

    public static final int IDADE_MINIMA = 16;
    public static final int IDADE_MAXIMA = 69;
    public static final int IDADE_MAXIMA_PRIMEIRA_DOACAO = 60;
    public static final int MAIORIDADE = 18;
    public static final double PESO_MINIMO_KG = 50.0;
    public static final int INTERVALO_DIAS_HOMEM = 60;
    public static final int INTERVALO_DIAS_MULHER = 90;
    public static final int MAX_DOACOES_ANO_HOMEM = 4;
    public static final int MAX_DOACOES_ANO_MULHER = 3;
    public static final int DIAS_JANELA_ANUAL = 365;

    private final Pessoa pessoa;
    private final TipoSanguineo tipo;
    private final boolean autorizacaoResponsavel;
    private boolean bloqueado;
    private String motivoBloqueio;

    public Doador(Pessoa pessoa, TipoSanguineo tipo, boolean autorizacaoResponsavel) {
        if (pessoa == null || tipo == null) {
            throw new RegraNegocioException("Pessoa e tipo sanguíneo são obrigatórios para Doador.");
        }
        this.pessoa = pessoa;
        this.tipo = tipo;
        this.autorizacaoResponsavel = autorizacaoResponsavel;
    }

    public ResultadoElegibilidade verificarElegibilidade(
            LocalDate hoje,
            List<LocalDate> doacoesAnteriores,
            double pesoKg
    ) {
        if (hoje == null) {
            throw new RegraNegocioException("Data de referência é obrigatória.");
        }
        List<LocalDate> historico = doacoesAnteriores != null ? doacoesAnteriores : List.of();

        if (bloqueado) {
            return new ResultadoElegibilidade(false, motivoBloqueio != null ? motivoBloqueio : "Doador bloqueado.");
        }

        int idade = pessoa.idade(hoje);
        if (idade < IDADE_MINIMA || idade > IDADE_MAXIMA) {
            return new ResultadoElegibilidade(false, "Idade fora da faixa permitida (16 a 69 anos).");
        }

        if (idade < MAIORIDADE && !autorizacaoResponsavel) {
            return new ResultadoElegibilidade(false, "Menor de 18 anos sem autorização do responsável.");
        }

        if (historico.isEmpty() && idade > IDADE_MAXIMA_PRIMEIRA_DOACAO) {
            return new ResultadoElegibilidade(false, "Primeira doação permitida apenas até os 60 anos.");
        }

        if (pesoKg < PESO_MINIMO_KG) {
            return new ResultadoElegibilidade(false, "Peso abaixo do mínimo de 50,0 kg.");
        }

        Sexo sexo = pessoa.getSexo();
        int intervaloMinimo = sexo == Sexo.M ? INTERVALO_DIAS_HOMEM : INTERVALO_DIAS_MULHER;
        int maxDoacoesAno = sexo == Sexo.M ? MAX_DOACOES_ANO_HOMEM : MAX_DOACOES_ANO_MULHER;

        LocalDate limiteJanela = hoje.minusDays(DIAS_JANELA_ANUAL);
        int doacoesNoUltimoAno = 0;

        for (LocalDate dataDoacao : historico) {
            long diasDesde = ChronoUnit.DAYS.between(dataDoacao, hoje);
            if (diasDesde < intervaloMinimo) {
                return new ResultadoElegibilidade(false, "Intervalo mínimo desde a última doação não atingido.");
            }
            if (dataDoacao.isAfter(limiteJanela)) {
                doacoesNoUltimoAno++;
            }
        }

        if (doacoesNoUltimoAno >= maxDoacoesAno) {
            return new ResultadoElegibilidade(false, "Limite máximo de doações no último ano atingido.");
        }

        return new ResultadoElegibilidade(true, null);
    }

    public void bloquear(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("Motivo de bloqueio é obrigatório.");
        }
        this.bloqueado = true;
        this.motivoBloqueio = motivo;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public TipoSanguineo getTipo() {
        return tipo;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public boolean isAutorizacaoResponsavel() {
        return autorizacaoResponsavel;
    }
}
