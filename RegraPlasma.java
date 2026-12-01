package br.udesc.hemocentro.dominio;

public class RegraPlasma implements RegraCompatibilidade {

    @Override
    public boolean compativel(TipoSanguineo doador, TipoSanguineo receptor) {
        if (doador == null || receptor == null) {
            throw new RegraNegocioException("Tipos sanguíneos de doador e receptor são obrigatórios.");
        }
        return switch (doador.grupo()) {
            case AB -> true;
            case A -> receptor.grupo() == GrupoABO.A || receptor.grupo() == GrupoABO.O;
            case B -> receptor.grupo() == GrupoABO.B || receptor.grupo() == GrupoABO.O;
            case O -> receptor.grupo() == GrupoABO.O;
        };
    }
}
