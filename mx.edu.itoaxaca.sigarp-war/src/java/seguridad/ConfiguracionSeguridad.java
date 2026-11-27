package seguridad;

import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.CustomFormAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.LoginToContinue;
import logica_negocio.Roles;

/**
 * Configuración central de seguridad (Jakarta Security).
 *
 * - Mecanismo: formulario propio (vista/acceso/login.xhtml).
 * - LoginToContinue: si alguien sin sesión pide una URL protegida, va al
 *   login y, al autenticarse, regresa a esa URL.
 * - Usuarios y roles: SigarpIdentityStore.
 * - Qué carpeta exige qué rol: WEB-INF/web.xml.
 */
@CustomFormAuthenticationMechanismDefinition(
        loginToContinue = @LoginToContinue(
                loginPage = "/vista/acceso/login.xhtml",
                useForwardToLogin = false,
                errorPage = ""
        )
)
@DeclareRoles({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
@ApplicationScoped
public class ConfiguracionSeguridad {
}
