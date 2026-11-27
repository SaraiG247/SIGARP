package controlador;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.ArrayList;
import java.util.List;
import logica_negocio.LnCatalogos;
import logica_negocio.LnProyectos;
import logica_negocio.Validaciones;
import modelo.Area;
import modelo.Docente;
import modelo.Empresa;
import modelo.Etiqueta;
import modelo.Tecnologia;

/** Listas para los menús desplegables (filtros y formularios). */
@Named
@RequestScoped
public class Catalogos {

    @EJB
    private LnCatalogos lnCatalogos;

    @EJB
    private LnProyectos lnProyectos;

    private List<Area> areas;
    private List<Empresa> empresas;
    private List<Tecnologia> tecnologias;
    private List<Etiqueta> etiquetas;
    private List<Docente> docentes;
    private List<Integer> aniosConProyectos;

    public List<Area> getAreas() {
        if (areas == null) {
            areas = lnCatalogos.listarAreas();
        }
        return areas;
    }

    public List<Empresa> getEmpresas() {
        if (empresas == null) {
            empresas = lnCatalogos.listarEmpresas();
        }
        return empresas;
    }

    public List<Tecnologia> getTecnologias() {
        if (tecnologias == null) {
            tecnologias = lnCatalogos.listarTecnologias();
        }
        return tecnologias;
    }

    public List<Etiqueta> getEtiquetas() {
        if (etiquetas == null) {
            etiquetas = lnCatalogos.listarEtiquetas();
        }
        return etiquetas;
    }

    public List<Docente> getDocentes() {
        if (docentes == null) {
            docentes = lnCatalogos.listarDocentes();
        }
        return docentes;
    }

    /** Años que sí tienen proyectos (para el filtro de búsqueda). */
    public List<Integer> getAniosConProyectos() {
        if (aniosConProyectos == null) {
            aniosConProyectos = new ArrayList<>();
            for (Short a : lnProyectos.aniosRegistrados()) {
                aniosConProyectos.add(a.intValue());
            }
        }
        return aniosConProyectos;
    }

    /** Del año actual hacia atrás hasta el año mínimo (para formularios y estadísticas). */
    public List<Integer> getAnios() {
        List<Integer> r = new ArrayList<>();
        for (int a = Validaciones.anioActual(); a >= Validaciones.ANIO_MINIMO; a--) {
            r.add(a);
        }
        return r;
    }

    public String nivel(String nivel) {
        return LnProyectos.nivelTexto(nivel);
    }

    public String tipoArchivo(String tipo) {
        return LnProyectos.tipoTexto(tipo);
    }

    public String getRegexCorreo() {
        return Validaciones.REGEX_CORREO;
    }

    public String getRegexNumControl() {
        return Validaciones.REGEX_NUM_CONTROL;
    }

    public String getRegexTelefono() {
        return Validaciones.REGEX_TELEFONO;
    }

    public String getRegexNombre() {
        return Validaciones.REGEX_NOMBRE;
    }

    public String getRegexUrl() {
        return Validaciones.REGEX_URL;
    }
}
