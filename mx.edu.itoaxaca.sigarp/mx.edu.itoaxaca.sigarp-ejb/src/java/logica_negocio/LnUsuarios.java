package logica_negocio;

import acceso_datos.UsuarioFacade;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import modelo.Usuario;

/**
 * Lógica de negocio de usuarios: alta (estilo MindBox), cambio y
 * restablecimiento de contraseña, activar/desactivar, y la búsqueda que
 * usa el inicio de sesión.
 *
 * Cada método declara quién puede llamarlo; el servidor lo verifica.
 */
@Stateless
@LocalBean
public class LnUsuarios {

    private static final Pattern CORREO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @EJB
    private UsuarioFacade usuarioF;

    @EJB
    private LnCorreo lnCorreo;

    @Inject
    private Pbkdf2PasswordHash hasher;

    @Resource
    private SessionContext ctx;

    // ===================== Inicio de sesión =====================

    /** Lo usa el login (todavía no hay nadie autenticado): por eso @PermitAll. */
    @PermitAll
    public Usuario buscarActivoPorCorreo(String correo) {
        if (correo == null || correo.trim().isEmpty()) {
            return null;
        }
        Usuario u = usuarioF.buscarPorCorreo(correo.trim().toLowerCase());
        return (u != null && Boolean.TRUE.equals(u.getActivo())) ? u : null;
    }

    // ===================== Gestión de usuarios (ADMIN) =====================

    @RolesAllowed(Roles.ADMIN)
    public List<Usuario> listar() {
        return usuarioF.listarOrdenados();
    }

    /**
     * Nuevo usuario. La contraseña la captura el administrador (o la genera
     * el sistema); queda marcada como temporal y se envía por correo.
     */
    @RolesAllowed(Roles.ADMIN)
    public Usuario crear(String correo, String nombre, String rol, String numControl,
                         String password, boolean enviarCorreo, String urlLogin) {
        correo = limpiar(correo).toLowerCase();
        nombre = limpiar(nombre);
        numControl = limpiar(numControl);

        if (!CORREO.matcher(correo).matches()) {
            throw new NegocioException("Escribe un correo válido.");
        }
        if (nombre.isEmpty()) {
            throw new NegocioException("Escribe el nombre completo.");
        }
        if (!Roles.esValido(rol)) {
            throw new NegocioException("Selecciona un rol.");
        }
        if (Roles.ESTUDIANTE.equals(rol) && numControl.isEmpty()) {
            throw new NegocioException("El número de control es obligatorio para estudiantes.");
        }
        if (usuarioF.buscarPorCorreo(correo) != null) {
            throw new NegocioException("Ya existe un usuario con ese correo.");
        }
        if (!numControl.isEmpty() && usuarioF.existeNumControl(numControl)) {
            throw new NegocioException("Ese número de control ya tiene cuenta.");
        }
        PoliticaPassword.validar(password);

        Usuario u = new Usuario();
        u.setCorreo(correo);
        u.setNombre(nombre);
        u.setRol(rol);
        u.setNumControl(numControl.isEmpty() ? null : numControl);
        u.setPasswordHash(hasher.generate(password.toCharArray()));
        u.setActivo(true);
        u.setDebeCambiarPassword(true);   // contraseña temporal: la cambia al entrar
        u.setFechaAlta(new Date());
        usuarioF.create(u);

        if (enviarCorreo) {
            lnCorreo.enviarCredenciales(correo, nombre, correo, password, urlLogin, false);
        }
        return u;
    }

    /** Genera una contraseña temporal nueva y la envía por correo. */
    @RolesAllowed(Roles.ADMIN)
    public void restablecerPassword(Integer idUsuario, String urlLogin) {
        Usuario u = obtener(idUsuario);
        String temporal = PoliticaPassword.generarTemporal();
        u.setPasswordHash(hasher.generate(temporal.toCharArray()));
        u.setDebeCambiarPassword(true);
        usuarioF.edit(u);
        lnCorreo.enviarCredenciales(u.getCorreo(), u.getNombre(), u.getCorreo(), temporal, urlLogin, true);
    }

    @RolesAllowed(Roles.ADMIN)
    public void cambiarActivo(Integer idUsuario, boolean activo) {
        Usuario u = obtener(idUsuario);
        if (!activo && u.getCorreo().equalsIgnoreCase(ctx.getCallerPrincipal().getName())) {
            throw new NegocioException("No puedes desactivar tu propia cuenta.");
        }
        u.setActivo(activo);
        usuarioF.edit(u);
    }

    // ===================== Cualquier usuario con sesión =====================

    /**
     * Cambia la contraseña del usuario que tiene la sesión (nunca la de otro:
     * el correo se toma del servidor, no de la página).
     */
    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
    public void cambiarPassword(String actual, String nueva) {
        Usuario u = usuarioF.buscarPorCorreo(ctx.getCallerPrincipal().getName());
        if (u == null) {
            throw new NegocioException("No se encontró tu cuenta.");
        }
        if (actual == null || !hasher.verify(actual.toCharArray(), u.getPasswordHash())) {
            throw new NegocioException("La contraseña actual no es correcta.");
        }
        if (nueva != null && nueva.equals(actual)) {
            throw new NegocioException("La nueva contraseña debe ser distinta a la actual.");
        }
        PoliticaPassword.validar(nueva);

        u.setPasswordHash(hasher.generate(nueva.toCharArray()));
        u.setDebeCambiarPassword(false);
        usuarioF.edit(u);
    }

    // ===================== Apoyo =====================

    private Usuario obtener(Integer idUsuario) {
        Usuario u = idUsuario == null ? null : usuarioF.find(idUsuario);
        if (u == null) {
            throw new NegocioException("El usuario ya no existe.");
        }
        return u;
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }
}
