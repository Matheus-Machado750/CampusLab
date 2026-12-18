package exception;

// Exceção lançada quando uma operação viola uma regra de negócio do CampusLab.

public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
