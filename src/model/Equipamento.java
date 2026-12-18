package model;

import enums.SituacaoEquipamento;
import exception.RegraNegocioException;

public class Equipamento {

    private final String codigoPatrimonio;
    private final String nome;
    private final String descricao;
    private final String categoria;

    private SituacaoEquipamento situacao;

    public Equipamento(String codigoPatrimonio, String nome,
                       String descricao, String categoria) {

        this.codigoPatrimonio = validar(codigoPatrimonio, "Código de patrimônio");
        this.nome = validar(nome, "Nome");
        this.descricao = validar(descricao, "Descrição");
        this.categoria = validar(categoria, "Categoria");

        this.situacao = SituacaoEquipamento.DISPONIVEL;
    }

    private static String validar(String valor, String campo) {

        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório.");
        }

        return valor.trim();
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public SituacaoEquipamento getSituacao() {
        return situacao;
    }

    public void reservar() {

        exigirSituacao(
                SituacaoEquipamento.DISPONIVEL,
                "Somente equipamentos disponíveis podem ser reservados."
        );

        situacao = SituacaoEquipamento.RESERVADO;
    }

    public void liberarReserva() {

        exigirSituacao(
                SituacaoEquipamento.RESERVADO,
                "Somente equipamentos reservados podem ter a reserva liberada."
        );

        situacao = SituacaoEquipamento.DISPONIVEL;
    }

    public void marcarComoEmprestado() {

        exigirSituacao(
                SituacaoEquipamento.RESERVADO,
                "O equipamento precisa estar reservado antes da retirada."
        );

        situacao = SituacaoEquipamento.EMPRESTADO;
    }

    public void registrarDevolucao() {

        exigirSituacao(
                SituacaoEquipamento.EMPRESTADO,
                "Somente equipamentos emprestados podem ser devolvidos."
        );

        situacao = SituacaoEquipamento.DISPONIVEL;
    }

    public void iniciarManutencao() {

        exigirSituacao(
                SituacaoEquipamento.DISPONIVEL,
                "Somente equipamentos disponíveis podem ser encaminhados para manutenção."
        );

        situacao = SituacaoEquipamento.EM_MANUTENCAO;
    }

    public void concluirManutencao() {

        exigirSituacao(
                SituacaoEquipamento.EM_MANUTENCAO,
                "O equipamento não está em manutenção."
        );

        situacao = SituacaoEquipamento.DISPONIVEL;
    }

    private void exigirSituacao(SituacaoEquipamento esperada, String mensagem) {

        if (situacao != esperada) {
            throw new RegraNegocioException(
                    mensagem + " Situação atual: " + situacao + "."
            );
        }
    }

    @Override
    public String toString() {

        return codigoPatrimonio + " | " + nome + " | "
                + categoria + " | " + situacao;
    }
}