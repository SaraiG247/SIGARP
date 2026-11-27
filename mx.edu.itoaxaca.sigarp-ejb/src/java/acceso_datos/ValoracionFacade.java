package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Valoracion;

@Stateless
public class ValoracionFacade extends AbstractFacade<Valoracion> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ValoracionFacade() {
        super(Valoracion.class);
    }

    public List<Valoracion> listarPorEstado(String estado) {
        return em.createNamedQuery("Valoracion.findByEstado", Valoracion.class)
                .setParameter("estado", estado)
                .getResultList();
    }

    public long contarPorEstado(String estado) {
        return em.createQuery("SELECT COUNT(v) FROM Valoracion v WHERE v.estado = :estado", Long.class)
                .setParameter("estado", estado)
                .getSingleResult();
    }

    public Valoracion buscar(modelo.Proyecto proyecto, modelo.Usuario usuario) {
        List<Valoracion> r = em.createNamedQuery("Valoracion.findByProyectoYUsuario", Valoracion.class)
                .setParameter("proyecto", proyecto)
                .setParameter("usuario", usuario)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    /** Comentarios publicados (aprobados y con texto). */
    public List<Valoracion> listarPublicadas(modelo.Proyecto proyecto) {
        return em.createQuery("SELECT v FROM Valoracion v WHERE v.idProyecto = :p AND v.estado = 'APROBADO' AND v.comentario IS NOT NULL "
                + "ORDER BY v.fecha DESC", Valoracion.class)
                .setParameter("p", proyecto)
                .getResultList();
    }

    /** Promedio de estrellas (no cuenta las rechazadas). Regresa 0 si no hay. */
    public double promedio(modelo.Proyecto proyecto) {
        Double r = em.createQuery("SELECT AVG(v.estrellas) FROM Valoracion v WHERE v.idProyecto = :p "
                + "AND v.estado <> 'RECHAZADO'", Double.class)
                .setParameter("p", proyecto)
                .getSingleResult();
        return r == null ? 0 : r;
    }

    public long contarVotos(modelo.Proyecto proyecto) {
        return em.createQuery("SELECT COUNT(v) FROM Valoracion v WHERE v.idProyecto = :p "
                + "AND v.estado <> 'RECHAZADO'", Long.class)
                .setParameter("p", proyecto)
                .getSingleResult();
    }

    public void eliminarPorUsuario(modelo.Usuario usuario) {
        em.createQuery("DELETE FROM Valoracion v WHERE v.idUsuario = :u")
                .setParameter("u", usuario)
                .executeUpdate();
    }
}
