package br.udesc.hemocentro.dominio;

public interface RegraCompatibilidade {

    boolean compativel(TipoSanguineo doador, TipoSanguineo receptor);
}
