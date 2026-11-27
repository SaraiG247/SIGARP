package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnBitacora;
import logica_negocio.LnEstadisticas;
import modelo.Bitacora;

/** Control de vista/administracion/inicio.xhtml: indicadores y actividad reciente. */
@Named
@ViewScoped
public class PanelAdmin implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnEstadisticas lnEstadisticas;

    @EJB
    private LnBitacora lnBitacora;

    private long[] resumen;
    private List<Bitacora> actividad;

    @PostConstruct
    public void init() {
        resumen = lnEstadisticas.resumenAdministracion();
        actividad = lnBitacora.listar(8);
    }

    public long getProyectos() {
        return resumen[0];
    }

    public long getPendientes() {
        return resumen[1];
    }

    public long getUsuarios() {
        return resumen[2];
    }

    public long getEmpresas() {
        return resumen[3];
    }

    public List<Bitacora> getActividad() {
        return actividad;
    }
}
