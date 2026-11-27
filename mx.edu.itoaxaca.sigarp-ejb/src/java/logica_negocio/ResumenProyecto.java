package logica_negocio;

import java.io.Serializable;
import modelo.Proyecto;

/** Proyecto con su calificación promedio, para listas de resultados. */
public class ResumenProyecto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Proyecto proyecto;
    private double promedio;
    private long votos;
    private boolean propio;

    public ResumenProyecto() {
    }

    public ResumenProyecto(Proyecto proyecto, double promedio, long votos) {
        this.proyecto = proyecto;
        this.promedio = promedio;
        this.votos = votos;
    }
    
    public boolean isPropio() {
        return propio;
    }

    public void setPropio(boolean propio) {
        this.propio = propio;
    }

    public String getPromedioTexto() {
        return String.format(java.util.Locale.US, "%.1f", promedio);
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public double getPromedio() {
        return promedio;
    }

    public void setPromedio(double promedio) {
        this.promedio = promedio;
    }

    public long getVotos() {
        return votos;
    }

    public void setVotos(long votos) {
        this.votos = votos;
    }
}
