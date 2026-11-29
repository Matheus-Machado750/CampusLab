public class Main {

    public static void main(String[] args) {

        // Dados utilizados na simulação
        boolean usuarioAtivo = true;
        boolean possuiEmprestimoAtrasado = false;
        boolean equipamentoDisponivel = true;

        int emprestimosSimultaneos = 1;
        final int LIMITE_EMPRESTIMOS = 2;

        // Validação das condições para solicitar um empréstimo
        boolean solicitacaoValida = usuarioAtivo && !possuiEmprestimoAtrasado && emprestimosSimultaneos < LIMITE_EMPRESTIMOS && equipamentoDisponivel;

        System.out.println("===== CamusLab =====");
        System.out.println("Simulação de solicitação de empréstimo\n");

        System.out.println("Usuário ativo: " + usuarioAtivo);
        System.out.println("Possui empréstimo atrasado: " + possuiEmprestimoAtrasado);
        System.out.println("Empréstimos simultâneos: " + emprestimosSimultaneos);
        System.out.println("Equipamento disponível: " + equipamentoDisponivel);

        System.out.println("\n===== RESULTADO =====");

        if (solicitacaoValida) {
            System.out.println("Solicitação permitida!");
            System.out.println("Empréstimo registrado e aguardando análise.");
        } else if (!usuarioAtivo) {
            System.out.println("Solicitação negada: usuário inativo.");
        } else if (possuiEmprestimoAtrasado) {
            System.out.println("Solicitação negada: existe empréstimo em atraso.");
        } else if (emprestimosSimultaneos >= LIMITE_EMPRESTIMOS) {
            System.out.println("Solicitação negada: limite de empréstimos atingido.");
        } else if (!equipamentoDisponivel) {
            System.out.println("Solicitação negada: equipamento indisponível.");
        }
    }
}