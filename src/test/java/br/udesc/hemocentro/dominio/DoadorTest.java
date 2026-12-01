package br.udesc.hemocentro.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class DoadorTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 2);
    private static final TipoSanguineo TIPO_PADRAO = new TipoSanguineo(GrupoABO.O, FatorRh.POSITIVO);

    private Doador criarDoadorComIdade(int idadeAnos, Sexo sexo, boolean autorizacao) {
        Pessoa pessoa = new Pessoa("11122233344", "Doador Teste", HOJE.minusYears(idadeAnos), sexo);
        return new Doador(pessoa, TIPO_PADRAO, autorizacao);
    }

    @Test
    void homem30Anos70KgNuncaDoouDeveSerApto() {
        Doador doador = criarDoadorComIdade(30, Sexo.M, false);

        ResultadoElegibilidade resultado = doador.verificarElegibilidade(HOJE, List.of(), 70.0);

        assertTrue(resultado.apto());
        assertNull(resultado.motivo());
    }

    @Test
    void idadeMinimaEAutorizacaoResponsavel() {
        Doador quinzeAnos = criarDoadorComIdade(Doador.IDADE_MINIMA - 1, Sexo.M, true);
        ResultadoElegibilidade res15 = quinzeAnos.verificarElegibilidade(HOJE, List.of(), 65.0);
        assertFalse(res15.apto());
        assertNotNull(res15.motivo());

        Doador dezesseisSemAutorizacao = criarDoadorComIdade(Doador.IDADE_MINIMA, Sexo.M, false);
        ResultadoElegibilidade res16Sem = dezesseisSemAutorizacao.verificarElegibilidade(HOJE, List.of(), 65.0);
        assertFalse(res16Sem.apto());
        assertNotNull(res16Sem.motivo());

        Doador dezesseisComAutorizacao = criarDoadorComIdade(Doador.IDADE_MINIMA, Sexo.M, true);
        ResultadoElegibilidade res16Com = dezesseisComAutorizacao.verificarElegibilidade(HOJE, List.of(), 65.0);
        assertTrue(res16Com.apto());
        assertNull(res16Com.motivo());
    }

    @Test
    void idadeMaximaLimite69AptoE70Inapto() {
        List<LocalDate> historicoAntigo = List.of(HOJE.minusYears(2));

        Doador sessentaENove = criarDoadorComIdade(Doador.IDADE_MAXIMA, Sexo.F, false);
        ResultadoElegibilidade res69 = sessentaENove.verificarElegibilidade(HOJE, historicoAntigo, 60.0);
        assertTrue(res69.apto());

        Doador setenta = criarDoadorComIdade(Doador.IDADE_MAXIMA + 1, Sexo.F, false);
        ResultadoElegibilidade res70 = setenta.verificarElegibilidade(HOJE, historicoAntigo, 60.0);
        assertFalse(res70.apto());
        assertNotNull(res70.motivo());
    }

    @Test
    void idadeMaximaPrimeiraDoacao61Anos() {
        int idadeAcimaLimitePrimeira = Doador.IDADE_MAXIMA_PRIMEIRA_DOACAO + 1;

        Doador primeiraDoacao = criarDoadorComIdade(idadeAcimaLimitePrimeira, Sexo.M, false);
        ResultadoElegibilidade resPrimeira = primeiraDoacao.verificarElegibilidade(HOJE, List.of(), 75.0);
        assertFalse(resPrimeira.apto());
        assertNotNull(resPrimeira.motivo());

        Doador jaDoouAntes = criarDoadorComIdade(idadeAcimaLimitePrimeira, Sexo.M, false);
        List<LocalDate> historico = List.of(HOJE.minusYears(3));
        ResultadoElegibilidade resRecorrente = jaDoouAntes.verificarElegibilidade(HOJE, historico, 75.0);
        assertTrue(resRecorrente.apto());
        assertNull(resRecorrente.motivo());
    }

    @Test
    void pesoMinimoLimite49Ponto9InaptoE50Ponto0Apto() {
        Doador doador = criarDoadorComIdade(28, Sexo.F, false);

        ResultadoElegibilidade resAbaixo = doador.verificarElegibilidade(HOJE, List.of(), Doador.PESO_MINIMO_KG - 0.1);
        assertFalse(resAbaixo.apto());
        assertNotNull(resAbaixo.motivo());

        ResultadoElegibilidade resNoLimite = doador.verificarElegibilidade(HOJE, List.of(), Doador.PESO_MINIMO_KG);
        assertTrue(resNoLimite.apto());
        assertNull(resNoLimite.motivo());
    }

    @Test
    void intervaloMinimoHomem59DiasInaptoE60DiasApto() {
        Doador homem = criarDoadorComIdade(32, Sexo.M, false);

        List<LocalDate> ha59Dias = List.of(HOJE.minusDays(Doador.INTERVALO_DIAS_HOMEM - 1));
        ResultadoElegibilidade res59 = homem.verificarElegibilidade(HOJE, ha59Dias, 75.0);
        assertFalse(res59.apto());

        List<LocalDate> ha60Dias = List.of(HOJE.minusDays(Doador.INTERVALO_DIAS_HOMEM));
        ResultadoElegibilidade res60 = homem.verificarElegibilidade(HOJE, ha60Dias, 75.0);
        assertTrue(res60.apto());
    }

    @Test
    void intervaloMinimoMulher89DiasInaptoE90DiasApto() {
        Doador mulher = criarDoadorComIdade(29, Sexo.F, false);

        List<LocalDate> ha89Dias = List.of(HOJE.minusDays(Doador.INTERVALO_DIAS_MULHER - 1));
        ResultadoElegibilidade res89 = mulher.verificarElegibilidade(HOJE, ha89Dias, 62.0);
        assertFalse(res89.apto());

        List<LocalDate> ha90Dias = List.of(HOJE.minusDays(Doador.INTERVALO_DIAS_MULHER));
        ResultadoElegibilidade res90 = mulher.verificarElegibilidade(HOJE, ha90Dias, 62.0);
        assertTrue(res90.apto());
    }

    @Test
    void homemCom4DoacoesNoUltimoAnoUltimaHa70DiasInapto() {
        Doador homem = criarDoadorComIdade(35, Sexo.M, false);
        List<LocalDate> quatroDoacoesNoAno = List.of(
                HOJE.minusDays(310),
                HOJE.minusDays(230),
                HOJE.minusDays(150),
                HOJE.minusDays(70)
        );

        ResultadoElegibilidade resultado = homem.verificarElegibilidade(HOJE, quatroDoacoesNoAno, 80.0);

        assertFalse(resultado.apto());
        assertEquals("Limite máximo de doações no último ano atingido.", resultado.motivo());
    }

    @Test
    void doadorBloqueadoCumprindoTodoORestoDeveSerInapto() {
        Doador homem = criarDoadorComIdade(30, Sexo.M, false);
        homem.bloquear("Sorologia reagente em doação anterior");

        ResultadoElegibilidade resultado = homem.verificarElegibilidade(HOJE, List.of(), 75.0);

        assertTrue(homem.isBloqueado());
        assertFalse(resultado.apto());
        assertEquals("Sorologia reagente em doação anterior", resultado.motivo());
    }
}
