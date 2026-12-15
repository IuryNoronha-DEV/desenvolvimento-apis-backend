
package br.com.techx.aula_sb.exception;

public class AlunoAlreadyExistsException extends RuntimeException {

    public AlunoAlreadyExistsException(String message) {
        super(message);
    }
}
