package br.udesc.hemocentro.dominio.estoque;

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
import br.udesc.hemocentro.dominio.TipoExame;
import br.udesc.hemocentro.dominio.TipoSanguineo;
import br.udesc.hemocentro.dominio.Unidade;
import br.udesc.hemocentro.dominio.bolsa.Bolsa;
import br.udesc.hemocentro.dominio.fracionamento.Doacao;
import br.udesc.hemocentro.dominio.fracionamento.FabricaHemacias;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class EstoqueTest {

    private static final LocalDate DATA_REF = LocalDate.of(2026, 11, 30);
    private static final LocalDateTime HORA_REF = LocalDateTime.of(2026, 11, 30, 10, 0);

    private Bolsa criarBolsaLiberada(TipoSanguineo tipo) {
        Pessoa pDoador = new Pessoa("10101010101", "Diego", LocalDate.of(1994, 4, 12), Sexo.M);
        Doador doador = new Doador(pDoador, tipo, false);
        Doacao doacao = new Doacao(HORA_REF, 450, doador);

        Pessoa pBio = new Pessoa("20202020202", "Carla", LocalDate.of(1990, 8, 22), Sexo.F);
        Profissional bio = new Profissional(pBio, "CRBM-77", Funcao.BIOMEDICO);
        for (TipoExame exame : TipoExame.values()) {
            doacao.registrarResultado(new ResultadoExame(exame, ResultadoSorologia.NAO_REAGENTE, DATA_REF, bio));
        }

        Bolsa bolsa = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_REF);
        bolsa.liberar();
        return bolsa;
    }

    @Test
    void entradaDeTresBolsasESaidaDeUmaResultaEmQuantidadeDois() {
        Estoque estoque = new Estoque(new Unidade(1, "Joinville Centro"));
        TipoSanguineo tipo = new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO);

        Bolsa b1 = criarBolsaLiberada(tipo);
        Bolsa b2 = criarBolsaLiberada(tipo);
        Bolsa b3 = criarBolsaLiberada(tipo);

        estoque.entrada(b1);
        estoque.entrada(b2);
        estoque.entrada(b3);
        estoque.saida(b1);

        assertEquals(2, estoque.quantidade(Componente.HEMACIAS, tipo));
    }

    @Test
    void minimoDoisQuandoQuantidadeCaiDeDoisParaUmNotificaObserver() {
        Estoque estoque = new Estoque(new Unidade(1, "Joinville Centro"));
        TipoSanguineo tipo = new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO);
        estoque.definirMinimo(Componente.HEMACIAS, tipo, 2);

        AtomicInteger chamadas = new AtomicInteger(0);
        AlertaUnidade alerta = new AlertaUnidade();
        estoque.adicionarObserver((u, c, t, q) -> chamadas.incrementAndGet());
        estoque.adicionarObserver(alerta);

        Bolsa b1 = criarBolsaLiberada(tipo);
        Bolsa b2 = criarBolsaLiberada(tipo);
        estoque.entrada(b1);
        estoque.entrada(b2);

        estoque.saida(b1);

        assertEquals(1, chamadas.get());
        assertEquals(1, alerta.getAlertas().size());
    }

    @Test
    void minimoDoisQuandoQuantidadeCaiDeTresParaDoisNaoNotifica() {
        Estoque estoque = new Estoque(new Unidade(1, "Joinville Centro"));
        TipoSanguineo tipo = new TipoSanguineo(GrupoABO.A, FatorRh.POSITIVO);
        estoque.definirMinimo(Componente.HEMACIAS, tipo, 2);

        AtomicInteger chamadas = new AtomicInteger(0);
        estoque.adicionarObserver((u, c, t, q) -> chamadas.incrementAndGet());

        Bolsa b1 = criarBolsaLiberada(tipo);
        Bolsa b2 = criarBolsaLiberada(tipo);
        Bolsa b3 = criarBolsaLiberada(tipo);
        estoque.entrada(b1);
        estoque.entrada(b2);
        estoque.entrada(b3);

        estoque.saida(b1);

        assertEquals(2, estoque.quantidade(Componente.HEMACIAS, tipo));
        assertEquals(0, chamadas.get());
    }

    @Test
    void doisObserversRecebemNotificacaoERemocaoImpedeProximaNotificacao() {
        Estoque estoque = new Estoque(new Unidade(1, "Joinville Centro"));
        TipoSanguineo tipo = new TipoSanguineo(GrupoABO.O, FatorRh.NEGATIVO);
        estoque.definirMinimo(Componente.HEMACIAS, tipo, 3);

        Pessoa pDoador = new Pessoa("30303030303", "Rafael", LocalDate.of(1993, 1, 5), Sexo.M);
        Doador doador = new Doador(pDoador, tipo, false);

        AlertaUnidade alerta = new AlertaUnidade();
        ConvocacaoDoadores convocacao = new ConvocacaoDoadores(List.of(doador));

        estoque.adicionarObserver(alerta);
        estoque.adicionarObserver(convocacao);

        Bolsa b1 = criarBolsaLiberada(tipo);
        Bolsa b2 = criarBolsaLiberada(tipo);
        Bolsa b3 = criarBolsaLiberada(tipo);
        estoque.entrada(b1);
        estoque.entrada(b2);
        estoque.entrada(b3);

        estoque.saida(b1);
        assertEquals(1, alerta.getAlertas().size());
        assertEquals(1, convocacao.getConvocados().size());

        estoque.removerObserver(alerta);
        estoque.saida(b2);
        assertEquals(1, alerta.getAlertas().size());
    }

    @Test
    void entradaDeBolsaEmQuarentenaLancaExcecao() {
        Estoque estoque = new Estoque(new Unidade(1, "Joinville Centro"));
        Pessoa pDoador = new Pessoa("40404040404", "Bruna", LocalDate.of(1997, 9, 14), Sexo.F);
        Doador doador = new Doador(pDoador, new TipoSanguineo(GrupoABO.AB, FatorRh.POSITIVO), false);
        Doacao doacao = new Doacao(HORA_REF, 450, doador);
        Bolsa bolsaQuarentena = new Bolsa(doacao, Componente.HEMACIAS, FabricaHemacias.VOLUME_ML, DATA_REF);

        assertThrows(RegraNegocioException.class, () -> estoque.entrada(bolsaQuarentena));
    }
}
