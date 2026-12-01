package br.udesc.hemocentro.dominio;

import java.time.LocalDate;
import java.time.Period;

public class Pessoa {

    private final String cpf;
    private final String nome;
    private final LocalDate dataNascimento;
    private final Sexo sexo;

    public Pessoa(String cpf, String nome, LocalDate dataNascimento, Sexo sexo) {
        if (cpf == null || cpf.isBlank() || nome == null || nome.isBlank()
                || dataNascimento == null || sexo == null) {
            throw new RegraNegocioException("Dados obrigatórios de Pessoa não informados.");
        }
        this.cpf = cpf;
        this.nome = nome;
        this.dataNascimento = dataNascimento;
        this.sexo = sexo;
    }

    public int idade(LocalDate hoje) {
        if (hoje == null || hoje.isBefore(dataNascimento)) {
            throw new RegraNegocioException("Data de referência inválida para cálculo de idade.");
        }
        return Period.between(dataNascimento, hoje).getYears();
    }

    public String getCpf() {
        return cpf;
    }

    public String getNome() {
        return nome;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public Sexo getSexo() {
        return sexo;
    }
}
