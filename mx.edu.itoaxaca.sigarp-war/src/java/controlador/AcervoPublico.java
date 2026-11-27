package controlador;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnProyectos;
import logica_negocio.ResumenProyecto;

/** Listas de la página de inicio y del banco de continuación. */
@Named
@ViewScoped
public class AcervoPublico implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

    private List<ResumenProyecto> recientes;
    private List<ResumenProyecto> continuacion;

    public List<ResumenProyecto> getRecientes() {
        if (recientes == null) {
            recientes = lnProyectos.recientes(6);
        }
        return recientes;
    }

    public List<ResumenProyecto> getContinuacion() {
        if (continuacion == null) {
            continuacion = lnProyectos.bancoContinuacion();
        }
        return continuacion;
    }
}
