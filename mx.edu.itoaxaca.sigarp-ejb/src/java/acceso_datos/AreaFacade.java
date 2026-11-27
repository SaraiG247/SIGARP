package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Area;

@Stateless
public class AreaFacade extends AbstractFacade<Area> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AreaFacade() {
        super(Area.class);
    }

    public List<Area> listarOrdenados() {
        return em.createNamedQuery("Area.findAll", Area.class).getResultList();
    }

    public Area buscarPorNombre(String nombre) {
        List<Area> r = em.createNamedQuery("Area.findByNombre", Area.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public long contarProyectos(Integer id) {
        return em.createQuery("SELECT COUNT(p) FROM Proyecto p  WHERE p.idArea.idArea = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }
}
