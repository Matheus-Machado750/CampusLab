package model;

import enums.SituacaoCadastral;

public class ResponsavelLaboratorio extends Usuario {

    public ResponsavelLaboratorio(String nomeCompleto, String matricula, String email,
                                  SituacaoCadastral situacaoCadastral) {

        super(nomeCompleto, matricula, email, situacaoCadastral);
    }

    @Override
    public String getPerfil() {
        return "Responsável pelo laboratório";
    }
}