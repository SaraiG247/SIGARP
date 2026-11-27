package logica_negocio;

import acceso_datos.BitacoraFacade;
import acceso_datos.UsuarioFacade;
import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import java.util.Date;
import java.util.List;
import modelo.Bitacora;
import modelo.Usuario;

/** Registro de cambios: quién hizo qué y cuándo. */
@Stateless
@LocalBean
@DeclareRoles({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
public class LnBitacora {

    public static final String CREAR = "CREAR";
    public static final String EDITAR = "EDITAR";
    public static final String ELIMINAR = "ELIMINAR";
    public static final String MODERAR = "MODERAR";

    @EJB
    private BitacoraFacade bitacoraF;

    @EJB
    private UsuarioFacade usuarioF;

    @Resource
    private SessionContext ctx;

    /** Se llama desde las demás clases Ln, dentro de su misma transacción. */
    public void registrar(String accion, String entidad, Integer idEntidad, String detalle) {
        Usuario u = usuarioF.buscarPorCorreo(ctx.getCallerPrincipal().getName());
        if (u == null) {
            return;
        }
        Bitacora b = new Bitacora();
        b.setIdUsuario(u);
        b.setAccion(accion);
        b.setEntidad(entidad);
        b.setIdEntidad(idEntidad == null ? 0 : idEntidad);
        if (detalle != null && detalle.length() > 500) {
            detalle = detalle.substring(0, 497) + "...";
        }
        b.setDetalle(detalle);
        b.setFecha(new Date());
        bitacoraF.create(b);
    }

    @RolesAllowed(Roles.ADMIN)
    public List<Bitacora> listar(int maximo) {
        return bitacoraF.listarRecientes(maximo);
    }
}
