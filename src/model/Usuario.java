package model;

import enums.SituacaoCadastral;

import java.util.Objects;

public abstract class Usuario {

    private final String nomeCompleto;
    private final String matricula;
    private final String email;
    private SituacaoCadastral situacaoCadastral;

    protected Usuario(String nomeCompleto, String matricula, String email, SituacaoCadastral situacaoCadastral) {

        this.nomeCompleto = validarTexto(nomeCompleto, "Nome completo");
        this.matricula = validarTexto(matricula, "Matrícula");
        this.email = validarTexto(email, "E-mail");

        this.situacaoCadastral = Objects.requireNonNull(
                situacaoCadastral,
                "A situação cadastral é obrigatória."
        );
    }

    private static String validarTexto(String valor, String campo) {

        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }

        return valor.trim();
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getEmail() {
        return email;
    }

    public SituacaoCadastral getSituacaoCadastral() {
        return situacaoCadastral;
    }

    public boolean estaAtivo() {
        return situacaoCadastral == SituacaoCadastral.ATIVO;
    }

    public void inativar() {
        situacaoCadastral = SituacaoCadastral.INATIVO;
    }

    public void reativar() {
        situacaoCadastral = SituacaoCadastral.ATIVO;
    }

    public abstract String getPerfil();
}
