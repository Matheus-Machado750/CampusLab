package service;

import model.Equipamento;
import model.ResponsavelLaboratorio;
import exception.RegraNegocioException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class GerenciadorEquipamento {

    private final List<Equipamento> equipamentos = new ArrayList<>();

    public void cadastrarEquipamento(
            ResponsavelLaboratorio responsavel,
            Equipamento equipamento) {

        validarResponsavel(responsavel);

        Objects.requireNonNull(
                equipamento,
                "O equipamento é obrigatório."
        );

        if (!verificarPatrimonioUnico(equipamento.getCodigoPatrimonio())) {

            throw new RegraNegocioException(
                    "Já existe um equipamento com esse código de patrimônio."
            );
        }

        equipamentos.add(equipamento);
    }

    public List<Equipamento> consultarEquipamentos() {

        return Collections.unmodifiableList(
                new ArrayList<>(equipamentos)
        );
    }

    public void encaminharParaManutencao(
            ResponsavelLaboratorio responsavel,
            Equipamento equipamento) {

        validarResponsavel(responsavel);
        validarEquipamentoCadastrado(equipamento);

        equipamento.iniciarManutencao();
    }

    public void concluirManutencao(
            ResponsavelLaboratorio responsavel,
            Equipamento equipamento) {

        validarResponsavel(responsavel);
        validarEquipamentoCadastrado(equipamento);

        equipamento.concluirManutencao();
    }

    private boolean verificarPatrimonioUnico(String codigo) {

        return equipamentos.stream()
                .noneMatch(item ->
                        item.getCodigoPatrimonio().equalsIgnoreCase(codigo)
                );
    }

    private void validarEquipamentoCadastrado(Equipamento equipamento) {

        if (equipamento == null || !equipamentos.contains(equipamento)) {

            throw new RegraNegocioException(
                    "O equipamento informado não está cadastrado no inventário."
            );
        }
    }

    private void validarResponsavel(ResponsavelLaboratorio responsavel) {

        if (responsavel == null || !responsavel.estaAtivo()) {

            throw new RegraNegocioException(
                    "É necessário um responsável ativo pelo laboratório."
            );
        }
    }
}