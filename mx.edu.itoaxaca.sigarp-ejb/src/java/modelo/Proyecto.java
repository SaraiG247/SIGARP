package modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "proyecto")
@NamedQueries({
    @NamedQuery(name = "Proyecto.findAll", query = "SELECT p FROM Proyecto p ORDER BY p.fechaRegistro DESC"),
    @NamedQuery(name = "Proyecto.findByIdProyecto", query = "SELECT p FROM Proyecto p WHERE p.idProyecto = :idProyecto"),
    @NamedQuery(name = "Proyecto.findByAnio", query = "SELECT p FROM Proyecto p WHERE p.anio = :anio"),
    @NamedQuery(name = "Proyecto.findContinuacion", query = "SELECT p FROM Proyecto p WHERE p.disponibleContinuacion = true ORDER BY p.anio DESC, p.titulo")})
public class Proyecto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_proyecto")
    private Integer idProyecto;

    @Basic(optional = false)
    @NotNull
    @Size(min = 10, max = 250)
    @Column(name = "titulo")
    private String titulo;

    @Basic(optional = false)
    @NotNull
    @Size(min = 50, max = 5000)
    @Column(name = "resumen")
    private String resumen;

    @Basic(optional = false)
    @NotNull
    @Column(name = "anio")
    private short anio;

    @Size(max = 7)
    @Column(name = "periodo")
    private String periodo;

    @Size(max = 100)
    @Column(name = "metodologia")
    private String metodologia;

    @Size(max = 300)
    @Column(name = "enlace_repositorio")
    private String enlaceRepositorio;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 12)
    @Column(name = "nivel_confidencialidad")
    private String nivelConfidencialidad;

    @Basic(optional = false)
    @NotNull
    @Column(name = "disponible_continuacion")
    private boolean disponibleContinuacion;

    @Size(max = 2000)
    @Column(name = "propuesta_continuacion")
    private String propuestaContinuacion;

    @Basic(optional = false)
    @NotNull
    @Column(name = "fecha_registro")
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaRegistro;

    @JoinColumn(name = "id_empresa", referencedColumnName = "id_empresa")
    @ManyToOne(optional = false)
    private Empresa idEmpresa;

    @JoinColumn(name = "id_area", referencedColumnName = "id_area")
    @ManyToOne(optional = false)
    private Area idArea;

    @JoinColumn(name = "id_docente_asesor", referencedColumnName = "id_docente")
    @ManyToOne
    private Docente idDocenteAsesor;

    @JoinColumn(name = "registrado_por", referencedColumnName = "id_usuario")
    @ManyToOne(optional = false)
    private Usuario registradoPor;

    @JoinTable(name = "proyecto_tecnologia", joinColumns = {
        @JoinColumn(name = "id_proyecto", referencedColumnName = "id_proyecto")}, inverseJoinColumns = {
        @JoinColumn(name = "id_tecnologia", referencedColumnName = "id_tecnologia")})
    @ManyToMany
    @OrderBy("nombre")
    private List<Tecnologia> tecnologiaList = new ArrayList<>();

    @JoinTable(name = "proyecto_etiqueta", joinColumns = {
        @JoinColumn(name = "id_proyecto", referencedColumnName = "id_proyecto")}, inverseJoinColumns = {
        @JoinColumn(name = "id_etiqueta", referencedColumnName = "id_etiqueta")})
    @ManyToMany
    @OrderBy("nombre")
    private List<Etiqueta> etiquetaList = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idProyecto", orphanRemoval = true)
    @OrderBy("idAutor")
    private List<Autor> autorList = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "idProyecto", orphanRemoval = true)
    @OrderBy("tipo, nombreOriginal")
    private List<Archivo> archivoList = new ArrayList<>();

    @OneToMany(cascade = CascadeType.REMOVE, mappedBy = "idProyecto")
    private List<Valoracion> valoracionList = new ArrayList<>();

    public Proyecto() {
    }

    public Proyecto(Integer idProyecto) {
        this.idProyecto = idProyecto;
    }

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

    public short getAnio() {
        return anio;
    }

    public void setAnio(short anio) {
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

    public String getNivelConfidencialidad() {
        return nivelConfidencialidad;
    }

    public void setNivelConfidencialidad(String nivelConfidencialidad) {
        this.nivelConfidencialidad = nivelConfidencialidad;
    }

    public boolean getDisponibleContinuacion() {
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

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Empresa getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Empresa idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Area getIdArea() {
        return idArea;
    }

    public void setIdArea(Area idArea) {
        this.idArea = idArea;
    }

    public Docente getIdDocenteAsesor() {
        return idDocenteAsesor;
    }

    public void setIdDocenteAsesor(Docente idDocenteAsesor) {
        this.idDocenteAsesor = idDocenteAsesor;
    }

    public Usuario getRegistradoPor() {
        return registradoPor;
    }

    public void setRegistradoPor(Usuario registradoPor) {
        this.registradoPor = registradoPor;
    }

    public List<Tecnologia> getTecnologiaList() {
        return tecnologiaList;
    }

    public void setTecnologiaList(List<Tecnologia> tecnologiaList) {
        this.tecnologiaList = tecnologiaList;
    }

    public List<Etiqueta> getEtiquetaList() {
        return etiquetaList;
    }

    public void setEtiquetaList(List<Etiqueta> etiquetaList) {
        this.etiquetaList = etiquetaList;
    }

    public List<Autor> getAutorList() {
        return autorList;
    }

    public void setAutorList(List<Autor> autorList) {
        this.autorList = autorList;
    }

    public List<Archivo> getArchivoList() {
        return archivoList;
    }

    public void setArchivoList(List<Archivo> archivoList) {
        this.archivoList = archivoList;
    }

    public List<Valoracion> getValoracionList() {
        return valoracionList;
    }

    public void setValoracionList(List<Valoracion> valoracionList) {
        this.valoracionList = valoracionList;
    }

    @Override
    public int hashCode() {
        return idProyecto != null ? idProyecto.hashCode() : 0;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Proyecto)) {
            return false;
        }
        Proyecto other = (Proyecto) object;
        return this.idProyecto != null && this.idProyecto.equals(other.idProyecto);
    }

    @Override
    public String toString() {
        return "modelo.Proyecto[ idProyecto=" + idProyecto + " ]";
    }
}
