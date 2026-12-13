package cl.duoc.serviciostecnicos.exception;

public class ValidacionException extends RuntimeException {
    private static final long serialVersionUID=1L;

    public ValidacionException(String mensaje) {super(mensaje);}

    public ValidacionException(String mensaje, Throwable cause) {super(mensaje, cause);}

}
