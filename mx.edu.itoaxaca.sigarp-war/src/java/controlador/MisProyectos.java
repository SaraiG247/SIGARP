package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnProyectos;
import logica_negocio.NegocioException;
import logica_negocio.ResumenProyecto;
import modelo.Proyecto;

/** Control de vista/estudiante/mis-proyectos.xhtml. */
@Named
@ViewScoped
public class MisProyectos implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

    private List<ResumenProyecto> proyectos;

    private Integer idSeleccionado;
    private String tituloSeleccionado;
    private String propuesta;

    @PostConstruct
    public void init() {
        proyectos = lnProyectos.misProyectos();
    }

    /** Abre el diálogo para ofrecer el proyecto en el banco de continuación. */
    public void prepararContinuacion(Proyecto p) {
        idSeleccionado = p.getIdProyecto();
        tituloSeleccionado = p.getTitulo();
        propuesta = p.getPropuestaContinuacion();
    }

    public void ofrecerContinuacion() {
        try {
            lnProyectos.cambiarContinuacion(idSeleccionado, true, propuesta);
            Mensajes.info("«" + tituloSeleccionado + "» ya aparece en el banco de continuación.");
            init();
        } catch (NegocioException e) {
            Mensajes.errorEn("formContinuacion", e.getMessage());
        }
    }

    public void retirarContinuacion(Proyecto p) {
        try {
            lnProyectos.cambiarContinuacion(p.getIdProyecto(), false, null);
            Mensajes.info("«" + p.getTitulo() + "» se retiró del banco de continuación.");
            init();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public List<ResumenProyecto> getProyectos() {
        return proyectos;
    }

    public String getTituloSeleccionado() {
        return tituloSeleccionado;
    }

    public String getPropuesta() {
        return propuesta;
    }

    public void setPropuesta(String propuesta) {
        this.propuesta = propuesta;
    }
}
