import enums.SituacaoCadastral;
import enums.SituacaoEmprestimo;

import exception.RegraNegocioException;

import model.Aluno;
import model.Emprestimo;
import model.Equipamento;
import model.Professor;
import model.ResponsavelLaboratorio;
import model.Usuario;

import service.GerenciadorEmprestimo;
import service.GerenciadorEquipamento;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/** Aplicação standalone demonstrativa do CampusLab (TP2). */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    private static final Aluno ALUNO_DEMO = new Aluno(
            "Ana Souza",
            "A100",
            "ana@instituicao.edu.br",
            SituacaoCadastral.ATIVO
    );

    private static final Professor PROFESSOR_DEMO = new Professor(
            "Carlos Lima",
            "P200",
            "carlos@instituicao.edu.br",
            SituacaoCadastral.ATIVO
    );

    private static final ResponsavelLaboratorio RESPONSAVEL_DEMO =
            new ResponsavelLaboratorio(
                    "Julia Costa",
                    "R900",
                    "julia@instituicao.edu.br",
                    SituacaoCadastral.ATIVO
            );

    public static void main(String[] args) {

        GerenciadorEquipamento gerenciadorEquipamentos =
                new GerenciadorEquipamento();

        GerenciadorEmprestimo gerenciadorEmprestimos =
                new GerenciadorEmprestimo(gerenciadorEquipamentos);

        carregarDadosDemonstracao(gerenciadorEquipamentos);

        System.out.println("====================================");
        System.out.println("           CAMPUSLAB - TP2          ");
        System.out.println("====================================");
        System.out.println("Aplicação standalone com dados em memória.");

        boolean executando = true;

        while (executando) {

            exibirMenu();

            int opcao = lerInteiro("Escolha uma opção: ");

            try {

                switch (opcao) {

                    case 1 ->
                            consultarEquipamentos(gerenciadorEquipamentos);

                    case 2 ->
                            solicitarEmprestimo(
                                    gerenciadorEquipamentos,
                                    gerenciadorEmprestimos
                            );

                    case 3 ->
                            acompanharSolicitacoes(gerenciadorEmprestimos);

                    case 4 ->
                            cadastrarEquipamento(gerenciadorEquipamentos);

                    case 5 ->
                            consultarMovimentacoes(gerenciadorEmprestimos);

                    case 6 ->
                            analisarSolicitacao(gerenciadorEmprestimos);

                    case 7 ->
                            confirmarRetirada(gerenciadorEmprestimos);

                    case 8 ->
                            registrarDevolucao(gerenciadorEmprestimos);

                    case 9 ->
                            cancelarSolicitacao(gerenciadorEmprestimos);

                    case 10 ->
                            encaminharParaManutencao(gerenciadorEquipamentos);

                    case 11 ->
                            concluirManutencao(gerenciadorEquipamentos);

                    case 12 ->
                            consultarHistoricoIndividual(gerenciadorEmprestimos);

                    case 0 -> {
                        executando = false;
                        System.out.println("Encerrando o CampusLab. Até logo!");
                    }

                    default ->
                            System.out.println("Opção inválida. Escolha uma opção do menu.");
                }

            } catch (RegraNegocioException | IllegalArgumentException ex) {

                System.out.println("Operação não realizada: " + ex.getMessage());

            } catch (Exception ex) {

                System.out.println(
                        "Ocorreu um erro inesperado. Verifique os dados e tente novamente."
                );
            }

            System.out.println();
        }

        SCANNER.close();
    }

    private static void carregarDadosDemonstracao(
            GerenciadorEquipamento gerenciador) {

        gerenciador.cadastrarEquipamento(
                RESPONSAVEL_DEMO,
                new Equipamento(
                        "PAT-001",
                        "Notebook Dell",
                        "Notebook para atividades acadêmicas",
                        "Notebook"
                )
        );

        gerenciador.cadastrarEquipamento(
                RESPONSAVEL_DEMO,
                new Equipamento(
                        "PAT-002",
                        "Projetor Epson",
                        "Projetor multimídia",
                        "Projetor"
                )
        );

        gerenciador.cadastrarEquipamento(
                RESPONSAVEL_DEMO,
                new Equipamento(
                        "PAT-003",
                        "Câmera Canon",
                        "Câmera fotográfica digital",
                        "Câmera"
                )
        );
    }

    private static void exibirMenu() {

        System.out.println("-------------- MENU --------------");
        System.out.println("1  - Consultar equipamentos");
        System.out.println("2  - Solicitar empréstimo (aluno/professor)");
        System.out.println("3  - Acompanhar solicitações (aluno/professor)");
        System.out.println("4  - Cadastrar equipamento (responsável)");
        System.out.println("5  - Consultar movimentações gerais (responsável)");
        System.out.println("6  - Analisar solicitação (responsável)");
        System.out.println("7  - Confirmar retirada (responsável)");
        System.out.println("8  - Registrar devolução (responsável)");
        System.out.println("9  - Cancelar solicitação (aluno/professor)");
        System.out.println("10 - Encaminhar equipamento para manutenção");
        System.out.println("11 - Registrar conclusão da manutenção");
        System.out.println("12 - Consultar histórico individual (aluno/professor)");
        System.out.println("0  - Sair");
        System.out.println("----------------------------------");
    }

    private static void consultarEquipamentos(
            GerenciadorEquipamento gerenciador) {

        List<Equipamento> equipamentos =
                gerenciador.consultarEquipamentos();

        if (equipamentos.isEmpty()) {

            System.out.println(
                    "Não existem equipamentos cadastrados no inventário."
            );

            return;
        }

        System.out.println("\nEQUIPAMENTOS CADASTRADOS");

        equipamentos.forEach(System.out::println);
    }

    private static void solicitarEmprestimo(
            GerenciadorEquipamento equipamentos,
            GerenciadorEmprestimo emprestimos) {

        Usuario usuario = selecionarSolicitante();

        System.out.println("Perfil selecionado: " + usuario.getPerfil());

        consultarEquipamentos(equipamentos);

        String codigo = lerTexto(
                "Código de patrimônio desejado: "
        );

        Equipamento equipamento =
                localizarEquipamento(equipamentos, codigo);

        Emprestimo novo =
                emprestimos.solicitarEmprestimo(usuario, equipamento);

        System.out.println(
                "Solicitação registrada! Situação: " + novo.getSituacao()
        );

        System.out.println(
                "O equipamento foi reservado e aguarda análise do laboratório."
        );
    }

    private static void acompanharSolicitacoes(
            GerenciadorEmprestimo gerenciador) {

        Usuario usuario = selecionarSolicitante();

        List<Emprestimo> lista =
                gerenciador.acompanharSolicitacoes(usuario);

        if (lista.isEmpty()) {

            System.out.println(
                    "Não há solicitações ou empréstimos em andamento para esse usuário."
            );

            return;
        }

        System.out.println("\nSOLICITAÇÕES E EMPRÉSTIMOS EM ANDAMENTO");

        listarEmprestimos(lista);
    }

    private static void consultarHistoricoIndividual(
            GerenciadorEmprestimo gerenciador) {

        Usuario usuario = selecionarSolicitante();

        List<Emprestimo> historico =
                gerenciador.consultarHistorico(usuario);

        if (historico.isEmpty()) {

            System.out.println(
                    "Não existem empréstimos anteriores para esse usuário."
            );

            return;
        }

        System.out.println("\nHISTÓRICO INDIVIDUAL DE EMPRÉSTIMOS");

        listarEmprestimos(historico);
    }

    private static void cadastrarEquipamento(
            GerenciadorEquipamento gerenciador) {

        System.out.println("\nCADASTRO DE EQUIPAMENTO");

        String codigo = lerTexto("Código de patrimônio: ");
        String nome = lerTexto("Nome: ");
        String descricao = lerTexto("Descrição: ");
        String categoria = lerTexto("Categoria: ");

        Equipamento equipamento =
                new Equipamento(codigo, nome, descricao, categoria);

        gerenciador.cadastrarEquipamento(
                RESPONSAVEL_DEMO,
                equipamento
        );

        System.out.println(
                "Equipamento cadastrado com sucesso e definido como DISPONÍVEL."
        );
    }

    private static void consultarMovimentacoes(
            GerenciadorEmprestimo gerenciador) {

        List<Emprestimo> lista =
                gerenciador.consultarMovimentacoesGerais(RESPONSAVEL_DEMO);

        if (lista.isEmpty()) {

            System.out.println(
                    "Ainda não existem movimentações registradas."
            );

            return;
        }

        System.out.println("\nHISTÓRICO GERAL DE MOVIMENTAÇÕES");

        listarEmprestimos(lista);
    }

    private static void analisarSolicitacao(
            GerenciadorEmprestimo gerenciador) {

        List<Emprestimo> pendentes =
                gerenciador.consultarMovimentacoesGerais(RESPONSAVEL_DEMO)
                        .stream()
                        .filter(item ->
                                item.getSituacao()
                                        == SituacaoEmprestimo.AGUARDANDO_ANALISE
                        )
                        .toList();

        Emprestimo selecionado = selecionarEmprestimo(
                pendentes,
                "Solicitações aguardando análise"
        );

        if (selecionado == null) {
            return;
        }

        String resposta = lerTexto("Autorizar empréstimo? (S/N): ");

        boolean aprovar = resposta.equalsIgnoreCase("S");

        gerenciador.analisarSolicitacao(
                RESPONSAVEL_DEMO,
                selecionado,
                aprovar
        );

        System.out.println(
                aprovar
                        ? "Solicitação aprovada. Aguarda confirmação da retirada."
                        : "Solicitação rejeitada. O equipamento voltou a ficar disponível."
        );
    }

    private static void confirmarRetirada(
            GerenciadorEmprestimo gerenciador) {

        List<Emprestimo> aprovados =
                gerenciador.consultarMovimentacoesGerais(RESPONSAVEL_DEMO)
                        .stream()
                        .filter(item ->
                                item.getSituacao()
                                        == SituacaoEmprestimo.APROVADO_AGUARDANDO_RETIRADA
                        )
                        .toList();

        Emprestimo selecionado = selecionarEmprestimo(
                aprovados,
                "Solicitações aprovadas aguardando retirada"
        );

        if (selecionado == null) {
            return;
        }

        gerenciador.confirmarRetirada(
                RESPONSAVEL_DEMO,
                selecionado,
                LocalDate.now()
        );

        System.out.println(
                "Retirada confirmada. Empréstimo ativo até "
                        + selecionado.getPrazoPrevistoDevolucao() + "."
        );
    }

    private static void registrarDevolucao(
            GerenciadorEmprestimo gerenciador) {

        List<Emprestimo> ativos =
                gerenciador.consultarMovimentacoesGerais(RESPONSAVEL_DEMO)
                        .stream()
                        .filter(item ->
                                item.getSituacao() == SituacaoEmprestimo.ATIVO
                        )
                        .toList();

        Emprestimo selecionado = selecionarEmprestimo(
                ativos,
                "Empréstimos ativos"
        );

        if (selecionado == null) {
            return;
        }

        gerenciador.registrarDevolucao(
                RESPONSAVEL_DEMO,
                selecionado,
                LocalDate.now()
        );

        System.out.println(
                "Devolução registrada. Empréstimo finalizado e equipamento disponível."
        );
    }

    private static void cancelarSolicitacao(
            GerenciadorEmprestimo gerenciador) {

        Usuario usuario = selecionarSolicitante();

        List<Emprestimo> lista =
                gerenciador.acompanharSolicitacoes(usuario)
                        .stream()
                        .filter(item ->
                                item.getSituacao()
                                        == SituacaoEmprestimo.AGUARDANDO_ANALISE
                        )
                        .toList();

        Emprestimo selecionado = selecionarEmprestimo(
                lista,
                "Solicitações que podem ser canceladas"
        );

        if (selecionado == null) {
            return;
        }

        gerenciador.cancelarSolicitacao(usuario, selecionado);

        System.out.println(
                "Solicitação cancelada. O equipamento voltou a ficar disponível."
        );
    }

    private static void encaminharParaManutencao(
            GerenciadorEquipamento gerenciador) {

        consultarEquipamentos(gerenciador);

        String codigo = lerTexto(
                "Código do equipamento para manutenção: "
        );

        Equipamento equipamento =
                localizarEquipamento(gerenciador, codigo);

        gerenciador.encaminharParaManutencao(
                RESPONSAVEL_DEMO,
                equipamento
        );

        System.out.println("Equipamento encaminhado para manutenção.");
    }

    private static void concluirManutencao(
            GerenciadorEquipamento gerenciador) {

        List<Equipamento> emManutencao =
                gerenciador.consultarEquipamentos()
                        .stream()
                        .filter(item ->
                                item.getSituacao()
                                        == enums.SituacaoEquipamento.EM_MANUTENCAO
                        )
                        .toList();

        if (emManutencao.isEmpty()) {

            System.out.println(
                    "Não existem equipamentos em manutenção."
            );

            return;
        }

        emManutencao.forEach(System.out::println);

        String codigo = lerTexto(
                "Código do equipamento cuja manutenção foi concluída: "
        );

        Equipamento equipamento =
                localizarEquipamento(gerenciador, codigo);

        gerenciador.concluirManutencao(
                RESPONSAVEL_DEMO,
                equipamento
        );

        System.out.println(
                "Manutenção concluída. Equipamento disponível para novas solicitações."
        );
    }

    private static Usuario selecionarSolicitante() {

        System.out.println(
                "1 - Aluno: " + ALUNO_DEMO.getNomeCompleto()
        );

        System.out.println(
                "2 - Professor: " + PROFESSOR_DEMO.getNomeCompleto()
        );

        int opcao = lerInteiro("Selecione o usuário: ");

        return switch (opcao) {

            case 1 -> ALUNO_DEMO;

            case 2 -> PROFESSOR_DEMO;

            default -> throw new IllegalArgumentException(
                    "Perfil de solicitante inválido."
            );
        };
    }

    private static Equipamento localizarEquipamento(
            GerenciadorEquipamento gerenciador,
            String codigo) {

        return gerenciador.consultarEquipamentos()
                .stream()
                .filter(item ->
                        item.getCodigoPatrimonio().equalsIgnoreCase(codigo)
                )
                .findFirst()
                .orElseThrow(() ->
                        new RegraNegocioException(
                                "Equipamento não encontrado no inventário."
                        )
                );
    }

    private static Emprestimo selecionarEmprestimo(
            List<Emprestimo> lista,
            String titulo) {

        if (lista.isEmpty()) {

            System.out.println(
                    "Não existem registros para esta operação."
            );

            return null;
        }

        System.out.println("\n" + titulo);

        listarEmprestimos(lista);

        int indice = lerInteiro(
                "Digite o número do registro (0 para voltar): "
        );

        if (indice == 0) {
            return null;
        }

        if (indice < 1 || indice > lista.size()) {

            throw new IllegalArgumentException(
                    "Número de registro inválido."
            );
        }

        return lista.get(indice - 1);
    }

    private static void listarEmprestimos(List<Emprestimo> lista) {

        for (int i = 0; i < lista.size(); i++) {

            Emprestimo item = lista.get(i);

            System.out.printf(
                    "%d - %s | Usuário: %s (%s)%n",
                    i + 1,
                    item,
                    item.getUsuario().getNomeCompleto(),
                    item.getUsuario().getMatricula()
            );
        }
    }

    private static int lerInteiro(String mensagem) {

        while (true) {

            System.out.print(mensagem);

            String entrada = SCANNER.nextLine().trim();

            try {

                return Integer.parseInt(entrada);

            } catch (NumberFormatException ex) {

                System.out.println(
                        "Digite um número inteiro válido."
                );
            }
        }
    }

    private static String lerTexto(String mensagem) {

        System.out.print(mensagem);

        String entrada = SCANNER.nextLine().trim();

        if (entrada.isBlank()) {

            throw new IllegalArgumentException(
                    "O campo informado não pode ficar vazio."
            );
        }

        return entrada;
    }
}
