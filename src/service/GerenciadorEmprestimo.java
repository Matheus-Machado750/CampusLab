package service;

import exception.RegraNegocioException;

import model.Aluno;
import model.Emprestimo;
import model.Equipamento;
import model.Professor;
import model.ResponsavelLaboratorio;
import model.Usuario;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class GerenciadorEmprestimo {

    private static final int LIMITE_EMPRESTIMOS = 2;

    private final List<Emprestimo> emprestimos = new ArrayList<>();

    private final GerenciadorEquipamento gerenciadorEquipamentos;

    public GerenciadorEmprestimo(
            GerenciadorEquipamento gerenciadorEquipamentos) {

        this.gerenciadorEquipamentos = Objects.requireNonNull(
                gerenciadorEquipamentos,
                "O gerenciador de equipamentos é obrigatório."
        );
    }

    public Emprestimo solicitarEmprestimo(
            Usuario usuario,
            Equipamento equipamento) {

        validarSolicitacao(usuario, equipamento);

        Emprestimo emprestimo = new Emprestimo(
                usuario,
                equipamento,
                LocalDateTime.now()
        );

        equipamento.reservar();

        emprestimos.add(emprestimo);

        return emprestimo;
    }

    public List<Emprestimo> acompanharSolicitacoes(Usuario usuario) {

        validarUsuario(usuario);

        return emprestimos.stream()
                .filter(item -> mesmaPessoa(item.getUsuario(), usuario))
                .filter(Emprestimo::estaEmAndamento)
                .toList();
    }

    public List<Emprestimo> consultarHistorico(Usuario usuario) {

        validarUsuario(usuario);

        return emprestimos.stream()
                .filter(item -> mesmaPessoa(item.getUsuario(), usuario))
                .toList();
    }

    public void cancelarSolicitacao(
            Usuario usuario,
            Emprestimo emprestimo) {

        validarUsuario(usuario);
        validarEmprestimoCadastrado(emprestimo);

        if (!mesmaPessoa(emprestimo.getUsuario(), usuario)) {

            throw new RegraNegocioException(
                    "O usuário só pode cancelar suas próprias solicitações."
            );
        }

        emprestimo.cancelar();
    }

    public void analisarSolicitacao(
            ResponsavelLaboratorio responsavel,
            Emprestimo emprestimo,
            boolean aprovar) {

        validarResponsavel(responsavel);
        validarEmprestimoCadastrado(emprestimo);

        if (aprovar) {
            emprestimo.aprovar();
        } else {
            emprestimo.rejeitar();
        }
    }

    public void confirmarRetirada(
            ResponsavelLaboratorio responsavel,
            Emprestimo emprestimo,
            LocalDate data) {

        validarResponsavel(responsavel);
        validarEmprestimoCadastrado(emprestimo);

        emprestimo.registrarRetirada(data);
    }

    public void registrarDevolucao(
            ResponsavelLaboratorio responsavel,
            Emprestimo emprestimo,
            LocalDate data) {

        validarResponsavel(responsavel);
        validarEmprestimoCadastrado(emprestimo);

        emprestimo.registrarDevolucao(data);
    }

    public List<Emprestimo> consultarMovimentacoesGerais(
            ResponsavelLaboratorio responsavel) {

        validarResponsavel(responsavel);

        return Collections.unmodifiableList(
                new ArrayList<>(emprestimos)
        );
    }

    private void validarSolicitacao(
            Usuario usuario,
            Equipamento equipamento) {

        validarUsuario(usuario);

        if (!(usuario instanceof Aluno)
                && !(usuario instanceof Professor)) {

            throw new RegraNegocioException(
                    "Somente alunos e professores podem solicitar empréstimos."
            );
        }

        if (!usuario.estaAtivo()) {

            throw new RegraNegocioException(
                    "Usuário inativo não pode realizar novas solicitações."
            );
        }

        if (equipamento == null) {

            throw new RegraNegocioException(
                    "Selecione um equipamento válido."
            );
        }

        if (!gerenciadorEquipamentos
                .consultarEquipamentos()
                .contains(equipamento)) {

            throw new RegraNegocioException(
                    "O equipamento não está cadastrado no inventário."
            );
        }

        LocalDate hoje = LocalDate.now();

        boolean possuiAtraso = emprestimos.stream()
                .filter(item -> mesmaPessoa(item.getUsuario(), usuario))
                .anyMatch(item -> item.estaAtrasado(hoje));

        if (possuiAtraso) {

            throw new RegraNegocioException(
                    "Existe empréstimo em atraso. Regularize a devolução antes de solicitar outro equipamento."
            );
        }

        long quantidadeEmAndamento = emprestimos.stream()
                .filter(item -> mesmaPessoa(item.getUsuario(), usuario))
                .filter(Emprestimo::estaEmAndamento)
                .count();

        if (quantidadeEmAndamento >= LIMITE_EMPRESTIMOS) {

            throw new RegraNegocioException(
                    "O limite de dois empréstimos simultâneos foi atingido."
            );
        }

        if (equipamento.getSituacao()
                != enums.SituacaoEquipamento.DISPONIVEL) {

            throw new RegraNegocioException(
                    "O equipamento não está disponível para solicitação."
            );
        }
    }

    private void validarUsuario(Usuario usuario) {

        if (usuario == null) {

            throw new RegraNegocioException(
                    "Usuário não informado."
            );
        }
    }

    private void validarResponsavel(
            ResponsavelLaboratorio responsavel) {

        if (responsavel == null || !responsavel.estaAtivo()) {

            throw new RegraNegocioException(
                    "É necessário um responsável ativo pelo laboratório."
            );
        }
    }

    private void validarEmprestimoCadastrado(Emprestimo emprestimo) {

        if (emprestimo == null || !emprestimos.contains(emprestimo)) {

            throw new RegraNegocioException(
                    "A operação de empréstimo não foi encontrada."
            );
        }
    }

    private boolean mesmaPessoa(
            Usuario primeiro,
            Usuario segundo) {

        return primeiro.getMatricula()
                .equalsIgnoreCase(segundo.getMatricula());
    }
}
