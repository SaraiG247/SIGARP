package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnValoraciones;
import logica_negocio.NegocioException;
import modelo.Valoracion;

/** Control de vista/administracion/moderacion.xhtml. */
@Named
@ViewScoped
public class AdmModeracion implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnValoraciones lnValoraciones;

    private List<Valoracion> pendientes;

    @PostConstruct
    public void init() {
        pendientes = lnValoraciones.pendientes();
    }

    public void aprobar(Valoracion v) {
        moderar(v, true);
    }

    public void rechazar(Valoracion v) {
        moderar(v, false);
    }

    private void moderar(Valoracion v, boolean aprobar) {
        try {
            lnValoraciones.moderar(v.getIdValoracion(), aprobar);
            Mensajes.info(aprobar ? "Comentario publicado." : "Comentario rechazado; no se mostrará ni contará en el promedio.");
            init();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public List<Valoracion> getPendientes() {
        return pendientes;
    }
}
