package br.udesc.hemocentro.dominio;

import br.udesc.hemocentro.dominio.fracionamento.Doacao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Triagem {

    public static final double HEMOGLOBINA_MINIMA_HOMEM = 13.0;
    public static final double HEMOGLOBINA_MINIMA_MULHER = 12.5;

    private final Doador doador;
    private final Profissional profissional;
    private final LocalDateTime dataHora;
    private final double pesoKg;
    private final double hemoglobina;
    private ResultadoTriagem resultado;
    private String motivoInaptidao;
    private boolean doacaoGerada;

    public Triagem(
            Doador doador,
            Profissional profissional,
            LocalDateTime dataHora,
            double pesoKg,
            double hemoglobina
    ) {
        if (doador == null || profissional == null || dataHora == null) {
            throw new RegraNegocioException("Doador, profissional e data/hora são obrigatórios na triagem.");
        }
        this.doador = doador;
        this.profissional = profissional;
        this.dataHora = dataHora;
        this.pesoKg = pesoKg;
        this.hemoglobina = hemoglobina;
    }

    public ResultadoTriagem avaliar(List<LocalDate> doacoesAnteriores) {
        ResultadoElegibilidade elegibilidade = doador.verificarElegibilidade(
                dataHora.toLocalDate(),
                doacoesAnteriores,
                pesoKg
        );
        if (!elegibilidade.apto()) {
            this.resultado = ResultadoTriagem.INAPTO;
            this.motivoInaptidao = elegibilidade.motivo();
            return this.resultado;
        }

        double minimoHb = doador.getPessoa().getSexo() == Sexo.M
                ? HEMOGLOBINA_MINIMA_HOMEM
                : HEMOGLOBINA_MINIMA_MULHER;

        if (hemoglobina < minimoHb) {
            this.resultado = ResultadoTriagem.INAPTO;
            this.motivoInaptidao = "Hemoglobina abaixo do mínimo exigido.";
            return this.resultado;
        }

        this.resultado = ResultadoTriagem.APTO;
        this.motivoInaptidao = null;
        return this.resultado;
    }

    public Doacao gerarDoacao(LocalDateTime dataHoraDoacao, int volumeMl) {
        if (resultado != ResultadoTriagem.APTO) {
            throw new RegraNegocioException("Só é possível gerar doação a partir de triagem APTA.");
        }
        if (doacaoGerada) {
            throw new RegraNegocioException("Esta triagem já gerou uma doação.");
        }
        this.doacaoGerada = true;
        return new Doacao(dataHoraDoacao, volumeMl, doador);
    }

    public ResultadoTriagem getResultado() {
        return resultado;
    }

    public String getMotivoInaptidao() {
        return motivoInaptidao;
    }

    public Doador getDoador() {
        return doador;
    }

    public Profissional getProfissional() {
        return profissional;
    }
}
