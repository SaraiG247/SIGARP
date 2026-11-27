package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Empresa;

@Stateless
public class EmpresaFacade extends AbstractFacade<Empresa> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public EmpresaFacade() {
        super(Empresa.class);
    }

    public List<Empresa> listarOrdenados() {
        return em.createNamedQuery("Empresa.findAll", Empresa.class).getResultList();
    }

    public Empresa buscarPorNombre(String nombre) {
        List<Empresa> r = em.createNamedQuery("Empresa.findByNombre", Empresa.class)
                .setParameter("nombre", nombre)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public long contarProyectos(Integer id) {
        return em.createQuery("SELECT COUNT(p) FROM Proyecto p  WHERE p.idEmpresa.idEmpresa = :id", Long.class)
                .setParameter("id", id)
                .getSingleResult();
    }
}
