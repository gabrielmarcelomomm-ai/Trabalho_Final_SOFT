package br.udesc.hemocentro.dominio;

public class Profissional {

    private final Pessoa pessoa;
    private final String registroConselho;
    private final Funcao funcao;

    public Profissional(Pessoa pessoa, String registroConselho, Funcao funcao) {
        if (pessoa == null || registroConselho == null || registroConselho.isBlank() || funcao == null) {
            throw new RegraNegocioException("Dados obrigatórios de Profissional não informados.");
        }
        this.pessoa = pessoa;
        this.registroConselho = registroConselho;
        this.funcao = funcao;
    }

    public boolean podeLiberarExame() {
        return funcao == Funcao.TEC_LAB || funcao == Funcao.BIOMEDICO;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public String getRegistroConselho() {
        return registroConselho;
    }

    public Funcao getFuncao() {
        return funcao;
    }
}
