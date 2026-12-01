package br.udesc.hemocentro.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.hemocentro.dominio.fracionamento.Doacao;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TriagemTest {

    private static final LocalDateTime DATA_HORA_TRIAGEM = LocalDateTime.of(2026, 12, 2, 9, 0);

    private Profissional criarEnfermeiro() {
        Pessoa p = new Pessoa("55544433322", "Mariana", LocalDate.of(1992, 5, 10), Sexo.F);
        return new Profissional(p, "COREN-12345", Funcao.ENFERMEIRO);
    }

    private Doador criarDoador(Sexo sexo) {
        Pessoa p = new Pessoa("99988877711", "Doador Triagem", LocalDate.of(1996, 4, 20), sexo);
        return new Doador(p, new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO), false);
    }

    @Test
    void doadorElegivelMulherComHemoglobina12Ponto5FicaAptoEGeraDoacao() {
        Doador mulher = criarDoador(Sexo.F);
        Triagem triagem = new Triagem(
                mulher,
                criarEnfermeiro(),
                DATA_HORA_TRIAGEM,
                60.0,
                Triagem.HEMOGLOBINA_MINIMA_MULHER
        );
        assertNull(triagem.getResultado());

        ResultadoTriagem resultado = triagem.avaliar(List.of());
        assertEquals(ResultadoTriagem.APTO, resultado);
        assertNull(triagem.getMotivoInaptidao());

        Doacao doacao = triagem.gerarDoacao(DATA_HORA_TRIAGEM.plusMinutes(15), 450);
        assertNotNull(doacao);
        assertEquals(mulher, doacao.getDoador());
    }

    @Test
    void hemoglobinaAbaixoDoMinimoParaMulherEHomemFicaInaptoComMotivo() {
        Triagem triagemMulher = new Triagem(
                criarDoador(Sexo.F),
                criarEnfermeiro(),
                DATA_HORA_TRIAGEM,
                60.0,
                Triagem.HEMOGLOBINA_MINIMA_MULHER - 0.1
        );
        assertEquals(ResultadoTriagem.INAPTO, triagemMulher.avaliar(List.of()));
        assertEquals("Hemoglobina abaixo do mínimo exigido.", triagemMulher.getMotivoInaptidao());

        Triagem triagemHomem = new Triagem(
                criarDoador(Sexo.M),
                criarEnfermeiro(),
                DATA_HORA_TRIAGEM,
                75.0,
                Triagem.HEMOGLOBINA_MINIMA_HOMEM - 0.1
        );
        assertEquals(ResultadoTriagem.INAPTO, triagemHomem.avaliar(List.of()));
        assertEquals("Hemoglobina abaixo do mínimo exigido.", triagemHomem.getMotivoInaptidao());
    }

    @Test
    void doadorInelegivelPorPesoFicaInaptoComMotivoDaElegibilidade() {
        Triagem triagem = new Triagem(
                criarDoador(Sexo.F),
                criarEnfermeiro(),
                DATA_HORA_TRIAGEM,
                45.0,
                14.0
        );

        ResultadoTriagem resultado = triagem.avaliar(List.of());

        assertEquals(ResultadoTriagem.INAPTO, resultado);
        assertEquals("Peso abaixo do mínimo de 50,0 kg.", triagem.getMotivoInaptidao());
    }

    @Test
    void gerarDoacaoSemAvaliarOuInaptaOuDuplicadaLancaExcecao() {
        // 1) Sem avaliar
        Triagem semAvaliar = new Triagem(criarDoador(Sexo.M), criarEnfermeiro(), DATA_HORA_TRIAGEM, 75.0, 14.5);
        assertThrows(
                RegraNegocioException.class,
                () -> semAvaliar.gerarDoacao(DATA_HORA_TRIAGEM.plusMinutes(10), 450)
        );

        // 2) Triagem INAPTA
        Triagem inapta = new Triagem(criarDoador(Sexo.M), criarEnfermeiro(), DATA_HORA_TRIAGEM, 75.0, 11.0);
        inapta.avaliar(List.of());
        assertThrows(
                RegraNegocioException.class,
                () -> inapta.gerarDoacao(DATA_HORA_TRIAGEM.plusMinutes(10), 450)
        );

        // 3) Segunda vez na mesma triagem APTA
        Triagem apta = new Triagem(criarDoador(Sexo.M), criarEnfermeiro(), DATA_HORA_TRIAGEM, 75.0, 14.5);
        apta.avaliar(List.of());
        apta.gerarDoacao(DATA_HORA_TRIAGEM.plusMinutes(10), 450);
        assertThrows(
                RegraNegocioException.class,
                () -> apta.gerarDoacao(DATA_HORA_TRIAGEM.plusMinutes(20), 450)
        );
    }
}
