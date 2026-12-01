package br.udesc.hemocentro.dominio;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RegraCompatibilidadeTest {

    private final RegraCompatibilidade regraHemacias = new RegraHemacias();
    private final RegraCompatibilidade regraPlasma = new RegraPlasma();

    private TipoSanguineo ts(GrupoABO grupo, FatorRh rh) {
        return new TipoSanguineo(grupo, rh);
    }

    @Test
    void regraHemacias_casosObrigatoriosEDoadorUniversal() {
        // O- -> AB+ compatível (doador universal de hemácias)
        assertTrue(regraHemacias.compativel(ts(GrupoABO.O, FatorRh.NEGATIVO), ts(GrupoABO.AB, FatorRh.POSITIVO)));

        // AB+ -> O- incompatível
        assertFalse(regraHemacias.compativel(ts(GrupoABO.AB, FatorRh.POSITIVO), ts(GrupoABO.O, FatorRh.NEGATIVO)));

        // A+ -> A- incompatível (Rh+ não doa hemácias para Rh-)
        assertFalse(regraHemacias.compativel(ts(GrupoABO.A, FatorRh.POSITIVO), ts(GrupoABO.A, FatorRh.NEGATIVO)));

        // Demais partições ABO/Rh relevantes
        assertTrue(regraHemacias.compativel(ts(GrupoABO.A, FatorRh.NEGATIVO), ts(GrupoABO.AB, FatorRh.NEGATIVO)));
        assertTrue(regraHemacias.compativel(ts(GrupoABO.B, FatorRh.POSITIVO), ts(GrupoABO.B, FatorRh.POSITIVO)));
        assertFalse(regraHemacias.compativel(ts(GrupoABO.A, FatorRh.NEGATIVO), ts(GrupoABO.B, FatorRh.POSITIVO)));
    }

    @Test
    void regraPlasma_casosObrigatoriosERegraInvertida() {
        // AB -> O compatível (AB é receptor universal de hemácias, mas doador universal de plasma)
        assertTrue(regraPlasma.compativel(ts(GrupoABO.AB, FatorRh.POSITIVO), ts(GrupoABO.O, FatorRh.NEGATIVO)));

        // O -> A incompatível
        assertFalse(regraPlasma.compativel(ts(GrupoABO.O, FatorRh.NEGATIVO), ts(GrupoABO.A, FatorRh.POSITIVO)));

        // A+ -> A- compatível (no plasma o fator Rh não impede a transfusão)
        assertTrue(regraPlasma.compativel(ts(GrupoABO.A, FatorRh.POSITIVO), ts(GrupoABO.A, FatorRh.NEGATIVO)));

        // Demais partições ABO relevantes
        assertTrue(regraPlasma.compativel(ts(GrupoABO.B, FatorRh.NEGATIVO), ts(GrupoABO.O, FatorRh.POSITIVO)));
        assertTrue(regraPlasma.compativel(ts(GrupoABO.O, FatorRh.POSITIVO), ts(GrupoABO.O, FatorRh.NEGATIVO)));
        assertFalse(regraPlasma.compativel(ts(GrupoABO.A, FatorRh.POSITIVO), ts(GrupoABO.AB, FatorRh.POSITIVO)));
    }

    @Test
    void tiposSanguineosNulosDevemLancarRegraNegocioException() {
        TipoSanguineo valido = ts(GrupoABO.O, FatorRh.POSITIVO);

        assertThrows(RegraNegocioException.class, () -> regraHemacias.compativel(null, valido));
        assertThrows(RegraNegocioException.class, () -> regraHemacias.compativel(valido, null));
        assertThrows(RegraNegocioException.class, () -> regraPlasma.compativel(null, valido));
        assertThrows(RegraNegocioException.class, () -> regraPlasma.compativel(valido, null));
    }
}
