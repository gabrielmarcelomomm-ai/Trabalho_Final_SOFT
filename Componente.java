package br.udesc.hemocentro.dominio;

public enum Componente {

    HEMACIAS(42, new RegraHemacias()),
    PLAQUETAS(5, new RegraHemacias()),
    PLASMA(365, new RegraPlasma());

    private final int validadeDias;
    private final RegraCompatibilidade regra;

    Componente(int validadeDias, RegraCompatibilidade regra) {
        this.validadeDias = validadeDias;
        this.regra = regra;
    }

    public int validadeDias() {
        return validadeDias;
    }

    public RegraCompatibilidade regra() {
        return regra;
    }
}
