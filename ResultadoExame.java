package br.udesc.hemocentro.dominio;

import java.time.LocalDate;

public record ResultadoExame(
        TipoExame tipo,
        ResultadoSorologia resultado,
        LocalDate data,
        Profissional liberadoPor
) { }
