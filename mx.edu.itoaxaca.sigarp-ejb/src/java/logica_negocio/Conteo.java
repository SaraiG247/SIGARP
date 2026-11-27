package logica_negocio;

import java.io.Serializable;

/** Una barra de una gráfica: etiqueta, total y porcentaje respecto al mayor. */
public class Conteo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String etiqueta;
    private long total;
    private int porcentaje;

    public Conteo() {
    }

    public Conteo(String etiqueta, long total, int porcentaje) {
        this.etiqueta = etiqueta;
        this.total = total;
        this.porcentaje = porcentaje;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public void setEtiqueta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPorcentaje() {
        return porcentaje;
    }

    public void setPorcentaje(int porcentaje) {
        this.porcentaje = porcentaje;
    }
}
