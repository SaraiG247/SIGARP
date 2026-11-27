package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnCatalogos;
import logica_negocio.NegocioException;
import modelo.Area;
import modelo.Docente;
import modelo.Empresa;
import modelo.Etiqueta;
import modelo.Tecnologia;

/**
 * Control de vista/administracion/catalogos.xhtml: áreas, empresas,
 * tecnologías, etiquetas y docentes. Un solo diálogo sirve para todos.
 */
@Named
@ViewScoped
public class AdmCatalogos implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnCatalogos lnCatalogos;

    private List<Area> areas;
    private List<Empresa> empresas;
    private List<Tecnologia> tecnologias;
    private List<Etiqueta> etiquetas;
    private List<Docente> docentes;

    // Diálogo
    private String tipo;
    private Integer id;
    private String nombre;
    private String extra;

    @PostConstruct
    public void init() {
        areas = lnCatalogos.listarAreas();
        empresas = lnCatalogos.listarEmpresas();
        tecnologias = lnCatalogos.listarTecnologias();
        etiquetas = lnCatalogos.listarEtiquetas();
        docentes = lnCatalogos.listarDocentes();
    }

    public void nuevo(String tipo) {
        this.tipo = tipo;
        id = null;
        nombre = null;
        extra = null;
    }

    public void editarArea(Area a) {
        abrir("area", a.getIdArea(), a.getNombre(), null);
    }

    public void editarEmpresa(Empresa e) {
        abrir("empresa", e.getIdEmpresa(), e.getNombre(), e.getSector());
    }

    public void editarTecnologia(Tecnologia t) {
        abrir("tecnologia", t.getIdTecnologia(), t.getNombre(), null);
    }

    public void editarEtiqueta(Etiqueta e) {
        abrir("etiqueta", e.getIdEtiqueta(), e.getNombre(), null);
    }

    public void editarDocente(Docente d) {
        abrir("docente", d.getIdDocente(), d.getNombre(), d.getCorreo());
    }

    private void abrir(String tipo, Integer id, String nombre, String extra) {
        this.tipo = tipo;
        this.id = id;
        this.nombre = nombre;
        this.extra = extra;
    }

    public void guardar() {
        try {
            switch (tipo) {
                case "area":
                    lnCatalogos.guardarArea(id, nombre);
                    break;
                case "empresa":
                    lnCatalogos.guardarEmpresa(id, nombre, extra);
                    break;
                case "tecnologia":
                    lnCatalogos.guardarTecnologia(id, nombre);
                    break;
                case "etiqueta":
                    lnCatalogos.guardarEtiqueta(id, nombre);
                    break;
                case "docente":
                    lnCatalogos.guardarDocente(id, nombre, extra);
                    break;
                default:
                    return;
            }
            Mensajes.info(getTituloTipo() + (id == null ? " agregado(a)." : " actualizado(a)."));
            init();
        } catch (NegocioException e) {
            Mensajes.errorEn("formCatalogo", e.getMessage());
        }
    }

    public void eliminar(String tipo, Integer id) {
        try {
            switch (tipo) {
                case "area":
                    lnCatalogos.eliminarArea(id);
                    break;
                case "empresa":
                    lnCatalogos.eliminarEmpresa(id);
                    break;
                case "tecnologia":
                    lnCatalogos.eliminarTecnologia(id);
                    break;
                case "etiqueta":
                    lnCatalogos.eliminarEtiqueta(id);
                    break;
                case "docente":
                    lnCatalogos.eliminarDocente(id);
                    break;
                default:
                    return;
            }
            Mensajes.info("Registro eliminado.");
            init();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public String getTituloTipo() {
        if (tipo == null) {
            return "";
        }
        switch (tipo) {
            case "area":
                return "Área";
            case "empresa":
                return "Empresa";
            case "tecnologia":
                return "Tecnología";
            case "etiqueta":
                return "Etiqueta";
            case "docente":
                return "Docente";
            default:
                return "";
        }
    }

    public String getEtiquetaExtra() {
        if ("empresa".equals(tipo)) {
            return "Sector (opcional)";
        }
        if ("docente".equals(tipo)) {
            return "Correo (opcional)";
        }
        return null;
    }

    public int getMaximoNombre() {
        if ("empresa".equals(tipo)) {
            return 150;
        }
        if ("area".equals(tipo)) {
            return 100;
        }
        if ("tecnologia".equals(tipo)) {
            return 80;
        }
        if ("etiqueta".equals(tipo)) {
            return 60;
        }
        return 120;
    }

    public List<Area> getAreas() {
        return areas;
    }

    public List<Empresa> getEmpresas() {
        return empresas;
    }

    public List<Tecnologia> getTecnologias() {
        return tecnologias;
    }

    public List<Etiqueta> getEtiquetas() {
        return etiquetas;
    }

    public List<Docente> getDocentes() {
        return docentes;
    }

    public String getTipo() {
        return tipo;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getExtra() {
        return extra;
    }

    public void setExtra(String extra) {
        this.extra = extra;
    }
}
