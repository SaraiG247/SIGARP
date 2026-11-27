package controlador;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import logica_negocio.LnUsuarios;
import logica_negocio.NegocioException;
import logica_negocio.PoliticaPassword;
import seguridad.FiltroCambioPassword;

/** Control de vista/acceso/cambiar-password.xhtml. */
@Named
@RequestScoped
public class AdmPassword {

    @EJB
    private LnUsuarios lnUsuarios;

    @Inject
    private SesionBean sesionBean;

    @Inject
    private ExternalContext externalContext;

    @Inject
    private RuteoBean ruteoBean;

    private String actual;
    private String nueva;
    private String confirmar;

    public String cambiar() {
        if (nueva == null || !nueva.equals(confirmar)) {
            Mensajes.error("La nueva contraseña y su confirmación no coinciden.");
            return null;
        }
        try {
            lnUsuarios.cambiarPassword(actual, nueva);
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
            return null;
        }
        // Ya no es temporal: el filtro deja pasar a las áreas privadas
        externalContext.getSessionMap().put(FiltroCambioPassword.ATRIBUTO, Boolean.FALSE);
        sesionBean.refrescar();
        externalContext.getFlash().setKeepMessages(true);
        Mensajes.info("Tu contraseña se cambió correctamente.");
        return ruteoBean.irAInicioSegunRol();   // directo a su panel (el mensaje sobrevive una redirección)
    }

    public String getPolitica() {
        return PoliticaPassword.DESCRIPCION;
    }

    public String getActual() {
        return actual;
    }

    public void setActual(String actual) {
        this.actual = actual;
    }

    public String getNueva() {
        return nueva;
    }

    public void setNueva(String nueva) {
        this.nueva = nueva;
    }

    public String getConfirmar() {
        return confirmar;
    }

    public void setConfirmar(String confirmar) {
        this.confirmar = confirmar;
    }
}
