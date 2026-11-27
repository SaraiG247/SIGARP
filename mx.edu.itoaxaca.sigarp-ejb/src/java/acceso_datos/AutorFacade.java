package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Autor;

@Stateless
public class AutorFacade extends AbstractFacade<Autor> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AutorFacade() {
        super(Autor.class);
    }

    public long contarPorUsuario(modelo.Usuario usuario) {
        return em.createQuery("SELECT COUNT(a) FROM Autor a WHERE a.idUsuario = :u", Long.class)
                .setParameter("u", usuario)
                .getSingleResult();
    }

    public List<Autor> listarPorUsuario(modelo.Usuario usuario) {
        return em.createNamedQuery("Autor.findByIdUsuario", Autor.class)
                .setParameter("idUsuario", usuario)
                .getResultList();
    }
}
