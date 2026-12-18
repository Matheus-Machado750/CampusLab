package model;

import enums.SituacaoEmprestimo;
import exception.RegraNegocioException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Emprestimo {

    private final Usuario usuario;
    private final Equipamento equipamento;
    private final LocalDateTime dataSolicitacao;

    private LocalDate dataRetirada;
    private LocalDate prazoPrevistoDevolucao;
    private LocalDate dataEfetivaDevolucao;

    private SituacaoEmprestimo situacao;

    public Emprestimo(Usuario usuario, Equipamento equipamento,
                      LocalDateTime dataSolicitacao) {

        this.usuario = Objects.requireNonNull(
                usuario, "O usuário é obrigatório."
        );

        this.equipamento = Objects.requireNonNull(
                equipamento, "O equipamento é obrigatório."
        );

        this.dataSolicitacao = Objects.requireNonNull(
                dataSolicitacao, "A data da solicitação é obrigatória."
        );

        this.situacao = SituacaoEmprestimo.AGUARDANDO_ANALISE;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getPrazoPrevistoDevolucao() {
        return prazoPrevistoDevolucao;
    }

    public LocalDate getDataEfetivaDevolucao() {
        return dataEfetivaDevolucao;
    }

    public SituacaoEmprestimo getSituacao() {
        return situacao;
    }

    public void aprovar() {

        exigirSituacao(
                SituacaoEmprestimo.AGUARDANDO_ANALISE,
                "Somente solicitações aguardando análise podem ser aprovadas."
        );

        situacao = SituacaoEmprestimo.APROVADO_AGUARDANDO_RETIRADA;
    }

    public void rejeitar() {

        exigirSituacao(
                SituacaoEmprestimo.AGUARDANDO_ANALISE,
                "Somente solicitações aguardando análise podem ser rejeitadas."
        );

        equipamento.liberarReserva();

        situacao = SituacaoEmprestimo.REJEITADO;
    }

    public void cancelar() {

        exigirSituacao(
                SituacaoEmprestimo.AGUARDANDO_ANALISE,
                "Somente solicitações aguardando análise podem ser canceladas."
        );

        equipamento.liberarReserva();

        situacao = SituacaoEmprestimo.CANCELADO;
    }

    public void registrarRetirada(LocalDate data) {

        Objects.requireNonNull(data, "A data da retirada é obrigatória.");

        exigirSituacao(
                SituacaoEmprestimo.APROVADO_AGUARDANDO_RETIRADA,
                "A solicitação precisa estar aprovada antes da retirada."
        );

        if (data.isBefore(dataSolicitacao.toLocalDate())) {
            throw new RegraNegocioException(
                    "A data da retirada não pode ser anterior à solicitação."
            );
        }

        equipamento.marcarComoEmprestado();

        dataRetirada = data;
        prazoPrevistoDevolucao = data.plusDays(7);

        situacao = SituacaoEmprestimo.ATIVO;
    }

    public void registrarDevolucao(LocalDate data) {

        Objects.requireNonNull(data, "A data da devolução é obrigatória.");

        exigirSituacao(
                SituacaoEmprestimo.ATIVO,
                "Somente empréstimos ativos podem receber uma devolução."
        );

        if (data.isBefore(dataRetirada)) {
            throw new RegraNegocioException(
                    "A data da devolução não pode ser anterior à retirada."
            );
        }

        equipamento.registrarDevolucao();

        dataEfetivaDevolucao = data;
        situacao = SituacaoEmprestimo.FINALIZADO;
    }

    public boolean estaAtrasado(LocalDate dataAtual) {

        return situacao == SituacaoEmprestimo.ATIVO
                && prazoPrevistoDevolucao != null
                && dataAtual.isAfter(prazoPrevistoDevolucao);
    }

    public boolean estaEmAndamento() {

        return situacao == SituacaoEmprestimo.AGUARDANDO_ANALISE
                || situacao == SituacaoEmprestimo.APROVADO_AGUARDANDO_RETIRADA
                || situacao == SituacaoEmprestimo.ATIVO;
    }

    private void exigirSituacao(SituacaoEmprestimo esperada, String mensagem) {

        if (situacao != esperada) {
            throw new RegraNegocioException(
                    mensagem + " Situação atual: " + situacao + "."
            );
        }
    }

    @Override
    public String toString() {

        return usuario.getNomeCompleto()
                + " | " + equipamento.getCodigoPatrimonio()
                + " - " + equipamento.getNome()
                + " | " + situacao
                + (prazoPrevistoDevolucao == null
                ? ""
                : " | Devolver até: " + prazoPrevistoDevolucao);
    }
}