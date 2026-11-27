package seguridad;

import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import logica_negocio.LnUsuarios;
import modelo.Usuario;

/**
 * Si el usuario entró con una contraseña TEMPORAL, no lo deja usar las áreas
 * privadas hasta que la cambie: lo manda a vista/acceso/cambiar-password.xhtml.
 *
 * Se revisa la BD una sola vez por sesión; el resultado queda en la sesión.
 */
@WebFilter(urlPatterns = {"/vista/administracion/*", "/vista/docente/*", "/vista/estudiante/*"})
public class FiltroCambioPassword implements Filter {

    /** Atributo de sesión: Boolean.TRUE = debe cambiar la contraseña. */
    public static final String ATRIBUTO = "sigarp.debeCambiarPassword";

    @EJB
    private LnUsuarios lnUsuarios;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;

        if (request.getUserPrincipal() != null) {
            HttpSession sesion = request.getSession();
            Boolean debe = (Boolean) sesion.getAttribute(ATRIBUTO);
            if (debe == null) {
                Usuario u = lnUsuarios.buscarActivoPorCorreo(request.getUserPrincipal().getName());
                debe = u != null && Boolean.TRUE.equals(u.getDebeCambiarPassword());
                sesion.setAttribute(ATRIBUTO, debe);
            }
            if (debe) {
                ((HttpServletResponse) res).sendRedirect(
                        request.getContextPath() + "/vista/acceso/cambiar-password.xhtml");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
