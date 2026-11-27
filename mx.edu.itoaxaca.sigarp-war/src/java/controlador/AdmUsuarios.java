package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnUsuarios;
import logica_negocio.NegocioException;
import logica_negocio.PoliticaPassword;
import logica_negocio.Roles;
import logica_negocio.Validaciones;
import modelo.Usuario;

/**
 * Control de vista/administracion/usuarios.xhtml: listado, nuevo usuario,
 * restablecer contraseña, activar/desactivar y eliminar.
 */
@Named
@ViewScoped
public class AdmUsuarios implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnUsuarios lnUsuarios;

    private List<Usuario> usuarios;

    // Formulario "Nuevo usuario"
    private String correo;
    private String nombre;
    private String rol;
    private String numControl;
    private String password;
    private String confirmar;
    private boolean enviarCorreo = true;
    private String passwordGenerada;

    @PostConstruct
    public void init() {
        cargar();
    }

    public void cargar() {
        usuarios = lnUsuarios.listar();
    }

    /** Limpia el formulario antes de abrir el diálogo. */
    public void nuevo() {
        correo = null;
        nombre = null;
        rol = null;
        numControl = null;
        password = null;
        confirmar = null;
        enviarCorreo = true;
        passwordGenerada = null;
    }

    /** Llena contraseña y confirmación con una contraseña segura generada por el sistema. */
    public void generarPassword() {
        passwordGenerada = PoliticaPassword.generarTemporal();
        password = passwordGenerada;
        confirmar = passwordGenerada;
    }

    public void guardar() {
        if (password == null || !password.equals(confirmar)) {
            Mensajes.errorEn("formNuevo", "La contraseña y su confirmación no coinciden.");
            return;
        }
        try {
            lnUsuarios.crear(correo, nombre, rol, numControl, password, enviarCorreo, Mensajes.urlLogin());
            Mensajes.info("Usuario registrado" + (enviarCorreo ? ". Se enviaron sus datos de acceso a " + correo + "." : "."));
            cargar();
            nuevo();
        } catch (NegocioException e) {
            Mensajes.errorEn("formNuevo", e.getMessage());
        }
    }

    public void restablecer(Usuario u) {
        try {
            lnUsuarios.restablecerPassword(u.getIdUsuario(), Mensajes.urlLogin());
            Mensajes.info("Se envió una contraseña temporal nueva a " + u.getCorreo() + ".");
            cargar();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public void alternarActivo(Usuario u) {
        boolean nuevoEstado = !u.getActivo();
        try {
            lnUsuarios.cambiarActivo(u.getIdUsuario(), nuevoEstado);
            Mensajes.info(u.getNombre() + (nuevoEstado ? " fue activado." : " fue desactivado."));
            cargar();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    public void eliminar(Usuario u) {
        try {
            lnUsuarios.eliminar(u.getIdUsuario());
            Mensajes.info("Se eliminó la cuenta de " + u.getNombre() + ".");
            cargar();
        } catch (NegocioException e) {
            Mensajes.error(e.getMessage());
        }
    }

    /** Validación inmediata (al salir del campo): correo con formato correcto y no repetido. */
    public void verificarCorreo() {
        String c = correo == null ? "" : correo.trim().toLowerCase();
        if (c.isEmpty()) {
            return;
        }
        if (!Validaciones.esCorreo(c)) {
            Mensajes.errorEn("formNuevo:correo", "Escribe un correo válido (ejemplo: nombre@oaxaca.tecnm.mx).");
        } else if (lnUsuarios.existeCorreo(c)) {
            Mensajes.errorEn("formNuevo:correo", "Ya existe un usuario con el correo " + c + ".");
        }
    }

    public void verificarNumControl() {
        String n = numControl == null ? "" : numControl.trim().toUpperCase();
        if (n.isEmpty()) {
            return;
        }
        if (!Validaciones.esNumControl(n)) {
            Mensajes.errorEn("formNuevo:numControl", "El número de control debe tener 8 dígitos (puede iniciar con una letra).");
        } else if (lnUsuarios.existeNumControl(n)) {
            Mensajes.errorEn("formNuevo:numControl", "El número de control " + n + " ya tiene cuenta.");
        }
    }

    public String etiquetaRol(String r) {
        return Roles.etiqueta(r);
    }

    public String getPolitica() {
        return PoliticaPassword.DESCRIPCION;
    }

    public boolean isEsEstudiante() {
        return Roles.ESTUDIANTE.equals(rol);
    }

    // ---------- getters / setters ----------

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getNumControl() {
        return numControl;
    }

    public void setNumControl(String numControl) {
        this.numControl = numControl;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmar() {
        return confirmar;
    }

    public void setConfirmar(String confirmar) {
        this.confirmar = confirmar;
    }

    public boolean isEnviarCorreo() {
        return enviarCorreo;
    }

    public void setEnviarCorreo(boolean enviarCorreo) {
        this.enviarCorreo = enviarCorreo;
    }

    public String getPasswordGenerada() {
        return passwordGenerada;
    }
}
