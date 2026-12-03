package logica_negocio;

import acceso_datos.AreaFacade;
import acceso_datos.DocenteFacade;
import acceso_datos.EmpresaFacade;
import acceso_datos.EtiquetaFacade;
import acceso_datos.FiltroProyecto;
import acceso_datos.ProyectoFacade;
import acceso_datos.TecnologiaFacade;
import acceso_datos.UsuarioFacade;
import acceso_datos.ValoracionFacade;
import acceso_datos.ArchivoFacade;
import acceso_datos.AutorFacade;
import jakarta.annotation.Resource;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.LocalBean;
import jakarta.ejb.SessionContext;
import jakarta.ejb.Stateless;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import modelo.Archivo;
import modelo.Area;
import modelo.Autor;
import modelo.Docente;
import modelo.Empresa;
import modelo.Etiqueta;
import modelo.Proyecto;
import modelo.Tecnologia;
import modelo.Usuario;

/**
 * Proyectos del acervo: búsqueda, ficha, registro, edición, eliminación,
 * banco de continuación, descarga de archivos y ficha técnica en PDF.
 */
@Stateless
@LocalBean
@DeclareRoles({Roles.ADMIN, Roles.DOCENTE, Roles.ESTUDIANTE})
public class LnProyectos {

    public static final String PUBLICO = "PUBLICO";
    public static final String RESTRINGIDO = "RESTRINGIDO";
    public static final String CONFIDENCIAL = "CONFIDENCIAL";

    private static final Set<String> PERIODOS = new HashSet<>(java.util.Arrays.asList("ENE-JUN", "AGO-DIC"));
    private static final Set<String> NIVELES = new HashSet<>(java.util.Arrays.asList(PUBLICO, RESTRINGIDO, CONFIDENCIAL));
    private static final Set<String> TIPOS_ARCHIVO = new HashSet<>(java.util.Arrays.asList("INFORME", "MANUAL", "SOFTWARE", "OTRO"));

    @EJB
    private ProyectoFacade proyectoF;

    @EJB
    private EmpresaFacade empresaF;

    @EJB
    private AreaFacade areaF;

    @EJB
    private DocenteFacade docenteF;

    @EJB
    private TecnologiaFacade tecnologiaF;

    @EJB
    private EtiquetaFacade etiquetaF;

    @EJB
    private UsuarioFacade usuarioF;

    @EJB
    private ValoracionFacade valoracionF;

    @EJB
    private ArchivoFacade archivoF;

    @EJB
    private AutorFacade autorF;

    @EJB
    private LnCatalogos lnCatalogos;

    @EJB
    private LnBitacora lnBitacora;

    @Resource
    private SessionContext ctx;

    // ===================== Consulta =====================

    /** Búsqueda con filtros. Quien no ha iniciado sesión solo ve proyectos públicos. */
    @PermitAll
        public List<ResumenProyecto> buscar(FiltroProyecto filtro) {
        filtro.setSoloPublicos(!autenticado());
        Usuario yo = ctx.isCallerInRole(Roles.ESTUDIANTE) || ctx.isCallerInRole(Roles.DOCENTE) ? usuarioActual() : null;
        boolean ocultar = yo != null && ctx.isCallerInRole(Roles.ESTUDIANTE) && filtro.isOcultarPropios();
        filtro.setExcluirUsuario(ocultar ? yo.getIdUsuario() : null);
        List<ResumenProyecto> r = new ArrayList<>();
        for (Proyecto p : proyectoF.buscar(filtro)) {
            ResumenProyecto rp = resumen(p);
            rp.setPropio(yo != null && esPropio(p, yo));
            r.add(rp);
        }
        return r;
    }

    @PermitAll
    public List<ResumenProyecto> recientes(int maximo) {
        List<ResumenProyecto> r = new ArrayList<>();
        for (Proyecto p : proyectoF.listarRecientes(maximo, !autenticado())) {
            r.add(resumen(p));
        }
        return r;
    }

    @PermitAll
    public List<Short> aniosRegistrados() {
        return proyectoF.aniosRegistrados();
    }

    @PermitAll
    public FichaProyecto obtenerFicha(Integer idProyecto) {
        Proyecto p = obtener(idProyecto);
        if (!puedeVer(p)) {
            throw new NegocioException("Este proyecto es de consulta restringida. Inicia sesión para verlo.");
        }
        p.getAutorList().size();
        p.getArchivoList().size();
        p.getTecnologiaList().size();
        p.getEtiquetaList().size();

        FichaProyecto f = new FichaProyecto();
        f.setProyecto(p);
        f.setPromedio(valoracionF.promedio(p));
        f.setVotos(valoracionF.contarVotos(p));
        f.setOpiniones(valoracionF.listarPublicadas(p));
        f.setAutenticado(autenticado());
        f.setPuedeDescargar(puedeDescargar(p));
        f.setPuedeEditar(puedeEditar(p));
        f.setVerContacto(autenticado());
        boolean valora = ctx.isCallerInRole(Roles.ESTUDIANTE) || ctx.isCallerInRole(Roles.DOCENTE);
        f.setPuedeValorar(valora);
        if (valora) {
            Usuario u = usuarioActual();
            f.setMiValoracion(valoracionF.buscar(p, u));
        }
        return f;
    }

    /** Proyectos del estudiante con sesión: los que registró o en los que es autor. */
    @RolesAllowed(Roles.ESTUDIANTE)
    public List<ResumenProyecto> misProyectos() {
        List<ResumenProyecto> r = new ArrayList<>();
        for (Proyecto p : proyectoF.listarDeUsuario(usuarioActual())) {
            r.add(resumen(p));
        }
        return r;
    }

    @RolesAllowed(Roles.ADMIN)
    public List<ResumenProyecto> listarTodos() {
        List<ResumenProyecto> r = new ArrayList<>();
        for (Proyecto p : proyectoF.listarTodos()) {
            r.add(resumen(p));
        }
        return r;
    }

    /** Banco de continuación: proyectos que sus autores ofrecen para extender. */
    @PermitAll
    public List<ResumenProyecto> bancoContinuacion() {
        FiltroProyecto f = new FiltroProyecto();
        f.setSoloContinuacion(true);
        return buscar(f);
    }

    // ===================== Formulario (registrar / editar) =====================

    /** Carga un proyecto existente en el formulario de edición. */
    @RolesAllowed({Roles.ADMIN, Roles.ESTUDIANTE})
    public FormProyecto cargarFormulario(Integer idProyecto) {
        Proyecto p = obtener(idProyecto);
        if (!puedeEditar(p)) {
            throw new NegocioException("No puedes editar este proyecto.");
        }
        FormProyecto f = new FormProyecto();
        f.setIdProyecto(p.getIdProyecto());
        f.setTitulo(p.getTitulo());
        f.setResumen(p.getResumen());
        f.setAnio((int) p.getAnio());
        f.setPeriodo(p.getPeriodo());
        f.setMetodologia(p.getMetodologia());
        f.setEnlaceRepositorio(p.getEnlaceRepositorio());
        f.setIdEmpresa(p.getIdEmpresa().getIdEmpresa());
        f.setIdArea(p.getIdArea().getIdArea());
        f.setIdDocente(p.getIdDocenteAsesor() != null ? p.getIdDocenteAsesor().getIdDocente() : null);
        for (Tecnologia t : p.getTecnologiaList()) {
            f.getIdsTecnologias().add(t.getIdTecnologia());
        }
        for (Etiqueta e : p.getEtiquetaList()) {
            f.getIdsEtiquetas().add(e.getIdEtiqueta());
        }
        f.setNivelConfidencialidad(p.getNivelConfidencialidad());
        f.setDisponibleContinuacion(p.getDisponibleContinuacion());
        f.setPropuestaContinuacion(p.getPropuestaContinuacion());
        for (Autor a : p.getAutorList()) {
            AutorForm af = new AutorForm();
            af.setIdAutor(a.getIdAutor());
            af.setNombre(a.getNombre());
            af.setNumControl(a.getNumControl());
            af.setCorreo(a.getCorreo());
            af.setTelefono(a.getTelefono());
            af.setAutorizaContacto(a.getAutorizaContacto());
            af.setIdUsuario(a.getIdUsuario() != null ? a.getIdUsuario().getIdUsuario() : null);
            f.getAutores().add(af);
        }
        for (Archivo a : p.getArchivoList()) {
            ArchivoForm af = new ArchivoForm();
            af.setIdArchivo(a.getIdArchivo());
            af.setTipo(a.getTipo());
            af.setNombreOriginal(a.getNombreOriginal());
            af.setTamano(a.getTamanoBytes());
            f.getArchivos().add(af);
        }
        return f;
    }

    /** Formulario vacío; si quien registra es estudiante, ya aparece como primer autor. */
    @RolesAllowed({Roles.ADMIN, Roles.ESTUDIANTE})
    public FormProyecto formularioNuevo() {
        FormProyecto f = new FormProyecto();
        f.setAnio(Validaciones.anioActual());
        if (ctx.isCallerInRole(Roles.ESTUDIANTE)) {
            Usuario u = usuarioActual();
            AutorForm a = new AutorForm();
            a.setNombre(u.getNombre());
            a.setNumControl(u.getNumControl());
            a.setCorreo(u.getCorreo());
            a.setIdUsuario(u.getIdUsuario());
            f.getAutores().add(a);
        }
        return f;
    }

    /**
     * Primer autor ya registrado en la tabla autor con ese nombre o número de
     * control, excluyendo los autores del proyecto que se está editando.
     * Devuelve null si la persona aún no está dada de alta como autora.
     */
    @RolesAllowed({Roles.ADMIN, Roles.ESTUDIANTE})
    public Autor buscarAutorRegistrado(String nombre, String numControl, Integer idProyecto) {
        if (Validaciones.vacio(nombre)) {
            return null;
        }
        return autorF.buscarDuplicado(Validaciones.limpiar(nombre),
                Validaciones.limpiar(numControl).toUpperCase(), idProyecto);
    }

    /** Valida y guarda el proyecto con sus autores, tecnologías, etiquetas y archivos. */
    @RolesAllowed({Roles.ADMIN, Roles.ESTUDIANTE})
    public Integer guardar(FormProyecto f) {
        boolean nuevo = f.getIdProyecto() == null;
        Proyecto p;
        if (nuevo) {
            p = new Proyecto();
            p.setRegistradoPor(usuarioActual());
            p.setFechaRegistro(new Date());
        } else {
            p = obtener(f.getIdProyecto());
            if (!puedeEditar(p)) {
                throw new NegocioException("No puedes editar este proyecto.");
            }
        }

        // ---- Datos generales ----
        String titulo = Validaciones.texto(f.getTitulo(), "El título", 10, 250);
        if (proyectoF.existeTitulo(titulo, f.getIdProyecto())) {
            throw new NegocioException("Ya existe un proyecto con el título «" + titulo + "».");
        }
        p.setTitulo(titulo);
        String resumen = f.getResumen() == null ? "" : f.getResumen().trim();
        if (resumen.length() < 50) {
            throw new NegocioException("El resumen debe tener al menos 50 caracteres (lleva " + resumen.length() + ").");
        }
        if (resumen.length() > 5000) {
            throw new NegocioException("El resumen admite como máximo 5000 caracteres.");
        }
        p.setResumen(resumen);
        if (f.getAnio() == null || f.getAnio() < Validaciones.ANIO_MINIMO || f.getAnio() > Validaciones.anioActual()) {
            throw new NegocioException("El año debe estar entre " + Validaciones.ANIO_MINIMO + " y " + Validaciones.anioActual() + ".");
        }
        p.setAnio(f.getAnio().shortValue());
        if (!PERIODOS.contains(f.getPeriodo())) {
            throw new NegocioException("Selecciona el periodo de la residencia.");
        }
        p.setPeriodo(f.getPeriodo());
        p.setMetodologia(Validaciones.textoOpcional(f.getMetodologia(), "La metodología", 100));
        String enlace = Validaciones.textoOpcional(f.getEnlaceRepositorio(), "El enlace", 300);
        if (enlace != null && !Validaciones.esUrl(enlace)) {
            throw new NegocioException("El enlace debe iniciar con http:// o https://");
        }
        p.setEnlaceRepositorio(enlace);
        if (!NIVELES.contains(f.getNivelConfidencialidad())) {
            throw new NegocioException("Selecciona el nivel de confidencialidad.");
        }
        p.setNivelConfidencialidad(f.getNivelConfidencialidad());

        p.setDisponibleContinuacion(f.isDisponibleContinuacion());
        if (f.isDisponibleContinuacion()) {
            p.setPropuestaContinuacion(Validaciones.texto(f.getPropuestaContinuacion(),
                    "La propuesta de continuación", 20, 2000));
        } else {
            p.setPropuestaContinuacion(null);
        }

        // ---- Catálogos ----
        Empresa empresa;
        if (f.isEmpresaNueva()) {
            empresa = lnCatalogos.crearEmpresaSiNoExiste(f.getNombreEmpresa(), f.getSectorEmpresa());
        } else {
            empresa = f.getIdEmpresa() == null ? null : empresaF.find(f.getIdEmpresa());
            if (empresa == null) {
                throw new NegocioException("Selecciona la empresa donde se realizó la residencia.");
            }
        }
        p.setIdEmpresa(empresa);

        Area area = f.getIdArea() == null ? null : areaF.find(f.getIdArea());
        if (area == null) {
            throw new NegocioException("Selecciona el área del proyecto.");
        }
        p.setIdArea(area);

        Docente docente = null;
        if (f.getIdDocente() != null) {
            docente = docenteF.find(f.getIdDocente());
            if (docente == null) {
                throw new NegocioException("El docente asesor seleccionado ya no existe.");
            }
        }
        p.setIdDocenteAsesor(docente);

        if (f.getIdsTecnologias() == null || f.getIdsTecnologias().isEmpty()) {
            throw new NegocioException("Selecciona al menos una tecnología.");
        }
        List<Tecnologia> tecnologias = new ArrayList<>();
        for (Integer id : f.getIdsTecnologias()) {
            Tecnologia t = tecnologiaF.find(id);
            if (t != null && !tecnologias.contains(t)) {
                tecnologias.add(t);
            }
        }
        if (tecnologias.isEmpty()) {
            throw new NegocioException("Selecciona al menos una tecnología.");
        }
        p.setTecnologiaList(tecnologias);

        List<Etiqueta> etiquetas = new ArrayList<>();
        if (f.getIdsEtiquetas() != null) {
            for (Integer id : f.getIdsEtiquetas()) {
                Etiqueta e = etiquetaF.find(id);
                if (e != null && !etiquetas.contains(e)) {
                    etiquetas.add(e);
                }
            }
        }
        if (!Validaciones.vacio(f.getEtiquetasNuevas())) {
            for (String nombre : f.getEtiquetasNuevas().split(",")) {
                if (!nombre.trim().isEmpty()) {
                    Etiqueta e = lnCatalogos.obtenerOCrearEtiqueta(nombre);
                    if (!etiquetas.contains(e)) {
                        etiquetas.add(e);
                    }
                }
            }
        }
        if (etiquetas.size() > 10) {
            throw new NegocioException("Usa como máximo 10 etiquetas.");
        }
        p.setEtiquetaList(etiquetas);

        // ---- Autores ----
        if (f.getAutores() == null || f.getAutores().isEmpty()) {
            throw new NegocioException("Agrega al menos un autor.");
        }
        Map<Integer, Autor> existentes = new HashMap<>();
        for (Autor a : p.getAutorList()) {
            existentes.put(a.getIdAutor(), a);
        }
        List<Autor> autores = new ArrayList<>();
        Set<String> controles = new HashSet<>();
        Set<String> nombres = new HashSet<>();
        for (AutorForm af : f.getAutores()) {
            validarAutor(af);
            if (af.getNumControl() != null && !controles.add(af.getNumControl())) {
                throw new NegocioException("El número de control " + af.getNumControl() + " está repetido en los autores.");
            }
            if (!nombres.add(af.getNombre().toLowerCase(Locale.ROOT))) {
                throw new NegocioException("El autor «" + af.getNombre() + "» está repetido.");
            }
            Autor registrado = autorF.buscarDuplicado(af.getNombre(), af.getNumControl(), f.getIdProyecto());
            if (registrado != null) {
                String dato = af.getNumControl() != null && registrado.getNumControl() != null
                        && registrado.getNumControl().equalsIgnoreCase(af.getNumControl())
                        ? "el número de control " + af.getNumControl()
                        : "el nombre «" + af.getNombre() + "»";
                throw new NegocioException("Ya existe un autor registrado con " + dato + " en otro proyecto.");
            }
            Autor a = af.getIdAutor() != null && existentes.containsKey(af.getIdAutor())
                    ? existentes.get(af.getIdAutor()) : new Autor();
            a.setNombre(af.getNombre());
            a.setNumControl(af.getNumControl());
            a.setCorreo(af.getCorreo());
            a.setTelefono(af.getTelefono());
            a.setAutorizaContacto(af.isAutorizaContacto());
            a.setIdUsuario(af.getIdUsuario() != null ? usuarioF.find(af.getIdUsuario()) : null);
            a.setIdProyecto(p);
            autores.add(a);
        }
        if (autores.size() > 6) {
            throw new NegocioException("Un proyecto puede tener como máximo 6 autores.");
        }
        p.getAutorList().clear();
        p.getAutorList().addAll(autores);

        // ---- Archivos ----
        List<ArchivoForm> archivos = f.getArchivos() == null ? new ArrayList<>() : f.getArchivos();
        boolean hayInforme = false;
        for (ArchivoForm af : archivos) {
            if (!TIPOS_ARCHIVO.contains(af.getTipo())) {
                throw new NegocioException("Indica el tipo de «" + af.getNombreOriginal() + "».");
            }
            hayInforme |= "INFORME".equals(af.getTipo());
        }
        if (!hayInforme) {
            throw new NegocioException("Adjunta el informe final (al menos un archivo de tipo Informe).");
        }
        if (archivos.size() > 10) {
            throw new NegocioException("Puedes adjuntar como máximo 10 archivos.");
        }

        if (nuevo) {
            proyectoF.create(p);
            proyectoF.flush();
        }

        Set<Integer> conservar = new HashSet<>();
        for (ArchivoForm af : archivos) {
            if (af.getIdArchivo() != null) {
                conservar.add(af.getIdArchivo());
            }
        }
        List<String> porBorrar = new ArrayList<>();
        List<Archivo> quedan = new ArrayList<>();
        for (Archivo a : p.getArchivoList()) {
            if (conservar.contains(a.getIdArchivo())) {
                for (ArchivoForm af : archivos) {
                    if (a.getIdArchivo().equals(af.getIdArchivo())) {
                        a.setTipo(af.getTipo());
                    }
                }
                quedan.add(a);
            } else {
                porBorrar.add(a.getRuta());
            }
        }
        for (ArchivoForm af : archivos) {
            if (af.getIdArchivo() == null) {
                Archivo a = new Archivo();
                a.setIdProyecto(p);
                a.setTipo(af.getTipo());
                a.setNombreOriginal(af.getNombreOriginal().length() > 255
                        ? af.getNombreOriginal().substring(0, 255) : af.getNombreOriginal());
                a.setTamanoBytes(af.getTamano());
                a.setFechaSubida(new Date());
                a.setRuta(AlmacenArchivos.moverAProyecto(af.getRutaTemporal(), p.getIdProyecto(), af.getNombreOriginal()));
                quedan.add(a);
            }
        }
        p.getArchivoList().clear();
        p.getArchivoList().addAll(quedan);

        p = proyectoF.edit(p);
        for (String ruta : porBorrar) {
            AlmacenArchivos.borrar(ruta);
        }

        lnBitacora.registrar(nuevo ? LnBitacora.CREAR : LnBitacora.EDITAR, "proyecto", p.getIdProyecto(),
                (nuevo ? "Registro de «" : "Edición de «") + p.getTitulo() + "»");
        return p.getIdProyecto();
    }

    private void validarAutor(AutorForm a) {
        a.setNombre(Validaciones.texto(a.getNombre(), "El nombre del autor", 3, 120));
        if (!Validaciones.esNombrePersona(a.getNombre())) {
            throw new NegocioException("El nombre «" + a.getNombre() + "» solo puede tener letras y espacios.");
        }
        String nc = Validaciones.limpiar(a.getNumControl()).toUpperCase();
        if (!nc.isEmpty() && !Validaciones.esNumControl(nc)) {
            throw new NegocioException("El número de control de " + a.getNombre() + " debe tener 8 dígitos.");
        }
        a.setNumControl(nc.isEmpty() ? null : nc);
        String correo = Validaciones.limpiar(a.getCorreo()).toLowerCase();
        if (!correo.isEmpty() && !Validaciones.esCorreo(correo)) {
            throw new NegocioException("El correo de " + a.getNombre() + " no es válido.");
        }
        a.setCorreo(correo.isEmpty() ? null : correo);
        String tel = Validaciones.limpiar(a.getTelefono()).replaceAll("[\\s-]", "");
        if (!tel.isEmpty() && !Validaciones.esTelefono(tel)) {
            throw new NegocioException("El teléfono de " + a.getNombre() + " debe tener 10 dígitos.");
        }
        a.setTelefono(tel.isEmpty() ? null : tel);
        if (a.isAutorizaContacto() && a.getCorreo() == null && a.getTelefono() == null) {
            throw new NegocioException(a.getNombre() + " autorizó el contacto: escribe su correo o teléfono.");
        }
    }

    // ===================== Cambios =====================

    @RolesAllowed(Roles.ADMIN)
    public void eliminar(Integer idProyecto) {
        Proyecto p = obtener(idProyecto);
        String titulo = p.getTitulo();
        proyectoF.remove(p);
        AlmacenArchivos.borrarCarpetaProyecto(idProyecto);
        lnBitacora.registrar(LnBitacora.ELIMINAR, "proyecto", idProyecto, "Eliminación de «" + titulo + "»");
    }

    @RolesAllowed({Roles.ADMIN, Roles.ESTUDIANTE})
    public void cambiarContinuacion(Integer idProyecto, boolean disponible, String propuesta) {
        Proyecto p = obtener(idProyecto);
        if (!puedeEditar(p)) {
            throw new NegocioException("Solo los autores o la Oficina de Vinculación pueden cambiar esto.");
        }
        if (disponible) {
            p.setPropuestaContinuacion(Validaciones.texto(propuesta, "La propuesta de continuación", 20, 2000));
        }
        p.setDisponibleContinuacion(disponible);
        proyectoF.edit(p);
        lnBitacora.registrar(LnBitacora.EDITAR, "proyecto", idProyecto,
                (disponible ? "Disponible" : "Ya no disponible") + " para continuación: «" + p.getTitulo() + "»");
    }

    // ===================== Descargas =====================

    /** Regresa el archivo solo si quien lo pide tiene permiso según la confidencialidad. */
    @PermitAll
    public Archivo archivoParaDescarga(Integer idArchivo) {
        Archivo a = idArchivo == null ? null : archivoF.find(idArchivo);
        if (a == null) {
            throw new NegocioException("El archivo no existe.");
        }
        if (!puedeDescargar(a.getIdProyecto())) {
            throw new NegocioException("No tienes permiso para descargar este archivo.");
        }
        return a;
    }

    @PermitAll
    public Path rutaFisica(Archivo a) {
        return AlmacenArchivos.resolver(a.getRuta());
    }

    /** Ficha técnica del proyecto en PDF. */
    @PermitAll
    public byte[] fichaPdf(Integer idProyecto, String urlFicha) {
        FichaProyecto ficha = obtenerFicha(idProyecto);
        Proyecto p = ficha.getProyecto();

        DocumentoPdf pdf = new DocumentoPdf("Ficha técnica de proyecto de residencia profesional");
        pdf.titulo(p.getTitulo());
        pdf.subtitulo(p.getIdArea().getNombre() + " · " + p.getAnio()
                + (p.getPeriodo() != null ? " (" + p.getPeriodo() + ")" : "")
                + " · Consulta " + nivelTexto(p.getNivelConfidencialidad()).toLowerCase(Locale.ROOT));

        pdf.seccion("Datos generales");
        pdf.dato("Empresa", p.getIdEmpresa().getNombre()
                + (p.getIdEmpresa().getSector() != null ? " (" + p.getIdEmpresa().getSector() + ")" : ""));
        pdf.dato("Área", p.getIdArea().getNombre());
        pdf.dato("Año y periodo", p.getAnio() + (p.getPeriodo() != null ? " · " + p.getPeriodo() : ""));
        pdf.dato("Docente asesor", p.getIdDocenteAsesor() != null ? p.getIdDocenteAsesor().getNombre() : null);
        pdf.dato("Metodología", p.getMetodologia());
        pdf.dato("Confidencialidad", nivelTexto(p.getNivelConfidencialidad()));
        pdf.dato("Valoración", ficha.getVotos() == 0 ? "Sin valoraciones"
                : ficha.getPromedioTexto() + " de 5 (" + ficha.getVotos() + " opiniones)");
        pdf.dato("Registrado", new SimpleDateFormat("dd/MM/yyyy").format(p.getFechaRegistro()));

        pdf.seccion("Resumen");
        pdf.parrafo(p.getResumen());

        pdf.seccion("Tecnologías y etiquetas");
        pdf.dato("Tecnologías", unir(p.getTecnologiaList()));
        pdf.dato("Etiquetas", unir(p.getEtiquetaList()));

        pdf.seccion("Autores");
        for (Autor a : p.getAutorList()) {
            StringBuilder s = new StringBuilder(a.getNombre());
            if (a.getNumControl() != null) {
                s.append(" · No. de control ").append(a.getNumControl());
            }
            if (a.getAutorizaContacto() && ficha.isVerContacto()) {
                if (a.getCorreo() != null) {
                    s.append(" · ").append(a.getCorreo());
                }
                if (a.getTelefono() != null) {
                    s.append(" · Tel. ").append(a.getTelefono());
                }
            }
            pdf.vineta(s.toString());
        }

        pdf.seccion("Expediente");
        if (p.getArchivoList().isEmpty()) {
            pdf.parrafo("Sin archivos registrados.");
        }
        for (Archivo a : p.getArchivoList()) {
            pdf.vineta(tipoTexto(a.getTipo()) + ": " + a.getNombreOriginal() + " (" + AlmacenArchivos.tamanoLegible(a.getTamanoBytes()) + ")");
        }

        if (p.getDisponibleContinuacion()) {
            pdf.seccion("Propuesta de continuación");
            pdf.parrafo(p.getPropuestaContinuacion());
        }

        pdf.seccion("Enlaces");
        pdf.dato("Ficha en SIGARP", urlFicha);
        if (p.getEnlaceRepositorio() != null) {
            pdf.dato("Repositorio", p.getEnlaceRepositorio());
        }
        return pdf.generar();
    }

    // ===================== Permisos =====================

    private boolean autenticado() {
        return ctx.isCallerInRole(Roles.ADMIN) || ctx.isCallerInRole(Roles.DOCENTE) || ctx.isCallerInRole(Roles.ESTUDIANTE);
    }

    private boolean puedeVer(Proyecto p) {
        return PUBLICO.equals(p.getNivelConfidencialidad()) || autenticado();
    }

    private boolean esAutor(Proyecto p) {
        if (!ctx.isCallerInRole(Roles.ESTUDIANTE)) {
            return false;
        }
        return proyectoF.esAutorORegistrante(p.getIdProyecto(), usuarioActual());
    }
    
        /** Autores, quien lo registró y su docente asesor no califican su propio proyecto. */
    public boolean esPropio(Proyecto p, Usuario u) {
        if (proyectoF.esAutorORegistrante(p.getIdProyecto(), u)) {
            return true;
        }
        Docente asesor = p.getIdDocenteAsesor();
        return asesor != null && asesor.getIdUsuario() != null && asesor.getIdUsuario().equals(u);
    }

    private boolean puedeEditar(Proyecto p) {
        return ctx.isCallerInRole(Roles.ADMIN) || esAutor(p);
    }

    /**
     * Público: cualquier usuario con sesión. Restringido: docentes, administración y autores.
     * Confidencial: administración y autores.
     */
    private boolean puedeDescargar(Proyecto p) {
        if (!autenticado()) {
            return false;
        }
        if (ctx.isCallerInRole(Roles.ADMIN) || PUBLICO.equals(p.getNivelConfidencialidad())) {
            return true;
        }
        if (RESTRINGIDO.equals(p.getNivelConfidencialidad()) && ctx.isCallerInRole(Roles.DOCENTE)) {
            return true;
        }
        return esAutor(p);
    }

    // ===================== Apoyo =====================

    private ResumenProyecto resumen(Proyecto p) {
        return new ResumenProyecto(p, valoracionF.promedio(p), valoracionF.contarVotos(p));
    }

    private Proyecto obtener(Integer idProyecto) {
        Proyecto p = idProyecto == null ? null : proyectoF.find(idProyecto);
        if (p == null) {
            throw new NegocioException("El proyecto no existe o fue eliminado.");
        }
        return p;
    }

    private Usuario usuarioActual() {
        Usuario u = usuarioF.buscarPorCorreo(ctx.getCallerPrincipal().getName());
        if (u == null) {
            throw new NegocioException("No se encontró tu cuenta.");
        }
        return u;
    }

    private static String unir(List<?> lista) {
        StringBuilder s = new StringBuilder();
        for (Object o : lista) {
            if (s.length() > 0) {
                s.append(", ");
            }
            s.append(o);
        }
        return s.toString();
    }

    public static String nivelTexto(String nivel) {
        if (RESTRINGIDO.equals(nivel)) {
            return "Restringida";
        }
        if (CONFIDENCIAL.equals(nivel)) {
            return "Confidencial";
        }
        return "Pública";
    }

    public static String tipoTexto(String tipo) {
        if ("INFORME".equals(tipo)) {
            return "Informe";
        }
        if ("MANUAL".equals(tipo)) {
            return "Manual";
        }
        if ("SOFTWARE".equals(tipo)) {
            return "Software";
        }
        return "Otro";
    }
}
