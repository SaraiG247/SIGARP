package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Locale;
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

    /**
     * Primer autor ya registrado con ese nombre o número de control,
     * excluyendo los autores del proyecto indicado (null = sin exclusión).
     */
    public Autor buscarDuplicado(String nombre, String numControl, Integer idProyecto) {
        StringBuilder jpql = new StringBuilder("SELECT a FROM Autor a WHERE (");
        jpql.append("LOWER(a.nombre) = :nombre");
        boolean conControl = numControl != null && !numControl.isEmpty();
        if (conControl) {
            jpql.append(" OR a.numControl = :nc");
        }
        jpql.append(")");
        if (idProyecto != null) {
            jpql.append(" AND a.idProyecto.idProyecto <> :idProyecto");
        }
        jpql.append(" ORDER BY a.idAutor");
        TypedQuery<Autor> q = em.createQuery(jpql.toString(), Autor.class)
                .setParameter("nombre", nombre.toLowerCase(Locale.ROOT));
        if (conControl) {
            q.setParameter("nc", numControl);
        }
        if (idProyecto != null) {
            q.setParameter("idProyecto", idProyecto);
        }
        q.setMaxResults(1);
        List<Autor> r = q.getResultList();
        return r.isEmpty() ? null : r.get(0);
    }
}
