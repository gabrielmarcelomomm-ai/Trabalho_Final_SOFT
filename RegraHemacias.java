package br.udesc.hemocentro.dominio;

public class RegraHemacias implements RegraCompatibilidade {

    @Override
    public boolean compativel(TipoSanguineo doador, TipoSanguineo receptor) {
        if (doador == null || receptor == null) {
            throw new RegraNegocioException("Tipos sanguíneos de doador e receptor são obrigatórios.");
        }
        boolean rhCompativel = doador.rh() == FatorRh.NEGATIVO || receptor.rh() == FatorRh.POSITIVO;
        if (!rhCompativel) {
            return false;
        }
        return switch (doador.grupo()) {
            case O -> true;
            case A -> receptor.grupo() == GrupoABO.A || receptor.grupo() == GrupoABO.AB;
            case B -> receptor.grupo() == GrupoABO.B || receptor.grupo() == GrupoABO.AB;
            case AB -> receptor.grupo() == GrupoABO.AB;
        };
    }
}
