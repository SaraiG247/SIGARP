package logica_negocio;

import jakarta.ejb.ApplicationException;

/**
 * Error de una regla de negocio (correo repetido, contraseña débil, etc.).
 * El mensaje se muestra tal cual al usuario. rollback = true deshace
 * cualquier cambio en la base de datos de esa operación.
 */
@ApplicationException(rollback = true)
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
