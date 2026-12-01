package br.udesc.hemocentro.dominio.fracionamento;

import br.udesc.hemocentro.dominio.RegraNegocioException;
import br.udesc.hemocentro.dominio.bolsa.Bolsa;
import java.time.LocalDate;

public abstract class FabricaHemocomponente {

    public abstract Bolsa criarBolsa(Doacao origem, LocalDate data);

    protected void validarOrigem(Doacao origem, LocalDate data) {
        if (origem == null || data == null) {
            throw new RegraNegocioException("Doação de origem e data são obrigatórias para criar bolsa.");
        }
    }
}
