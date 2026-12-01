package br.udesc.hemocentro.dominio.fracionamento;

import br.udesc.hemocentro.dominio.Componente;
import br.udesc.hemocentro.dominio.bolsa.Bolsa;
import java.time.LocalDate;

public class FabricaPlaquetas extends FabricaHemocomponente {

    public static final int VOLUME_ML = 50;

    @Override
    public Bolsa criarBolsa(Doacao origem, LocalDate data) {
        validarOrigem(origem, data);
        return new Bolsa(origem, Componente.PLAQUETAS, VOLUME_ML, data);
    }
}
