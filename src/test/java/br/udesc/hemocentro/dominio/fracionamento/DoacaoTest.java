package br.udesc.hemocentro.dominio.fracionamento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import br.udesc.hemocentro.dominio.bolsa.Bolsa;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class DoacaoTest {

    private static final LocalDate DATA_REF = LocalDate.of(2026, 11, 30);
    private static final LocalDateTime DATA_HORA_REF = LocalDateTime.of(2026, 11, 30, 9, 0);

    private Doador criarDoador() {
        Pessoa pessoa = new Pessoa("11122233344", "Lucas", LocalDate.of(1996, 5, 10), Sexo.M);
        return new Doador(pessoa, new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO), false);
    }

    private Profissional criarProfissional(Funcao funcao) {
        Pessoa pessoa = new Pessoa("55566677788", "Marina", LocalDate.of(1992, 3, 20), Sexo.F);
        return new Profissional(pessoa, "REG-1234", funcao);
    }

    private Doacao criarDoacaoComTresBolsas() {
        Doacao doacao = new Doacao(DATA_HORA_REF, 450, criarDoador());
        doacao.fracionar(
                List.of(new FabricaHemacias(), new FabricaPlaquetas(), new FabricaPlasma()),
                DATA_REF
        );
        return doacao;
    }

    private void registrarTodosExames(Doacao doacao, ResultadoSorologia resultadoPadrao, Profissional liberadoPor) {
        for (TipoExame tipo : TipoExame.values()) {
            doacao.registrarResultado(new ResultadoExame(tipo, resultadoPadrao, DATA_REF, liberadoPor));
        }
    }

    @Test
    void fracionarComTresFabricasCriaTresBolsasEmQuarentena() {
        Doacao doacao = criarDoacaoComTresBolsas();
        List<Bolsa> bolsas = doacao.getBolsas();

        assertEquals(3, bolsas.size());
        assertEquals(Componente.HEMACIAS, bolsas.get(0).getComponente());
        assertEquals(FabricaHemacias.VOLUME_ML, bolsas.get(0).getVolumeMl());
        assertEquals(SituacaoBolsa.QUARENTENA, bolsas.get(0).getSituacao());

        assertEquals(Componente.PLAQUETAS, bolsas.get(1).getComponente());
        assertEquals(FabricaPlaquetas.VOLUME_ML, bolsas.get(1).getVolumeMl());
        assertEquals(SituacaoBolsa.QUARENTENA, bolsas.get(1).getSituacao());

        assertEquals(Componente.PLASMA, bolsas.get(2).getComponente());
        assertEquals(FabricaPlasma.VOLUME_ML, bolsas.get(2).getVolumeMl());
        assertEquals(SituacaoBolsa.QUARENTENA, bolsas.get(2).getSituacao());
    }

    @Test
    void seisExamesNaoReagentesLiberamTodasAsBolsas() {
        Doacao doacao = criarDoacaoComTresBolsas();
        Profissional bio = criarProfissional(Funcao.BIOMEDICO);
        registrarTodosExames(doacao, ResultadoSorologia.NAO_REAGENTE, bio);

        assertTrue(doacao.examesCompletosENegativos());
        assertFalse(doacao.possuiReagente());

        doacao.processarResultados();

        for (Bolsa bolsa : doacao.getBolsas()) {
            assertEquals(SituacaoBolsa.LIBERADA, bolsa.getSituacao());
        }
        assertFalse(doacao.getDoador().isBloqueado());
    }

    @Test
    void umExameReagenteDescartaTodasAsBolsasEBloqueiaDoador() {
        Doacao doacao = criarDoacaoComTresBolsas();
        Profissional tecLab = criarProfissional(Funcao.TEC_LAB);
        registrarTodosExames(doacao, ResultadoSorologia.NAO_REAGENTE, tecLab);
        doacao.registrarResultado(
                new ResultadoExame(TipoExame.HIV, ResultadoSorologia.REAGENTE, DATA_REF, tecLab)
        );

        assertTrue(doacao.possuiReagente());
        doacao.processarResultados();

        for (Bolsa bolsa : doacao.getBolsas()) {
            assertEquals(SituacaoBolsa.DESCARTADA, bolsa.getSituacao());
            assertTrue(bolsa.getMotivoDescarte().contains(TipoExame.HIV.name()));
        }
        assertTrue(doacao.getDoador().isBloqueado());
    }

    @Test
    void examesIncompletosOuComInclusivoMantemBolsasEmQuarentena() {
        Doacao doacaoIncompleta = criarDoacaoComTresBolsas();
        Profissional bio = criarProfissional(Funcao.BIOMEDICO);
        doacaoIncompleta.registrarResultado(
                new ResultadoExame(TipoExame.HIV, ResultadoSorologia.NAO_REAGENTE, DATA_REF, bio)
        );
        doacaoIncompleta.processarResultados();

        for (Bolsa bolsa : doacaoIncompleta.getBolsas()) {
            assertEquals(SituacaoBolsa.QUARENTENA, bolsa.getSituacao());
        }

        Doacao doacaoInconclusiva = criarDoacaoComTresBolsas();
        registrarTodosExames(doacaoInconclusiva, ResultadoSorologia.NAO_REAGENTE, bio);
        doacaoInconclusiva.registrarResultado(
                new ResultadoExame(TipoExame.CHAGAS, ResultadoSorologia.INCONCLUSIVO, DATA_REF, bio)
        );
        doacaoInconclusiva.processarResultados();

        for (Bolsa bolsa : doacaoInconclusiva.getBolsas()) {
            assertEquals(SituacaoBolsa.QUARENTENA, bolsa.getSituacao());
        }
    }

    @Test
    void resultadoLiberadoPorEnfermeiroLancaExcecao() {
        Doacao doacao = criarDoacaoComTresBolsas();
        Profissional enfermeiro = criarProfissional(Funcao.ENFERMEIRO);

        assertThrows(
                RegraNegocioException.class,
                () -> doacao.registrarResultado(
                        new ResultadoExame(TipoExame.SIFILIS, ResultadoSorologia.NAO_REAGENTE, DATA_REF, enfermeiro)
                )
        );
    }
}
