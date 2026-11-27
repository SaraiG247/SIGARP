package logica_negocio;

import java.io.Serializable;

/** Datos de un autor capturados en el formulario del proyecto. */
public class AutorForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer idAutor;
    private String nombre;
    private String numControl;
    private String correo;
    private String telefono;
    private boolean autorizaContacto;
    private Integer idUsuario;

    public Integer getIdAutor() {
        return idAutor;
    }

    public void setIdAutor(Integer idAutor) {
        this.idAutor = idAutor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNumControl() {
        return numControl;
    }

    public void setNumControl(String numControl) {
        this.numControl = numControl;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isAutorizaContacto() {
        return autorizaContacto;
    }

    public void setAutorizaContacto(boolean autorizaContacto) {
        this.autorizaContacto = autorizaContacto;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }
}
