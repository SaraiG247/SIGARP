package controlador;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;

/** Utilidades pequeñas que comparten los beans. */
final class Mensajes {

    private Mensajes() {
    }

    static void info(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, texto, null));
    }

    /** Muestra el error y marca la petición como fallida (el diálogo no se cierra). */
    static void error(String texto) {
        FacesContext fc = FacesContext.getCurrentInstance();
        fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
        fc.validationFailed();
    }

    /** Error que solo se muestra en el p:messages de un formulario (no en el growl global). */
    static void errorEn(String clientId, String texto) {
        FacesContext fc = FacesContext.getCurrentInstance();
        fc.addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
        fc.validationFailed();
    }

    /**
     * Dirección del login para los correos. Se toma del parámetro
     * sigarp.URL_BASE de web.xml; si no existe, se arma con la petición actual.
     */
    static String urlLogin() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        String base = ec.getInitParameter("sigarp.URL_BASE");
        if (base == null || base.trim().isEmpty()) {
            base = ec.getRequestScheme() + "://" + ec.getRequestServerName() + ":"
                    + ec.getRequestServerPort() + ec.getRequestContextPath();
        }
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/vista/acceso/login.xhtml";
    }
}
