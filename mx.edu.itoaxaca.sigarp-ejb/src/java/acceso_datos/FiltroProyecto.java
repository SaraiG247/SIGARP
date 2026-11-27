package acceso_datos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Criterios de búsqueda del acervo. Los que están vacíos no se aplican. */
public class FiltroProyecto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String texto;
    private Integer anio;
    private Integer idArea;
    private Integer idTecnologia;
    private Integer idEmpresa;
    private Integer idDocente;
    private List<Integer> idsEtiquetas = new ArrayList<>();
    private boolean soloPublicos;
    private boolean soloContinuacion;
    private boolean ocultarPropios = true;
    private Integer excluirUsuario;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }

    public Integer getIdTecnologia() {
        return idTecnologia;
    }

    public void setIdTecnologia(Integer idTecnologia) {
        this.idTecnologia = idTecnologia;
    }

    public Integer getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Integer getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(Integer idDocente) {
        this.idDocente = idDocente;
    }

    public List<Integer> getIdsEtiquetas() {
        return idsEtiquetas;
    }

    public void setIdsEtiquetas(List<Integer> idsEtiquetas) {
        this.idsEtiquetas = idsEtiquetas;
    }

    public boolean isSoloPublicos() {
        return soloPublicos;
    }

    public void setSoloPublicos(boolean soloPublicos) {
        this.soloPublicos = soloPublicos;
    }

    public boolean isSoloContinuacion() {
        return soloContinuacion;
    }

    public void setSoloContinuacion(boolean soloContinuacion) {
        this.soloContinuacion = soloContinuacion;
    }
    
    public boolean isOcultarPropios() {
        return ocultarPropios;
    }

    public void setOcultarPropios(boolean ocultarPropios) {
        this.ocultarPropios = ocultarPropios;
    }

    public Integer getExcluirUsuario() {
        return excluirUsuario;
    }

    public void setExcluirUsuario(Integer excluirUsuario) {
        this.excluirUsuario = excluirUsuario;
    }
}
