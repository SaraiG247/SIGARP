package acceso_datos;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Proyecto;
import modelo.Usuario;

@Stateless
public class ProyectoFacade extends AbstractFacade<Proyecto> {

    @PersistenceContext(unitName = "mx.edu.itoaxaca.sigarp-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public ProyectoFacade() {
        super(Proyecto.class);
    }

    public void flush() {
        em.flush();
    }

    public List<Proyecto> listarTodos() {
        return em.createNamedQuery("Proyecto.findAll", Proyecto.class).getResultList();
    }

    public List<Proyecto> listarRecientes(int maximo, boolean soloPublicos) {
        String jpql = "SELECT p FROM Proyecto p"
                + (soloPublicos ? " WHERE p.nivelConfidencialidad = 'PUBLICO'" : "")
                + " ORDER BY p.fechaRegistro DESC";
        return em.createQuery(jpql, Proyecto.class).setMaxResults(maximo).getResultList();
    }

    /** Proyectos que registró el usuario o en los que aparece como autor. */
    public List<Proyecto> listarDeUsuario(Usuario usuario) {
        return em.createQuery("SELECT DISTINCT p FROM Proyecto p LEFT JOIN p.autorList a "
                + "WHERE p.registradoPor = :u OR a.idUsuario = :u ORDER BY p.fechaRegistro DESC", Proyecto.class)
                .setParameter("u", usuario)
                .getResultList();
    }

    public boolean esAutorORegistrante(Integer idProyecto, Usuario usuario) {
        Long n = em.createQuery("SELECT COUNT(p) FROM Proyecto p LEFT JOIN p.autorList a "
                + "WHERE p.idProyecto = :id AND (p.registradoPor = :u OR a.idUsuario = :u)", Long.class)
                .setParameter("id", idProyecto)
                .setParameter("u", usuario)
                .getSingleResult();
        return n > 0;
    }

    public long contarRegistradosPor(Usuario usuario) {
        return em.createQuery("SELECT COUNT(p) FROM Proyecto p WHERE p.registradoPor = :u", Long.class)
                .setParameter("u", usuario)
                .getSingleResult();
    }

    public boolean existeTitulo(String titulo, Integer excluirId) {
        String jpql = "SELECT COUNT(p) FROM Proyecto p WHERE LOWER(p.titulo) = LOWER(:t)"
                + (excluirId != null ? " AND p.idProyecto <> :id" : "");
        TypedQuery<Long> q = em.createQuery(jpql, Long.class).setParameter("t", titulo);
        if (excluirId != null) {
            q.setParameter("id", excluirId);
        }
        return q.getSingleResult() > 0;
    }

    /** Búsqueda con filtros combinados: un proyecto aparece solo si cumple todos. */
    public List<Proyecto> buscar(FiltroProyecto f) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM Proyecto p WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        if (f.getTexto() != null && !f.getTexto().trim().isEmpty()) {
            String[] palabras = f.getTexto().trim().toLowerCase().split("\\s+");
            for (int i = 0; i < palabras.length && i < 6; i++) {
                String n = "t" + i; 
                jpql.append(" AND (LOWER(p.titulo) LIKE :").append(n)
                        .append(" OR LOWER(p.resumen) LIKE :").append(n)
                        .append(" OR LOWER(p.metodologia) LIKE :").append(n)
                        .append(" OR LOWER(p.idEmpresa.nombre) LIKE :").append(n)
                        .append(" OR EXISTS (SELECT t FROM Proyecto p2 JOIN p2.tecnologiaList t WHERE p2 = p AND LOWER(t.nombre) LIKE :").append(n).append(")")
                        .append(" OR EXISTS (SELECT e FROM Proyecto p3 JOIN p3.etiquetaList e WHERE p3 = p AND LOWER(e.nombre) LIKE :").append(n).append(")")
                        .append(" OR EXISTS (SELECT a FROM Autor a WHERE a.idProyecto = p AND LOWER(a.nombre) LIKE :").append(n).append("))");
                params.put(n, "%" + palabras[i] + "%");
            }
        }
        if (f.getAnio() != null) {
            jpql.append(" AND p.anio = :anio");
            params.put("anio", f.getAnio().shortValue());
        }
        if (f.getIdArea() != null) {
            jpql.append(" AND p.idArea.idArea = :area");
            params.put("area", f.getIdArea());
        }
        if (f.getIdEmpresa() != null) {
            jpql.append(" AND p.idEmpresa.idEmpresa = :empresa");
            params.put("empresa", f.getIdEmpresa());
        }
        if (f.getIdDocente() != null) {
            jpql.append(" AND p.idDocenteAsesor.idDocente = :docente");
            params.put("docente", f.getIdDocente());
        }
        if (f.getIdTecnologia() != null) {
            jpql.append(" AND EXISTS (SELECT t FROM Proyecto pt JOIN pt.tecnologiaList t WHERE pt = p AND t.idTecnologia = :tec)");
            params.put("tec", f.getIdTecnologia());
        }
        if (f.getIdsEtiquetas() != null) {
            int i = 0;
            for (Integer idEtiqueta : f.getIdsEtiquetas()) {
                String n = "e" + i++;
                jpql.append(" AND EXISTS (SELECT e FROM Proyecto pe JOIN pe.etiquetaList e WHERE pe = p AND e.idEtiqueta = :")
                        .append(n).append(")");
                params.put(n, idEtiqueta);
            }
        }
        if (f.isSoloPublicos()) {
            jpql.append(" AND p.nivelConfidencialidad = 'PUBLICO'");
        }
        if (f.isSoloContinuacion()) {
            jpql.append(" AND p.disponibleContinuacion = true");
        }
                if (f.getExcluirUsuario() != null) {
            jpql.append(" AND p.registradoPor.idUsuario <> :yo")
                    .append(" AND NOT EXISTS (SELECT a FROM Autor a WHERE a.idProyecto = p AND a.idUsuario.idUsuario = :yo)");
            params.put("yo", f.getExcluirUsuario());
        }
        jpql.append(" ORDER BY p.anio DESC, p.titulo");

        TypedQuery<Proyecto> q = em.createQuery(jpql.toString(), Proyecto.class);
        for (Map.Entry<String, Object> e : params.entrySet()) {
            q.setParameter(e.getKey(), e.getValue());
        }
        return q.setMaxResults(200).getResultList();
    }

    public List<Short> aniosRegistrados() {
        return em.createQuery("SELECT DISTINCT p.anio FROM Proyecto p ORDER BY p.anio DESC", Short.class)
                .getResultList();
    }

    // ===================== Estadísticas =====================

    private String condicion(Integer desde, Integer hasta, Integer idArea) {
        StringBuilder c = new StringBuilder(" WHERE 1 = 1");
        if (desde != null) {
            c.append(" AND p.anio >= :desde");
        }
        if (hasta != null) {
            c.append(" AND p.anio <= :hasta");
        }
        if (idArea != null) {
            c.append(" AND p.idArea.idArea = :area");
        }
        return c.toString();
    }

    private List<Object[]> conteo(String select, String join, String group, Integer desde, Integer hasta,
                                  Integer idArea, boolean ordenarPorConteo, int maximo) {
        String jpql = "SELECT " + select + ", COUNT(DISTINCT p.idProyecto) FROM Proyecto p " + join
                + condicion(desde, hasta, idArea) + " GROUP BY " + group + " ORDER BY " + group;
        TypedQuery<Object[]> q = em.createQuery(jpql, Object[].class);
        if (desde != null) {
            q.setParameter("desde", desde.shortValue());
        }
        if (hasta != null) {
            q.setParameter("hasta", hasta.shortValue());
        }
        if (idArea != null) {
            q.setParameter("area", idArea);
        }
        List<Object[]> filas = new ArrayList<>();
        for (Object[] fila : q.getResultList()) {
            if (fila[0] != null && !fila[0].toString().trim().isEmpty()) {
                filas.add(fila);
            }
        }
        if (ordenarPorConteo) {
            filas.sort((a, b) -> Long.compare(((Number) b[1]).longValue(), ((Number) a[1]).longValue()));
        }
        if (maximo > 0 && filas.size() > maximo) {
            filas = new ArrayList<>(filas.subList(0, maximo));
        }
        return filas;
    }

    public List<Object[]> topTecnologias(Integer desde, Integer hasta, Integer idArea, int maximo) {
        return conteo("t.nombre", "JOIN p.tecnologiaList t", "t.nombre", desde, hasta, idArea, true, maximo);
    }

    public List<Object[]> topEmpresas(Integer desde, Integer hasta, Integer idArea, int maximo) {
        return conteo("e.nombre", "JOIN p.idEmpresa e", "e.nombre", desde, hasta, idArea, true, maximo);
    }

    public List<Object[]> topAreas(Integer desde, Integer hasta, Integer idArea, int maximo) {
        return conteo("a.nombre", "JOIN p.idArea a", "a.nombre", desde, hasta, idArea, true, maximo);
    }

    public List<Object[]> porAnio(Integer desde, Integer hasta, Integer idArea) {
        return conteo("p.anio", "", "p.anio", desde, hasta, idArea, false, 0);
    }

    public List<Object[]> porMetodologia(Integer desde, Integer hasta, Integer idArea, int maximo) {
        return conteo("p.metodologia", "", "p.metodologia", desde, hasta, idArea, true, maximo);
    }

    public long contarFiltrados(Integer desde, Integer hasta, Integer idArea) {
        TypedQuery<Long> q = em.createQuery("SELECT COUNT(p) FROM Proyecto p" + condicion(desde, hasta, idArea), Long.class);
        if (desde != null) {
            q.setParameter("desde", desde.shortValue());
        }
        if (hasta != null) {
            q.setParameter("hasta", hasta.shortValue());
        }
        if (idArea != null) {
            q.setParameter("area", idArea);
        }
        return q.getSingleResult();
    }
}
