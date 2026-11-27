package logica_negocio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import modelo.Proyecto;
import modelo.Valoracion;

/** Lo que muestra la página de un proyecto, con los permisos de quien la ve. */
public class FichaProyecto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Proyecto proyecto;
    private double promedio;
    private long votos;
    private List<Valoracion> opiniones = new ArrayList<>();
    private Valoracion miValoracion;
    private boolean autenticado;
    private boolean puedeDescargar;
    private boolean puedeEditar;
    private boolean puedeValorar;
    private boolean verContacto;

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

    public List<Valoracion> getOpiniones() {
        return opiniones;
    }

    public void setOpiniones(List<Valoracion> opiniones) {
        this.opiniones = opiniones;
    }

    public Valoracion getMiValoracion() {
        return miValoracion;
    }

    public void setMiValoracion(Valoracion miValoracion) {
        this.miValoracion = miValoracion;
    }

    public boolean isAutenticado() {
        return autenticado;
    }

    public void setAutenticado(boolean autenticado) {
        this.autenticado = autenticado;
    }

    public boolean isPuedeDescargar() {
        return puedeDescargar;
    }

    public void setPuedeDescargar(boolean puedeDescargar) {
        this.puedeDescargar = puedeDescargar;
    }

    public boolean isPuedeEditar() {
        return puedeEditar;
    }

    public void setPuedeEditar(boolean puedeEditar) {
        this.puedeEditar = puedeEditar;
    }

    public boolean isPuedeValorar() {
        return puedeValorar;
    }

    public void setPuedeValorar(boolean puedeValorar) {
        this.puedeValorar = puedeValorar;
    }

    public boolean isVerContacto() {
        return verContacto;
    }

    public void setVerContacto(boolean verContacto) {
        this.verContacto = verContacto;
    }
}
