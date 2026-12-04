package br.ufersa.campeonatos.exception;

/**
 * Lançada quando uma operação viola uma regra de negócio (RN01 a RN06)
 * ou uma transição de estado inválida do campeonato.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
