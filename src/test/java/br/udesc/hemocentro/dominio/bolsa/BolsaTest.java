package br.udesc.hemocentro.dominio.bolsa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.Doador;
import br.udesc.hemocentro.dominio.FatorRh;
import br.udesc.hemocentro.dominio.Funcao;
import br.udesc.hemocentro.dominio.GrupoABO;
import br.udesc.hemocentro.dominio.Pessoa;
import br.udesc.hemocentro.dominio.Profissional;
import br.udesc.hemocentro.dominio.RegraNegocioException;
import br.udesc.hemocentro.dominio.ResultadoExame;
import br.udesc.hemocentro.dominio.ResultadoSorologia;
import br.udesc.hemocentro.dominio.Sexo;
import br.udesc.hemocentro.dominio.SituacaoBolsa;
import br.udesc.hemocentro.dominio.TipoExame;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.fracionamento.Doacao;
import br.udesc.hemocentro.dominio.fracionamento.FabricaHemacias;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class BolsaTest {

    private static final LocalDate DATA_PRODUCAO = LocalDate.of(2026, 10, 1);
    private static final LocalDateTime HORA_DOACAO = LocalDateTime.of(2026, 10, 1, 8, 30);

    private Doacao criarDoacao(TipoSanguineo tipo) {
        Pessoa pessoa = new Pessoa("99988877766", "Ana", LocalDate.of(1995, 2, 15), Sexo.F);
        Doador doador = new Doador(pessoa, tipo, false);
        return new Doacao(HORA_DOACAO, 450, doador);
    }

    private Bolsa criarBolsaHemacias(TipoSanguineo tipo) {
        Doacao doacao = criarDoacao(tipo);
        return new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
    }

    private void aprovarTodosExames(Doacao doacao) {
        Pessoa p = new Pessoa("12312312399", "Paulo", LocalDate.of(1988, 7, 10), Sexo.M);
        Profissional bio = new Profissional(p, "CRBM-99", Funcao.BIOMEDICO);
        for (TipoExame exame : TipoExame.values()) {
            doacao.registrarResultado(new ResultadoExame(exame, ResultadoSorologia.NAO_REAGENTE, DATA_PRODUCAO, bio));
        }
    }

    @Test
    void bolsaDeHemaciasNovaNasceEmQuarentenaComValidadeDe42Dias() {
        Bolsa bolsa = criarBolsaHemacias(new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO));

        assertEquals(SituacaoBolsa.QUARENTENA, bolsa.getSituacao());
        assertEquals(DATA_PRODUCAO.plusDays(Componente.HEMACIAS.validadeDias()), bolsa.getDataValidade());
        assertEquals(new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO), bolsa.getTipo());
    }

    @Test
    void liberarComExamesCompletosENegativosFuncionaEComFaltaLancaExcecao() {
        Doacao doacaoApta = criarDoacao(new TipoSanguineo(GrupoABO.O, FatorRh.POSITIVO));
        aprovarTodosExames(doacaoApta);
        Bolsa bolsaApta = new Bolsa(doacaoApta, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);

        bolsaApta.liberar();
        assertEquals(SituacaoBolsa.LIBERADA, bolsaApta.getSituacao());

        Bolsa bolsaSemExames = criarBolsaHemacias(new TipoSanguineo(GrupoABO.O, FatorRh.POSITIVO));
        assertThrows(RegraNegocioException.class, bolsaSemExames::liberar);
        assertEquals(SituacaoBolsa.QUARENTENA, bolsaSemExames.getSituacao());
    }

    @Test
    void descartarEmLiberadaFuncionaEMotivoVazioLancaExcecao() {
        Doacao doacao = criarDoacao(new TipoSanguineo(GrupoABO.B, FatorRh.POSITIVO));
        aprovarTodosExames(doacao);
        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
        bolsa.liberar();

        assertThrows(RegraNegocioException.class, () -> bolsa.descartar("   "));
        assertEquals(SituacaoBolsa.LIBERADA, bolsa.getSituacao());

        bolsa.descartar("Bolsa danificada");
        assertEquals(SituacaoBolsa.DESCARTADA, bolsa.getSituacao());
        assertEquals("Bolsa danificada", bolsa.getMotivoDescarte());
    }

    @Test
    void enviarCompativelEDentroDaValidadeConcluiEnvio() {
        Doacao doacao = criarDoacao(new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO));
        aprovarTodosExames(doacao);
        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
        bolsa.liberar();

        LocalDate dentroValidade = DATA_PRODUCAO.plusDays(10);
        bolsa.enviar(Componente.HEMACIAS, new TipoSanguineo(GrupoABO.AB, FatorRh.POSITIVO), dentroValidade);

        assertEquals(SituacaoBolsa.ENVIADA, bolsa.getSituacao());
    }

    @Test
    void enviarEmQuarentenaOuDescartadaLancaExcecao() {
        Bolsa emQuarentena = criarBolsaHemacias(new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO));
        assertThrows(
                RegraNegocioException.class,
                () -> emQuarentena.enviar(
                        Componente.HEMACIAS,
                        new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO),
                        DATA_PRODUCAO.plusDays(1)
                )
        );

        Bolsa descartada = criarBolsaHemacias(new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO));
        descartada.descartar("Teste descarte");
        assertThrows(
                RegraNegocioException.class,
                () -> descartada.enviar(
                        Componente.HEMACIAS,
                        new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO),
                        DATA_PRODUCAO.plusDays(1)
                )
        );
    }

    @Test
    void enviarAposValidadeLancaExcecao() {
        Doacao doacao = criarDoacao(new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO));
        aprovarTodosExames(doacao);
        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
        bolsa.liberar();

        LocalDate aposValidade = bolsa.getDataValidade().plusDays(1);
        assertThrows(
                RegraNegocioException.class,
                () -> bolsa.enviar(
                        Componente.HEMACIAS,
                        new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO),
                        aposValidade
                )
        );
    }

    @Test
    void enviarHemaciasAposParaReceptorANegativoLancaExcecao() {
        Doacao doacao = criarDoacao(new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO));
        aprovarTodosExames(doacao);
        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
        bolsa.liberar();

        assertThrows(
                RegraNegocioException.class,
                () -> bolsa.enviar(
                        Componente.HEMACIAS,
                        new TipoSanguineo(GrupoABO.A, FatorRh.NEGATIVO),
                        DATA_PRODUCAO.plusDays(2)
                )
        );
    }

    @Test
    void pedidoDePlasmaEmBolsaDeHemaciasLancaExcecao() {
        Doacao doacao = criarDoacao(new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO));
        aprovarTodosExames(doacao);
        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
        bolsa.liberar();

        assertThrows(
                RegraNegocioException.class,
                () -> bolsa.enviar(
                        Componente.PLASMA,
                        new TipoSanguineo(GrupoABO.AB, FatorRh.POSITIVO),
                        DATA_PRODUCAO.plusDays(2)
                )
        );
    }

    @Test
    void verificarValidadeNoDiaNaoVenceEUmDiaDepoisMarcaVencida() {
        Doacao doacao = criarDoacao(new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO));
        aprovarTodosExames(doacao);
        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_PRODUCAO);
        bolsa.liberar();

        bolsa.verificarValidade(bolsa.getDataValidade());
        assertEquals(SituacaoBolsa.LIBERADA, bolsa.getSituacao());

        bolsa.verificarValidade(bolsa.getDataValidade().plusDays(1));
        assertEquals(SituacaoBolsa.VENCIDA, bolsa.getSituacao());
    }
}
