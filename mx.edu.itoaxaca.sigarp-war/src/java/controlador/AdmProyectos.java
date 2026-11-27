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

/** Control de vista/administracion/proyectos.xhtml: lista, edición y eliminación. */
@Named
@ViewScoped
public class AdmProyectos implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

    private List<ResumenProyecto> proyectos;
    private List<ResumenProyecto> filtrados;

    @PostConstruct
    public void init() {
        proyectos = lnProyectos.listarTodos();
    }

    public void eliminar(Proyecto p) {
        try {
            lnProyectos.eliminar(p.getIdProyecto());
            Mensajes.info("Se eliminó «" + p.getTitulo() + "» y sus archivos.");
            init();
            filtrados = null;
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public void alternarContinuacion(Proyecto p) {
        try {
            if (p.getDisponibleContinuacion()) {
                lnProyectos.cambiarContinuacion(p.getIdProyecto(), false, null);
                Mensajes.info("«" + p.getTitulo() + "» se retiró del banco de continuación.");
            } else {
                lnProyectos.cambiarContinuacion(p.getIdProyecto(), true, p.getPropuestaContinuacion());
                Mensajes.info("«" + p.getTitulo() + "» se agregó al banco de continuación.");
            }
            init();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage() + " Edita el proyecto para escribir la propuesta.");
        }
    }

    public List<ResumenProyecto> getProyectos() {
        return proyectos;
    }

    public List<ResumenProyecto> getFiltrados() {
        return filtrados;
    }

    public void setFiltrados(List<ResumenProyecto> filtrados) {
        this.filtrados = filtrados;
    }
}
