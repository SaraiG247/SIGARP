package controlador;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import java.io.Serializable;
import java.security.Principal;
import logica_negocio.LnUsuarios;
import logica_negocio.Roles;
import modelo.Usuario;

/**
 * Datos del usuario con sesión iniciada (nombre, rol) para las páginas y
 * para decidir qué opciones del menú se ven.
 */
@Named
@SessionScoped
public class SesionBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnUsuarios lnUsuarios;

    private Usuario usuario;

    public boolean isAutenticado() {
        return principal() != null;
    }

    public boolean isAdmin() {
        return contexto().isUserInRole(Roles.ADMIN);
    }

    public boolean isDocente() {
        return contexto().isUserInRole(Roles.DOCENTE);
    }

    public boolean isEstudiante() {
        return contexto().isUserInRole(Roles.ESTUDIANTE);
    }

    public Usuario getUsuario() {
        Principal p = principal();
        if (p == null) {
            usuario = null;
        } else if (usuario == null || !usuario.getCorreo().equalsIgnoreCase(p.getName())) {
            usuario = lnUsuarios.buscarActivoPorCorreo(p.getName());
        }
        return usuario;
    }
    
        /** Clase CSS para resaltar en el menú la opción de la página actual. */
    public String activo(String ruta) {
        String vista = vistaActual();
        return vista != null && vista.equals(ruta + ".xhtml") ? "sg-menu-activo" : "";
    }

    /** "Mi panel" se resalta en la página de inicio de cada rol. */
    public String getActivoInicio() {
        String vista = vistaActual();
        return vista != null && vista.endsWith("/inicio.xhtml") ? "sg-menu-activo" : "";
    }

    private String vistaActual() {
        FacesContext fc = FacesContext.getCurrentInstance();
        return fc == null || fc.getViewRoot() == null ? null : fc.getViewRoot().getViewId();
    }

    /** Vuelve a leer el usuario de la BD (por ejemplo, tras cambiar la contraseña). */
    public void refrescar() {
        usuario = null;
    }

    public String getNombre() {
        Usuario u = getUsuario();
        return u != null ? u.getNombre() : "";
    }

    public String getRolEtiqueta() {
        Usuario u = getUsuario();
        return u != null ? Roles.etiqueta(u.getRol()) : "";
    }

    public boolean isDebeCambiarPassword() {
        Usuario u = getUsuario();
        return u != null && u.getDebeCambiarPassword();
    }

    public String cerrarSesion() throws ServletException {
        ExternalContext ec = contexto();
        ((HttpServletRequest) ec.getRequest()).logout();
        ec.invalidateSession();
        return "/index?faces-redirect=true";
    }

    private Principal principal() {
        return contexto().getUserPrincipal();
    }

    private ExternalContext contexto() {
        return FacesContext.getCurrentInstance().getExternalContext();
    }
}
