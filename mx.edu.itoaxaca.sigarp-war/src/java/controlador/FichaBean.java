package controlador;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import logica_negocio.FichaProyecto;
import logica_negocio.LnProyectos;
import logica_negocio.LnValoraciones;
import logica_negocio.NegocioException;

/** Control de vista/publico/proyecto.xhtml: ficha, descarga, valoración y contacto. */
@Named
@ViewScoped
public class FichaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

    @EJB
    private LnValoraciones lnValoraciones;

    private Integer id;
    private FichaProyecto ficha;
    private String error;

    private Integer estrellas;
    private String comentario;

    /** viewAction: carga el proyecto indicado en ?id= */
    public void cargar() {
        if (id == null) {
            error = "No se indicó qué proyecto mostrar.";
            return;
        }
        try {
            ficha = lnProyectos.obtenerFicha(id);
            error = null;
            if (ficha.getMiValoracion() != null) {
                estrellas = (int) ficha.getMiValoracion().getEstrellas();
                comentario = ficha.getMiValoracion().getComentario();
            }
        } catch (NegocioException e) {
            ficha = null;
            error = e.getMessage();
        }
    }

    public String valorar() {
        try {
            lnValoraciones.valorar(id, estrellas, comentario);
            boolean conComentario = comentario != null && !comentario.trim().isEmpty();
            Mensajes.conservar();
            Mensajes.info(conComentario
                    ? "¡Gracias! Tu calificación ya cuenta en el promedio; el comentario se publicará cuando lo apruebe la Oficina de Vinculación."
                    : "¡Gracias! Tu calificación ya cuenta en el promedio.");
            return "/vista/publico/proyecto?faces-redirect=true&id=" + id;
        } catch (NegocioException e) {
            Mensajes.errorEn("formValorar", e.getMessage());
            return null;
        }
    }

    public String getUrlFicha() {
        return Mensajes.urlBase() + "/vista/publico/proyecto.xhtml?id=" + id;
    }

    public String getAsuntoContacto() {
        return ficha == null ? "" : "Consulta sobre tu proyecto de residencia: " + ficha.getProyecto().getTitulo();
    }

    public String mailto(String correo) {
        return "mailto:" + correo + "?subject="
                + URLEncoder.encode(getAsuntoContacto(), StandardCharsets.UTF_8).replace("+", "%20");
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public FichaProyecto getFicha() {
        return ficha;
    }

    public String getError() {
        return error;
    }

    public Integer getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(Integer estrellas) {
        this.estrellas = estrellas;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
