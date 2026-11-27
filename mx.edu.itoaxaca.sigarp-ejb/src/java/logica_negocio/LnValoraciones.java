package logica_negocio;

import acceso_datos.ProyectoFacade;
import acceso_datos.UsuarioFacade;
import acceso_datos.ValoracionFacade;
import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import java.util.Date;
import java.util.List;
import modelo.Proyecto;
import modelo.Usuario;
import modelo.Valoracion;

/**
 * Calificación (1 a 5 estrellas) y comentarios de los proyectos.
 * La calificación cuenta para el promedio de inmediato; el comentario se
 * publica cuando la Oficina de Vinculación lo aprueba.
 */
@Stateless
@LocalBean
@DeclareRoles({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
public class LnValoraciones {

    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADO = "APROBADO";
    public static final String RECHAZADO = "RECHAZADO";

    @EJB
    private ValoracionFacade valoracionF;

    @EJB
    private ProyectoFacade proyectoF;

    @EJB
    private UsuarioFacade usuarioF;

    @EJB
    private LnBitacora lnBitacora;

    @Resource
    private SessionContext ctx;

    /** Crea o actualiza la valoración del usuario con sesión. Una por persona y proyecto. */
    @RolesAllowed({Roles.ESTUDIANTE, Roles.DOCENTE})
    public void valorar(Integer idProyecto, Integer estrellas, String comentario) {
        Proyecto p = idProyecto == null ? null : proyectoF.find(idProyecto);
        if (p == null) {
            throw new NegocioException("El proyecto ya no existe.");
        }
        if (estrellas == null || estrellas < 1 || estrellas > 5) {
            throw new NegocioException("Elige una calificación de 1 a 5 estrellas.");
        }
        comentario = Validaciones.textoOpcional(comentario, "El comentario", 1000);
        if (comentario != null && comentario.length() < 10) {
            throw new NegocioException("El comentario debe tener al menos 10 caracteres (o déjalo vacío).");
        }
        Usuario u = usuarioF.buscarPorCorreo(ctx.getCallerPrincipal().getName());
        if (u == null) {
            throw new NegocioException("No se encontró tu cuenta.");
        }

        Valoracion v = valoracionF.buscar(p, u);
        boolean nueva = v == null;
        if (nueva) {
            v = new Valoracion();
            v.setIdProyecto(p);
            v.setIdUsuario(u);
        }
        boolean cambioComentario = nueva || (comentario == null ? v.getComentario() != null : !comentario.equals(v.getComentario()));
        v.setEstrellas(estrellas.shortValue());
        v.setComentario(comentario);
        v.setFecha(new Date());
        if (cambioComentario) {
            v.setEstado(comentario == null ? APROBADO : PENDIENTE);
        }
        if (nueva) {
            valoracionF.create(v);
        } else {
            valoracionF.edit(v);
        }
    }

    @RolesAllowed(Roles.ADMIN)
    public List<Valoracion> pendientes() {
        return valoracionF.listarPorEstado(PENDIENTE);
    }

    @RolesAllowed(Roles.ADMIN)
    public long contarPendientes() {
        return valoracionF.contarPorEstado(PENDIENTE);
    }

    @RolesAllowed(Roles.ADMIN)
    public void moderar(Integer idValoracion, boolean aprobar) {
        Valoracion v = idValoracion == null ? null : valoracionF.find(idValoracion);
        if (v == null) {
            throw new NegocioException("La valoración ya no existe.");
        }
        v.setEstado(aprobar ? APROBADO : RECHAZADO);
        valoracionF.edit(v);
        lnBitacora.registrar(LnBitacora.MODERAR, "valoracion", idValoracion,
                (aprobar ? "Aprobado" : "Rechazado") + " comentario de " + v.getIdUsuario().getNombre()
                + " en «" + v.getIdProyecto().getTitulo() + "»");
    }
}
