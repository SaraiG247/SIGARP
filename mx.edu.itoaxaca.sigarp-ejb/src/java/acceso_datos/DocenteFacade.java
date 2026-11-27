package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Docente;

@Stateless
public class DocenteFacade extends AbstractFacade<Docente> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public DocenteFacade() {
        super(Docente.class);
    }

    public List<Docente> listarOrdenados() {
        return em.createNamedQuery("Docente.findAll", Docente.class).getResultList();
    }

    public Docente buscarPorNombre(String nombre) {
        List<Docente> r = em.createNamedQuery("Docente.findByNombre", Docente.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public long contarProyectos(Integer id) {
        return em.createQuery("SELECT COUNT(p) FROM Proyecto p  WHERE p.idDocenteAsesor.idDocente = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }

    public Docente buscarPorUsuario(modelo.Usuario usuario) {
        List<Docente> r = em.createQuery("SELECT d FROM Docente d WHERE d.idUsuario = :u", Docente.class)
                .setParameter("u", usuario)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }
}
