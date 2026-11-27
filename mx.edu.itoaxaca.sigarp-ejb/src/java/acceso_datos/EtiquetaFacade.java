package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Etiqueta;

@Stateless
public class EtiquetaFacade extends AbstractFacade<Etiqueta> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public EtiquetaFacade() {
        super(Etiqueta.class);
    }

    public List<Etiqueta> listarOrdenados() {
        return em.createNamedQuery("Etiqueta.findAll", Etiqueta.class).getResultList();
    }

    public Etiqueta buscarPorNombre(String nombre) {
        List<Etiqueta> r = em.createNamedQuery("Etiqueta.findByNombre", Etiqueta.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public long contarProyectos(Integer id) {
        return em.createQuery("SELECT COUNT(p) FROM Proyecto p JOIN p.etiquetaList e WHERE e.idEtiqueta = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }
}
