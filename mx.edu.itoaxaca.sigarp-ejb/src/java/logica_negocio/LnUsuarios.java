package logica_negocio;

import acceso_datos.AutorFacade;
import acceso_datos.BitacoraFacade;
import acceso_datos.DocenteFacade;
import acceso_datos.ProyectoFacade;
import acceso_datos.UsuarioFacade;
import acceso_datos.ValoracionFacade;
import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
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
import modelo.Autor;
import modelo.Docente;
import modelo.Usuario;

/**
 * Usuarios: alta con contraseña temporal enviada por correo, cambio y
 * restablecimiento de contraseña, activar, desactivar y eliminar cuentas.
 */
@Stateless
@LocalBean
@DeclareRoles({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
public class LnUsuarios {

    @EJB
    private UsuarioFacade usuarioF;

    @EJB
    private DocenteFacade docenteF;

    @EJB
    private AutorFacade autorF;

    @EJB
    private ProyectoFacade proyectoF;

    @EJB
    private ValoracionFacade valoracionF;

    @EJB
    private BitacoraFacade bitacoraF;

    @EJB
    private LnCorreo lnCorreo;

    @EJB
    private LnBitacora lnBitacora;

    @Inject
    private Pbkdf2PasswordHash hasher;

    @Resource
    private SessionContext ctx;

    // ===================== Inicio de sesión =====================

    @PermitAll
    public Usuario buscarActivoPorCorreo(String correo) {
        if (Validaciones.vacio(correo)) {
            return null;
        }
        Usuario u = usuarioF.buscarPorCorreo(correo.trim().toLowerCase());
        return (u != null && u.getActivo()) ? u : null;
    }
    
        /**
     * Indica si la cuenta existe pero está desactivada. Solo responde true si la
     * contraseña es correcta, para no revelar a cualquiera qué correos existen.
     */
    @PermitAll
    public boolean cuentaDesactivada(String correo, String password) {
        if (Validaciones.vacio(correo) || password == null) {
            return false;
        }
        Usuario u = usuarioF.buscarPorCorreo(correo.trim().toLowerCase());
        if (u == null || u.getActivo()) {
            return false;
        }
        try {
            return hasher.verify(password.toCharArray(), u.getPasswordHash());
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // ===================== Gestión de usuarios =====================

    @RolesAllowed(Roles.ADMIN)
    public List<Usuario> listar() {
        return usuarioF.listarOrdenados();
    }

    @RolesAllowed(Roles.ADMIN)
    public boolean existeCorreo(String correo) {
        return !Validaciones.vacio(correo) && usuarioF.buscarPorCorreo(correo.trim().toLowerCase()) != null;
    }

    @RolesAllowed(Roles.ADMIN)
    public boolean existeNumControl(String numControl) {
        return !Validaciones.vacio(numControl) && usuarioF.existeNumControl(numControl.trim().toUpperCase());
    }

    @RolesAllowed(Roles.ADMIN)
    public Usuario crear(String correo, String nombre, String rol, String numControl,
                         String password, boolean enviarCorreo, String urlLogin) {
        correo = Validaciones.limpiar(correo).toLowerCase();
        nombre = Validaciones.texto(nombre, "El nombre completo", 3, 120);
        numControl = Validaciones.limpiar(numControl).toUpperCase();

        if (!Validaciones.esCorreo(correo)) {
            throw new NegocioException("Escribe un correo válido (ejemplo: nombre@oaxaca.tecnm.mx).");
        }
        if (correo.length() > 120) {
            throw new NegocioException("El correo admite como máximo 120 caracteres.");
        }
        if (!Validaciones.esNombrePersona(nombre)) {
            throw new NegocioException("El nombre solo puede tener letras y espacios.");
        }
        if (!Roles.esValido(rol)) {
            throw new NegocioException("Selecciona un rol.");
        }
        if (Roles.ESTUDIANTE.equals(rol)) {
            if (numControl.isEmpty()) {
                throw new NegocioException("El número de control es obligatorio para estudiantes.");
            }
            if (!Validaciones.esNumControl(numControl)) {
                throw new NegocioException("El número de control debe tener 8 dígitos (puede iniciar con una letra).");
            }
        } else {
            numControl = "";
        }
        if (usuarioF.buscarPorCorreo(correo) != null) {
            throw new NegocioException("Ya existe un usuario con el correo " + correo + ".");
        }
        if (!numControl.isEmpty() && usuarioF.existeNumControl(numControl)) {
            throw new NegocioException("El número de control " + numControl + " ya tiene cuenta.");
        }
        PoliticaPassword.validar(password);

        Usuario u = new Usuario();
        u.setCorreo(correo);
        u.setNombre(nombre);
        u.setRol(rol);
        u.setNumControl(numControl.isEmpty() ? null : numControl);
        u.setPasswordHash(hasher.generate(password.toCharArray()));
        u.setActivo(true);
        u.setDebeCambiarPassword(true);
        u.setFechaAlta(new Date());
        usuarioF.create(u);

        if (Roles.DOCENTE.equals(rol)) {
            Docente d = new Docente();
            d.setNombre(nombre);
            d.setCorreo(correo);
            d.setIdUsuario(u);
            docenteF.create(d);
        }

        lnBitacora.registrar(LnBitacora.CREAR, "usuario", u.getIdUsuario(),
                "Alta de " + correo + " con rol " + Roles.etiqueta(rol));

        if (enviarCorreo) {
            lnCorreo.enviarCredenciales(correo, nombre, correo, password, urlLogin, false);
        }
        return u;
    }

    @RolesAllowed(Roles.ADMIN)
    public void restablecerPassword(Integer idUsuario, String urlLogin) {
        Usuario u = obtener(idUsuario);
        String temporal = PoliticaPassword.generarTemporal();
        u.setPasswordHash(hasher.generate(temporal.toCharArray()));
        u.setDebeCambiarPassword(true);
        usuarioF.edit(u);
        lnBitacora.registrar(LnBitacora.EDITAR, "usuario", u.getIdUsuario(),
                "Restablecimiento de contraseña de " + u.getCorreo());
        lnCorreo.enviarCredenciales(u.getCorreo(), u.getNombre(), u.getCorreo(), temporal, urlLogin, true);
    }

    @RolesAllowed(Roles.ADMIN)
    public void cambiarActivo(Integer idUsuario, boolean activo) {
        Usuario u = obtener(idUsuario);
        if (!activo && esUsuarioActual(u)) {
            throw new NegocioException("No puedes desactivar tu propia cuenta.");
        }
        u.setActivo(activo);
        usuarioF.edit(u);
        lnBitacora.registrar(LnBitacora.EDITAR, "usuario", u.getIdUsuario(),
                (activo ? "Activación de " : "Desactivación de ") + u.getCorreo());
    }

    /**
     * Elimina la cuenta. Si la persona ya registró proyectos o hizo cambios
     * que están en la bitácora, no se puede borrar sin perder ese historial:
     * en ese caso se pide desactivarla.
     */
    @RolesAllowed(Roles.ADMIN)
    public void eliminar(Integer idUsuario) {
        Usuario u = obtener(idUsuario);
        if (esUsuarioActual(u)) {
            throw new NegocioException("No puedes eliminar tu propia cuenta.");
        }
        if (proyectoF.contarRegistradosPor(u) > 0) {
            throw new NegocioException(u.getNombre() + " registró proyectos en el acervo. "
                    + "Para conservar ese historial, desactiva la cuenta en lugar de eliminarla.");
        }
        if (bitacoraF.contarPorUsuario(u) > 0) {
            throw new NegocioException(u.getNombre() + " tiene movimientos en la bitácora. "
                    + "Para conservar ese historial, desactiva la cuenta en lugar de eliminarla.");
        }
        valoracionF.eliminarPorUsuario(u);
        for (Autor a : autorF.listarPorUsuario(u)) {
            a.setIdUsuario(null);
            autorF.edit(a);
        }
        Docente d = docenteF.buscarPorUsuario(u);
        if (d != null) {
            d.setIdUsuario(null);
            docenteF.edit(d);
        }
        String correo = u.getCorreo();
        usuarioF.remove(u);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "usuario", idUsuario, "Baja de la cuenta " + correo);
    }

    // ===================== Cualquier usuario con sesión =====================

    /** Cambia la contraseña de quien tiene la sesión (el correo lo da el servidor). */
    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
    public void cambiarPassword(String actual, String nueva) {
        Usuario u = usuarioActual();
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

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
    public Usuario usuarioActual() {
        Usuario u = usuarioF.buscarPorCorreo(ctx.getCallerPrincipal().getName());
        if (u == null) {
            throw new NegocioException("No se encontró tu cuenta.");
        }
        return u;
    }

    // ===================== Apoyo =====================

    private boolean esUsuarioActual(Usuario u) {
        return u.getCorreo().equalsIgnoreCase(ctx.getCallerPrincipal().getName());
    }

    private Usuario obtener(Integer idUsuario) {
        Usuario u = idUsuario == null ? null : usuarioF.find(idUsuario);
        if (u == null) {
            throw new NegocioException("El usuario ya no existe.");
        }
        return u;
    }
}
