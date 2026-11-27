package logica_negocio;

import java.io.Serializable;

/** Archivo del expediente: uno ya guardado (idArchivo) o uno recién subido (rutaTemporal). */
public class ArchivoForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idArchivo;
    private String tipo;
    private String nombreOriginal;
    private String rutaTemporal;
    private long tamano;

    public boolean isNuevo() {
        return idArchivo == null;
    }

    public String getTamanoLegible() {
        return AlmacenArchivos.tamanoLegible(tamano);
    }

    public Integer getIdArchivo() {
        return idArchivo;
    }

    public void setIdArchivo(Integer idArchivo) {
        this.idArchivo = idArchivo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getNombreOriginal() {
        return nombreOriginal;
    }

    public void setNombreOriginal(String nombreOriginal) {
        this.nombreOriginal = nombreOriginal;
    }

    public String getRutaTemporal() {
        return rutaTemporal;
    }

    public void setRutaTemporal(String rutaTemporal) {
        this.rutaTemporal = rutaTemporal;
    }

    public long getTamano() {
        return tamano;
    }

    public void setTamano(long tamano) {
        this.tamano = tamano;
    }
}
