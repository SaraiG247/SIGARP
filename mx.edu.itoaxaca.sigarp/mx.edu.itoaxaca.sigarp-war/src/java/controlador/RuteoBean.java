package controlador;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import logica_negocio.Roles;

/**
 * Enrutamiento interno por rol (lo usa vista/acceso/panel.xhtml).
 * Decide A DÓNDE ir; quién PUEDE entrar lo garantiza web.xml.
 */
@Named
@RequestScoped
public class RuteoBean {

    @Inject
    private ExternalContext externalContext;

    public String irAInicioSegunRol() {
        if (externalContext.isUserInRole(Roles.ADMIN)) {
            return "/vista/administracion/inicio?faces-redirect=true";
        }
        if (externalContext.isUserInRole(Roles.DOCENTE)) {
            return "/vista/docente/inicio?faces-redirect=true";
        }
        if (externalContext.isUserInRole(Roles.ESTUDIANTE)) {
            return "/vista/estudiante/inicio?faces-redirect=true";
        }
        return "/vista/error/403?faces-redirect=true";
    }
}
