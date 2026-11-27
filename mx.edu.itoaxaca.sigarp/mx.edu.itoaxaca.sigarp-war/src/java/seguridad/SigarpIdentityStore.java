package seguridad;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import java.util.Collections;
import logica_negocio.LnUsuarios;
import modelo.Usuario;

/**
 * Valida correo + contraseña contra la tabla usuario y le dice al servidor
 * qué rol tiene la persona (columna usuario.rol).
 */
@ApplicationScoped
public class SigarpIdentityStore implements IdentityStore {

    /** Hash de relleno para que un correo inexistente tarde lo mismo en responder. */
    private static final String HASH_RELLENO =
            "PBKDF2WithHmacSHA256:2048:m9VbR3m1l4XjXeEXBI66wHpk4jb8N6kZjFPaG22xxgk=:6qUofk8cQ76AIyXR3HxzFAZCnmiD/SiMgA/w44iykEo=";

    @EJB
    private LnUsuarios lnUsuarios;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    public CredentialValidationResult validate(UsernamePasswordCredential credencial) {
        Usuario usuario = lnUsuarios.buscarActivoPorCorreo(credencial.getCaller());
        char[] password = credencial.getPassword().getValue();

        if (usuario == null) {
            verificarSinExcepcion(password, HASH_RELLENO);
            return CredentialValidationResult.INVALID_RESULT;
        }
        if (!verificarSinExcepcion(password, usuario.getPasswordHash())) {
            return CredentialValidationResult.INVALID_RESULT;
        }
        // Nombre = correo; grupo = rol (ADMIN, DOCENTE o ESTUDIANTE)
        return new CredentialValidationResult(usuario.getCorreo(),
                Collections.singleton(usuario.getRol()));
    }

    private boolean verificarSinExcepcion(char[] password, String hash) {
        try {
            return passwordHash.verify(password, hash);
        } catch (IllegalArgumentException e) {
            return false;   // hash mal formado en la BD
        }
    }
}
