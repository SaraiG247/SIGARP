package logica_negocio;

import acceso_datos.AreaFacade;
import acceso_datos.DocenteFacade;
import acceso_datos.EmpresaFacade;
import acceso_datos.EtiquetaFacade;
import acceso_datos.TecnologiaFacade;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import java.util.List;
import modelo.Area;
import modelo.Docente;
import modelo.Empresa;
import modelo.Etiqueta;
import modelo.Tecnologia;

/**
 * Catálogos del acervo: áreas, empresas, tecnologías, etiquetas y docentes.
 * Cualquiera puede consultarlos (se usan en los filtros); solo el
 * administrador los modifica.
 */
@Stateless
@LocalBean
public class LnCatalogos {

    @EJB
    private AreaFacade areaF;

    @EJB
    private EmpresaFacade empresaF;

    @EJB
    private TecnologiaFacade tecnologiaF;

    @EJB
    private EtiquetaFacade etiquetaF;

    @EJB
    private DocenteFacade docenteF;

    @EJB
    private LnBitacora lnBitacora;

    // ===================== Consulta =====================

    @PermitAll
    public List<Area> listarAreas() {
        return areaF.listarOrdenados();
    }

    @PermitAll
    public List<Empresa> listarEmpresas() {
        return empresaF.listarOrdenados();
    }

    @PermitAll
    public List<Tecnologia> listarTecnologias() {
        return tecnologiaF.listarOrdenados();
    }

    @PermitAll
    public List<Etiqueta> listarEtiquetas() {
        return etiquetaF.listarOrdenados();
    }

    @PermitAll
    public List<Docente> listarDocentes() {
        return docenteF.listarOrdenados();
    }

    // ===================== Áreas =====================

    @RolesAllowed(Roles.ADMIN)
    public void guardarArea(Integer id, String nombre) {
        nombre = Validaciones.texto(nombre, "El nombre del área", 2, 100);
        Area existente = areaF.buscarPorNombre(nombre);
        if (existente != null && !existente.getIdArea().equals(id)) {
            throw new NegocioException("Ya existe el área «" + nombre + "».");
        }
        Area a = id == null ? new Area() : areaF.find(id);
        if (a == null) {
            throw new NegocioException("El área ya no existe.");
        }
        a.setNombre(nombre);
        if (id == null) {
            areaF.create(a);
        } else {
            areaF.edit(a);
        }
        lnBitacora.registrar(id == null ? LnBitacora.CREAR : LnBitacora.EDITAR, "area", a.getIdArea(), nombre);
    }

    @RolesAllowed(Roles.ADMIN)
    public void eliminarArea(Integer id) {
        Area a = areaF.find(id);
        if (a == null) {
            throw new NegocioException("El área ya no existe.");
        }
        long n = areaF.contarProyectos(id);
        if (n > 0) {
            throw new NegocioException("No se puede eliminar «" + a.getNombre() + "»: la usan " + n + " proyecto(s).");
        }
        areaF.remove(a);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "area", id, a.getNombre());
    }

    // ===================== Empresas =====================

    @RolesAllowed(Roles.ADMIN)
    public void guardarEmpresa(Integer id, String nombre, String sector) {
        Empresa e = id == null ? new Empresa() : empresaF.find(id);
        if (e == null) {
            throw new NegocioException("La empresa ya no existe.");
        }
        llenarEmpresa(e, id, nombre, sector);
        if (id == null) {
            empresaF.create(e);
        } else {
            empresaF.edit(e);
        }
        lnBitacora.registrar(id == null ? LnBitacora.CREAR : LnBitacora.EDITAR, "empresa", e.getIdEmpresa(), e.getNombre());
    }

    /** La usa el registro de proyectos cuando la empresa no está en el catálogo. */
    public Empresa crearEmpresaSiNoExiste(String nombre, String sector) {
        nombre = Validaciones.texto(nombre, "El nombre de la empresa", 2, 150);
        Empresa existente = empresaF.buscarPorNombre(nombre);
        if (existente != null) {
            return existente;
        }
        Empresa e = new Empresa();
        llenarEmpresa(e, null, nombre, sector);
        empresaF.create(e);
        lnBitacora.registrar(LnBitacora.CREAR, "empresa", e.getIdEmpresa(), e.getNombre());
        return e;
    }

    private void llenarEmpresa(Empresa e, Integer id, String nombre, String sector) {
        nombre = Validaciones.texto(nombre, "El nombre de la empresa", 2, 150);
        Empresa existente = empresaF.buscarPorNombre(nombre);
        if (existente != null && !existente.getIdEmpresa().equals(id)) {
            throw new NegocioException("Ya existe la empresa «" + nombre + "».");
        }
        e.setNombre(nombre);
        e.setSector(Validaciones.textoOpcional(sector, "El sector", 100));
    }

    @RolesAllowed(Roles.ADMIN)
    public void eliminarEmpresa(Integer id) {
        Empresa e = empresaF.find(id);
        if (e == null) {
            throw new NegocioException("La empresa ya no existe.");
        }
        long n = empresaF.contarProyectos(id);
        if (n > 0) {
            throw new NegocioException("No se puede eliminar «" + e.getNombre() + "»: la usan " + n + " proyecto(s).");
        }
        empresaF.remove(e);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "empresa", id, e.getNombre());
    }

    // ===================== Tecnologías =====================

    @RolesAllowed(Roles.ADMIN)
    public void guardarTecnologia(Integer id, String nombre) {
        nombre = Validaciones.texto(nombre, "El nombre de la tecnología", 1, 80);
        Tecnologia existente = tecnologiaF.buscarPorNombre(nombre);
        if (existente != null && !existente.getIdTecnologia().equals(id)) {
            throw new NegocioException("Ya existe la tecnología «" + nombre + "».");
        }
        Tecnologia t = id == null ? new Tecnologia() : tecnologiaF.find(id);
        if (t == null) {
            throw new NegocioException("La tecnología ya no existe.");
        }
        t.setNombre(nombre);
        if (id == null) {
            tecnologiaF.create(t);
        } else {
            tecnologiaF.edit(t);
        }
        lnBitacora.registrar(id == null ? LnBitacora.CREAR : LnBitacora.EDITAR, "tecnologia", t.getIdTecnologia(), nombre);
    }

    @RolesAllowed(Roles.ADMIN)
    public void eliminarTecnologia(Integer id) {
        Tecnologia t = tecnologiaF.find(id);
        if (t == null) {
            throw new NegocioException("La tecnología ya no existe.");
        }
        long n = tecnologiaF.contarProyectos(id);
        if (n > 0) {
            throw new NegocioException("No se puede eliminar «" + t.getNombre() + "»: la usan " + n + " proyecto(s).");
        }
        tecnologiaF.remove(t);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "tecnologia", id, t.getNombre());
    }

    // ===================== Etiquetas =====================

    @RolesAllowed(Roles.ADMIN)
    public void guardarEtiqueta(Integer id, String nombre) {
        nombre = normalizarEtiqueta(nombre);
        Etiqueta existente = etiquetaF.buscarPorNombre(nombre);
        if (existente != null && !existente.getIdEtiqueta().equals(id)) {
            throw new NegocioException("Ya existe la etiqueta «" + nombre + "».");
        }
        Etiqueta e = id == null ? new Etiqueta() : etiquetaF.find(id);
        if (e == null) {
            throw new NegocioException("La etiqueta ya no existe.");
        }
        e.setNombre(nombre);
        if (id == null) {
            etiquetaF.create(e);
        } else {
            etiquetaF.edit(e);
        }
        lnBitacora.registrar(id == null ? LnBitacora.CREAR : LnBitacora.EDITAR, "etiqueta", e.getIdEtiqueta(), nombre);
    }

    @RolesAllowed(Roles.ADMIN)
    public void eliminarEtiqueta(Integer id) {
        Etiqueta e = etiquetaF.find(id);
        if (e == null) {
            throw new NegocioException("La etiqueta ya no existe.");
        }
        long n = etiquetaF.contarProyectos(id);
        if (n > 0) {
            throw new NegocioException("No se puede eliminar «" + e.getNombre() + "»: la usan " + n + " proyecto(s). "
                    + "Quítala primero de esos proyectos.");
        }
        etiquetaF.remove(e);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "etiqueta", id, e.getNombre());
    }

    /** La usa el registro de proyectos para las etiquetas nuevas que escribe el usuario. */
    public Etiqueta obtenerOCrearEtiqueta(String nombre) {
        nombre = normalizarEtiqueta(nombre);
        Etiqueta e = etiquetaF.buscarPorNombre(nombre);
        if (e == null) {
            e = new Etiqueta();
            e.setNombre(nombre);
            etiquetaF.create(e);
            lnBitacora.registrar(LnBitacora.CREAR, "etiqueta", e.getIdEtiqueta(), nombre);
        }
        return e;
    }

    private String normalizarEtiqueta(String nombre) {
        nombre = Validaciones.texto(nombre, "La etiqueta", 2, 60).toLowerCase();
        if (nombre.startsWith("#")) {
            nombre = nombre.substring(1).trim();
        }
        return Validaciones.texto(nombre, "La etiqueta", 2, 60);
    }

    // ===================== Docentes =====================

    @RolesAllowed(Roles.ADMIN)
    public void guardarDocente(Integer id, String nombre, String correo) {
        nombre = Validaciones.texto(nombre, "El nombre del docente", 3, 120);
        if (!Validaciones.esNombrePersona(nombre)) {
            throw new NegocioException("El nombre del docente solo puede tener letras y espacios.");
        }
        correo = Validaciones.textoOpcional(correo, "El correo", 120);
        if (correo != null) {
            correo = correo.toLowerCase();
            if (!Validaciones.esCorreo(correo)) {
                throw new NegocioException("El correo del docente no es válido.");
            }
        }
        Docente existente = docenteF.buscarPorNombre(nombre);
        if (existente != null && !existente.getIdDocente().equals(id)) {
            throw new NegocioException("Ya existe el docente «" + nombre + "».");
        }
        Docente d = id == null ? new Docente() : docenteF.find(id);
        if (d == null) {
            throw new NegocioException("El docente ya no existe.");
        }
        d.setNombre(nombre);
        d.setCorreo(correo);
        if (id == null) {
            docenteF.create(d);
        } else {
            docenteF.edit(d);
        }
        lnBitacora.registrar(id == null ? LnBitacora.CREAR : LnBitacora.EDITAR, "docente", d.getIdDocente(), nombre);
    }

    @RolesAllowed(Roles.ADMIN)
    public void eliminarDocente(Integer id) {
        Docente d = docenteF.find(id);
        if (d == null) {
            throw new NegocioException("El docente ya no existe.");
        }
        long n = docenteF.contarProyectos(id);
        if (n > 0) {
            throw new NegocioException("No se puede eliminar a «" + d.getNombre() + "»: es asesor de " + n + " proyecto(s).");
        }
        docenteF.remove(d);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "docente", id, d.getNombre());
    }
}
