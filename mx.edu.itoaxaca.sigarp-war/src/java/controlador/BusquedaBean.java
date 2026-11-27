package controlador;

import acceso_datos.FiltroProyecto;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import logica_negocio.LnProyectos;
import logica_negocio.ResumenProyecto;

/** Control de vista/publico/explorar.xhtml: búsqueda con filtros combinados y etiquetas. */
@Named
@ViewScoped
public class BusquedaBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

    private FiltroProyecto filtro = new FiltroProyecto();
    private Integer etiquetaUrl;
    private List<ResumenProyecto> resultados = new ArrayList<>();
    private boolean buscado;

    /** viewAction: se ejecuta al abrir la página (con ?q= o ?etiqueta= si vienen en la URL). */
    public void iniciar() {
        if (etiquetaUrl != null && !filtro.getIdsEtiquetas().contains(etiquetaUrl)) {
            filtro.getIdsEtiquetas().add(etiquetaUrl);
        }
        buscar();
    }

    public void buscar() {
        if (filtro.getTexto() != null && filtro.getTexto().trim().length() > 100) {
            Mensajes.error("La búsqueda admite como máximo 100 caracteres.");
            return;
        }
        resultados = lnProyectos.buscar(filtro);
        buscado = true;
    }

    public void limpiar() {
        filtro = new FiltroProyecto();
        etiquetaUrl = null;
        buscar();
    }

    public boolean isHayFiltros() {
        return (filtro.getTexto() != null && !filtro.getTexto().trim().isEmpty())
                || filtro.getAnio() != null || filtro.getIdArea() != null || filtro.getIdTecnologia() != null
                || filtro.getIdEmpresa() != null || filtro.getIdDocente() != null
                || !filtro.getIdsEtiquetas().isEmpty();
    }

    public FiltroProyecto getFiltro() {
        return filtro;
    }

    public Integer getEtiquetaUrl() {
        return etiquetaUrl;
    }

    public void setEtiquetaUrl(Integer etiquetaUrl) {
        this.etiquetaUrl = etiquetaUrl;
    }

    public List<ResumenProyecto> getResultados() {
        return resultados;
    }

    public boolean isBuscado() {
        return buscado;
    }
}
