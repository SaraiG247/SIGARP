package logica_negocio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Todo lo que se captura al registrar o editar un proyecto. */
public class FormProyecto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idProyecto;
    private String titulo;
    private String resumen;
    private Integer anio;
    private String periodo;
    private String metodologia;
    private String enlaceRepositorio;
    private boolean empresaNueva;
    private Integer idEmpresa;
    private String nombreEmpresa;
    private String sectorEmpresa;
    private Integer idArea;
    private Integer idDocente;
    private List<Integer> idsTecnologias = new ArrayList<>();
    private List<Integer> idsEtiquetas = new ArrayList<>();
    private String etiquetasNuevas;
    private String nivelConfidencialidad = "PUBLICO";
    private boolean disponibleContinuacion;
    private String propuestaContinuacion;
    private List<AutorForm> autores = new ArrayList<>();
    private List<ArchivoForm> archivos = new ArrayList<>();

    public Integer getIdProyecto() {
        return idProyecto;
    }

    public void setIdProyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getMetodologia() {
        return metodologia;
    }

    public void setMetodologia(String metodologia) {
        this.metodologia = metodologia;
    }

    public String getEnlaceRepositorio() {
        return enlaceRepositorio;
    }

    public void setEnlaceRepositorio(String enlaceRepositorio) {
        this.enlaceRepositorio = enlaceRepositorio;
    }

    public boolean isEmpresaNueva() {
        return empresaNueva;
    }

    public void setEmpresaNueva(boolean empresaNueva) {
        this.empresaNueva = empresaNueva;
    }

    public Integer getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public String getSectorEmpresa() {
        return sectorEmpresa;
    }

    public void setSectorEmpresa(String sectorEmpresa) {
        this.sectorEmpresa = sectorEmpresa;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }

    public Integer getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(Integer idDocente) {
        this.idDocente = idDocente;
    }

    public List<Integer> getIdsTecnologias() {
        return idsTecnologias;
    }

    public void setIdsTecnologias(List<Integer> idsTecnologias) {
        this.idsTecnologias = idsTecnologias;
    }

    public List<Integer> getIdsEtiquetas() {
        return idsEtiquetas;
    }

    public void setIdsEtiquetas(List<Integer> idsEtiquetas) {
        this.idsEtiquetas = idsEtiquetas;
    }

    public String getEtiquetasNuevas() {
        return etiquetasNuevas;
    }

    public void setEtiquetasNuevas(String etiquetasNuevas) {
        this.etiquetasNuevas = etiquetasNuevas;
    }

    public String getNivelConfidencialidad() {
        return nivelConfidencialidad;
    }

    public void setNivelConfidencialidad(String nivelConfidencialidad) {
        this.nivelConfidencialidad = nivelConfidencialidad;
    }

    public boolean isDisponibleContinuacion() {
        return disponibleContinuacion;
    }

    public void setDisponibleContinuacion(boolean disponibleContinuacion) {
        this.disponibleContinuacion = disponibleContinuacion;
    }

    public String getPropuestaContinuacion() {
        return propuestaContinuacion;
    }

    public void setPropuestaContinuacion(String propuestaContinuacion) {
        this.propuestaContinuacion = propuestaContinuacion;
    }

    public List<AutorForm> getAutores() {
        return autores;
    }

    public void setAutores(List<AutorForm> autores) {
        this.autores = autores;
    }

    public List<ArchivoForm> getArchivos() {
        return archivos;
    }

    public void setArchivos(List<ArchivoForm> archivos) {
        this.archivos = archivos;
    }
}
