package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Usuario;

@Stateless
public class UsuarioFacade extends AbstractFacade<Usuario> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public UsuarioFacade() {
        super(Usuario.class);
    }

    public Usuario buscarPorCorreo(String correo) {
        List<Usuario> r = em.createNamedQuery("Usuario.findByCorreo", Usuario.class)
                .setParameter("correo", correo)
                .setMaxResults(1)
                .getResultList();
        return r.isEmpty() ? null : r.get(0);
    }

    public boolean existeNumControl(String numControl) {
        return !em.createNamedQuery("Usuario.findByNumControl", Usuario.class)
                .setParameter("numControl", numControl)
                .setMaxResults(1)
                .getResultList()
                .isEmpty();
    }

    public List<Usuario> listarOrdenados() {
        return em.createQuery("SELECT u FROM Usuario u ORDER BY u.nombre", Usuario.class)
                .getResultList();
    }
}
