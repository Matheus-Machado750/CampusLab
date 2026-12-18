package model;

import enums.SituacaoCadastral;

public class Professor extends Usuario {

    public Professor(String nomeCompleto, String matricula, String email,
                     SituacaoCadastral situacaoCadastral) {

        super(nomeCompleto, matricula, email, situacaoCadastral);
    }

    @Override
    public String getPerfil() {
        return "Professor";
    }
}