package controlador;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;

/** Utilidades de mensajes y direcciones que comparten los beans. */
final class Mensajes {

    private Mensajes() {
    }

    static void info(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, texto, null));
    }

    /** Muestra el error y marca la petición como fallida (los diálogos no se cierran). */
    static void error(String texto) {
        FacesContext fc = FacesContext.getCurrentInstance();
        fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
        fc.validationFailed();
    }

    /** Error ligado a un componente (se ve en su p:message o p:messages). */
    static void errorEn(String clientId, String texto) {
        FacesContext fc = FacesContext.getCurrentInstance();
        fc.addMessage(clientId, new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
        fc.validationFailed();
    }

    /** Conserva los mensajes después de una redirección. */
    static void conservar() {
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
    }

    /** Dirección base del sistema (parámetro sigarp.URL_BASE de web.xml o la de la petición). */
    static String urlBase() {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        String base = ec.getInitParameter("sigarp.URL_BASE");
        if (base == null || base.trim().isEmpty()) {
            base = ec.getRequestScheme() + "://" + ec.getRequestServerName() + ":"
                    + ec.getRequestServerPort() + ec.getRequestContextPath();
        }
        base = base.trim();
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    static String urlLogin() {
        return urlBase() + "/vista/acceso/login.xhtml";
    }
}
