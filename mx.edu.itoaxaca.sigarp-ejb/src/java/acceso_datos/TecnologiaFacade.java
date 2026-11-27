package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Tecnologia;

@Stateless
public class TecnologiaFacade extends AbstractFacade<Tecnologia> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public TecnologiaFacade() {
        super(Tecnologia.class);
    }

    public List<Tecnologia> listarOrdenados() {
        return em.createNamedQuery("Tecnologia.findAll", Tecnologia.class).getResultList();
    }

    public Tecnologia buscarPorNombre(String nombre) {
        List<Tecnologia> r = em.createNamedQuery("Tecnologia.findByNombre", Tecnologia.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public long contarProyectos(Integer id) {
        return em.createQuery("SELECT COUNT(p) FROM Proyecto p JOIN p.tecnologiaList t WHERE t.idTecnologia = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }
}
