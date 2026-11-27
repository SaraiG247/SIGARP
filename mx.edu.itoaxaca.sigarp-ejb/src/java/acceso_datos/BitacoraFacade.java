package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import modelo.Bitacora;

@Stateless
public class BitacoraFacade extends AbstractFacade<Bitacora> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public BitacoraFacade() {
        super(Bitacora.class);
    }

    public List<Bitacora> listarRecientes(int maximo) {
        return em.createNamedQuery("Bitacora.findAll", Bitacora.class)
                .setMaxResults(maximo)
                .getResultList();
    }

    public long contarPorUsuario(modelo.Usuario usuario) {
        return em.createQuery("SELECT COUNT(b) FROM Bitacora b WHERE b.idUsuario = :u", Long.class)
                .setParameter("u", usuario)
                .getSingleResult();
    }
}
