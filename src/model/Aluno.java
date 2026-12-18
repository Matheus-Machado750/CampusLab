package model;

import enums.SituacaoCadastral;

public class Aluno extends Usuario {

    public Aluno(String nomeCompleto, String matricula, String email,
                 SituacaoCadastral situacaoCadastral) {

        super(nomeCompleto, matricula, email, situacaoCadastral);
    }

    @Override
    public String getPerfil() {
        return "Aluno";
    }
}