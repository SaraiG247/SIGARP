package logica_negocio;

import acceso_datos.EmpresaFacade;
import acceso_datos.ProyectoFacade;
import acceso_datos.UsuarioFacade;
import acceso_datos.ValoracionFacade;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import java.util.ArrayList;
import java.util.List;

/** Indicadores del acervo para el panel de estadísticas y el panel de administración. */
@Stateless
@LocalBean
public class LnEstadisticas {

    @EJB
    private ProyectoFacade proyectoF;

    @EJB
    private EmpresaFacade empresaF;

    @EJB
    private UsuarioFacade usuarioF;

    @EJB
    private ValoracionFacade valoracionF;

    private void validarRango(Integer desde, Integer hasta) {
        if (desde != null && hasta != null && desde > hasta) {
            throw new NegocioException("El año inicial no puede ser mayor que el año final.");
        }
    }

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE})
    public long totalProyectos(Integer desde, Integer hasta, Integer idArea) {
        validarRango(desde, hasta);
        return proyectoF.contarFiltrados(desde, hasta, idArea);
    }

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE})
    public List<Conteo> tecnologias(Integer desde, Integer hasta, Integer idArea) {
        validarRango(desde, hasta);
        return aConteos(proyectoF.topTecnologias(desde, hasta, idArea, 10));
    }

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE})
    public List<Conteo> empresas(Integer desde, Integer hasta, Integer idArea) {
        validarRango(desde, hasta);
        return aConteos(proyectoF.topEmpresas(desde, hasta, idArea, 10));
    }

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE})
    public List<Conteo> areas(Integer desde, Integer hasta, Integer idArea) {
        validarRango(desde, hasta);
        return aConteos(proyectoF.topAreas(desde, hasta, idArea, 10));
    }

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE})
    public List<Conteo> metodologias(Integer desde, Integer hasta, Integer idArea) {
        validarRango(desde, hasta);
        return aConteos(proyectoF.porMetodologia(desde, hasta, idArea, 8));
    }

    @RolesAllowed({Roles.ADMIN, Roles.DOCENTE})
    public List<Conteo> porAnio(Integer desde, Integer hasta, Integer idArea) {
        validarRango(desde, hasta);
        return aConteos(proyectoF.porAnio(desde, hasta, idArea));
    }

    /** Números del panel de administración: proyectos, pendientes, usuarios, empresas. */
    @RolesAllowed(Roles.ADMIN)
    public long[] resumenAdministracion() {
        return new long[]{
            proyectoF.count(),
            valoracionF.contarPorEstado(LnValoraciones.PENDIENTE),
            usuarioF.count(),
            empresaF.count()
        };
    }

    private List<Conteo> aConteos(List<Object[]> filas) {
        long max = 0;
        for (Object[] f : filas) {
            max = Math.max(max, ((Number) f[1]).longValue());
        }
        List<Conteo> r = new ArrayList<>();
        for (Object[] f : filas) {
            long total = ((Number) f[1]).longValue();
            int pct = max == 0 ? 0 : (int) Math.max(4, Math.round(total * 100.0 / max));
            r.add(new Conteo(String.valueOf(f[0]), total, pct));
        }
        return r;
    }
}
