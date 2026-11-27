package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import logica_negocio.Conteo;
import logica_negocio.LnEstadisticas;
import logica_negocio.NegocioException;

/** Control de vista/docente/estadisticas.xhtml: gráficas filtradas por periodo y área. */
@Named
@ViewScoped
public class Estadisticas implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnEstadisticas lnEstadisticas;

    private Integer desde;
    private Integer hasta;
    private Integer idArea;

    private long total;
    private List<Conteo> tecnologias = new ArrayList<>();
    private List<Conteo> empresas = new ArrayList<>();
    private List<Conteo> areas = new ArrayList<>();
    private List<Conteo> anios = new ArrayList<>();
    private List<Conteo> metodologias = new ArrayList<>();

    @PostConstruct
    public void init() {
        aplicar();
    }

    public void aplicar() {
        try {
            total = lnEstadisticas.totalProyectos(desde, hasta, idArea);
            tecnologias = lnEstadisticas.tecnologias(desde, hasta, idArea);
            empresas = lnEstadisticas.empresas(desde, hasta, idArea);
            areas = lnEstadisticas.areas(desde, hasta, idArea);
            anios = lnEstadisticas.porAnio(desde, hasta, idArea);
            metodologias = lnEstadisticas.metodologias(desde, hasta, idArea);
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public void limpiar() {
        desde = null;
        hasta = null;
        idArea = null;
        aplicar();
    }

    public long getTotal() {
        return total;
    }

    public List<Conteo> getTecnologias() {
        return tecnologias;
    }

    public List<Conteo> getEmpresas() {
        return empresas;
    }

    public List<Conteo> getAreas() {
        return areas;
    }

    public List<Conteo> getAnios() {
        return anios;
    }

    public List<Conteo> getMetodologias() {
        return metodologias;
    }

    public Integer getDesde() {
        return desde;
    }

    public void setDesde(Integer desde) {
        this.desde = desde;
    }

    public Integer getHasta() {
        return hasta;
    }

    public void setHasta(Integer hasta) {
        this.hasta = hasta;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }
}
