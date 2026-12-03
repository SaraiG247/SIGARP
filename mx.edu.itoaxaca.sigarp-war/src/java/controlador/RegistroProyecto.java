package controlador;

import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import logica_negocio.AlmacenArchivos;
import logica_negocio.ArchivoForm;
import logica_negocio.AutorForm;
import logica_negocio.FormProyecto;
import logica_negocio.LnProyectos;
import logica_negocio.NegocioException;
import logica_negocio.Validaciones;
import modelo.Autor;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

/**
 * Control del formulario de proyecto (registrar y editar). Lo usan
 * vista/estudiante/registrar.xhtml y vista/administracion/proyecto.xhtml.
 */
@Named
@ViewScoped
public class RegistroProyecto implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

        /** Metodologías del menú; "Otra" muestra un campo para escribirla. */
    public static final List<String> METODOLOGIAS = Arrays.asList(
            "Scrum", "Kanban", "Programación Extrema (XP)", "Cascada", "Modelo en V", "Espiral",
            "Prototipos", "Incremental", "RUP", "Desarrollo Rápido de Aplicaciones (RAD)", "Lean",
            "Metodología propia");
    public static final String OTRA = "OTRA";

    private Integer id;
    private FormProyecto form;
    private String metodologiaOpcion;
    private String metodologiaOtra;
    
    private AutorForm nuevoAutor = new AutorForm();
    private String error;

        public void iniciar() {
        if (form != null) {
            return;
        }
        try {
            form = id == null ? lnProyectos.formularioNuevo() : lnProyectos.cargarFormulario(id);
            String m = form.getMetodologia();
            if (m == null || m.trim().isEmpty()) {
                metodologiaOpcion = null;
            } else if (METODOLOGIAS.contains(m)) {
                metodologiaOpcion = m;
            } else {
                metodologiaOpcion = OTRA;
                metodologiaOtra = m;
            }
        } catch (NegocioException e) {
            error = e.getMessage();
        }
    }

    // ===================== Autores =====================

    public void agregarAutor() {
        String base = "formProyecto:";
        boolean ok = true;
        String nombre = Validaciones.limpiar(nuevoAutor.getNombre());
        if (nombre.length() < 3) {
            Mensajes.errorEn(base + "autorNombre", "Escribe el nombre completo del autor (mínimo 3 caracteres).");
            ok = false;
        } else if (!Validaciones.esNombrePersona(nombre)) {
            Mensajes.errorEn(base + "autorNombre", "El nombre solo puede tener letras y espacios.");
            ok = false;
        }
        String nc = Validaciones.limpiar(nuevoAutor.getNumControl()).toUpperCase();
        if (!nc.isEmpty() && !Validaciones.esNumControl(nc)) {
            Mensajes.errorEn(base + "autorControl", "El número de control debe tener 8 dígitos.");
            ok = false;
        }
        String correo = Validaciones.limpiar(nuevoAutor.getCorreo()).toLowerCase();
        if (!correo.isEmpty() && !Validaciones.esCorreo(correo)) {
            Mensajes.errorEn(base + "autorCorreo", "El correo no es válido.");
            ok = false;
        }
        String tel = Validaciones.limpiar(nuevoAutor.getTelefono()).replaceAll("[\\s-]", "");
        if (!tel.isEmpty() && !Validaciones.esTelefono(tel)) {
            Mensajes.errorEn(base + "autorTelefono", "El teléfono debe tener 10 dígitos.");
            ok = false;
        }
        if (nuevoAutor.isAutorizaContacto() && correo.isEmpty() && tel.isEmpty()) {
            Mensajes.errorEn(base + "autorCorreo", "Si autoriza el contacto, escribe su correo o teléfono.");
            ok = false;
        }
        if (form.getAutores().size() >= 6) {
            Mensajes.errorEn(base + "autorNombre", "Un proyecto puede tener como máximo 6 autores.");
            ok = false;
        }
        for (AutorForm a : form.getAutores()) {
            if (!nc.isEmpty() && nc.equalsIgnoreCase(a.getNumControl())) {
                Mensajes.errorEn(base + "autorControl", "Ese número de control ya está en la lista de autores.");
                ok = false;
            }
            if (nombre.equalsIgnoreCase(Validaciones.limpiar(a.getNombre()))) {
                Mensajes.errorEn(base + "autorNombre", "«" + nombre + "» ya está en la lista de autores.");
                ok = false;
            }
        }
        if (ok) {
            Autor registrado = lnProyectos.buscarAutorRegistrado(nombre,
                    nc.isEmpty() ? null : nc, form.getIdProyecto());
            if (registrado != null) {
                if (nc.equalsIgnoreCase(registrado.getNumControl())) {
                    Mensajes.errorEn(base + "autorControl",
                            "Ese número de control ya está registrado como autor en otro proyecto.");
                } else {
                    Mensajes.errorEn(base + "autorNombre",
                            "«" + nombre + "» ya está registrado como autor en otro proyecto.");
                }
                ok = false;
            }
        }
        if (!ok) {
            return;
        }
        nuevoAutor.setNombre(nombre);
        nuevoAutor.setNumControl(nc.isEmpty() ? null : nc);
        nuevoAutor.setCorreo(correo.isEmpty() ? null : correo);
        nuevoAutor.setTelefono(tel.isEmpty() ? null : tel);
        form.getAutores().add(nuevoAutor);
        nuevoAutor = new AutorForm();
    }

    public void quitarAutor(AutorForm a) {
        form.getAutores().remove(a);
    }

    // ===================== Archivos =====================

    public void subirArchivo(FileUploadEvent evento) {
        UploadedFile archivo = evento.getFile();
        String nombre = Paths.get(archivo.getFileName()).getFileName().toString();
        Path temporal = null;
        try {
            if (form.getArchivos().size() >= 10) {
                throw new NegocioException("Puedes adjuntar como máximo 10 archivos.");
            }
            try (InputStream in = archivo.getInputStream()) {
                temporal = AlmacenArchivos.guardarTemporal(in);
            }
            long tamano = Files.size(temporal);
            byte[] inicio = new byte[4];
            try (InputStream in = Files.newInputStream(temporal)) {
                int leidos = in.read(inicio);
                if (leidos < 4) {
                    inicio = java.util.Arrays.copyOf(inicio, Math.max(leidos, 0));
                }
            }
            AlmacenArchivos.validar(nombre, tamano, inicio);

            ArchivoForm af = new ArchivoForm();
            af.setNombreOriginal(nombre);
            af.setRutaTemporal(temporal.toString());
            af.setTamano(tamano);
            af.setTipo(tipoSugerido(nombre));
            form.getArchivos().add(af);
            Mensajes.info("Se adjuntó «" + nombre + "».");
        } catch (NegocioException e) {
            borrarTemporal(temporal);
            Mensajes.error(e.getMessage());
        } catch (IOException e) {
            borrarTemporal(temporal);
            Mensajes.error("No se pudo recibir «" + nombre + "». Intenta de nuevo.");
        }
    }

    public void quitarArchivo(ArchivoForm a) {
        form.getArchivos().remove(a);
        if (a.isNuevo()) {
            borrarTemporal(Paths.get(a.getRutaTemporal()));
        }
    }

    private String tipoSugerido(String nombre) {
        if ("zip".equals(AlmacenArchivos.extension(nombre))) {
            return "SOFTWARE";
        }
        for (ArchivoForm a : form.getArchivos()) {
            if ("INFORME".equals(a.getTipo())) {
                return "MANUAL";
            }
        }
        return "INFORME";
    }

    private void borrarTemporal(Path p) {
        if (p != null) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException e) {
                // Se limpia después; no afecta al usuario
            }
        }
    }

    // ===================== Guardar =====================

    public String guardar() {
        if (!Validaciones.vacio(nuevoAutor.getNombre())) {
            Mensajes.errorEn("formProyecto:autorNombre", "Pulsa «Agregar autor» para incluir a "
                    + nuevoAutor.getNombre().trim() + " o borra su nombre.");
            return null;
        }
                if (OTRA.equals(metodologiaOpcion)) {
            String otra = Validaciones.limpiar(metodologiaOtra);
            if (otra.length() < 2) {
                Mensajes.errorEn("formProyecto:metodologiaOtra", "Escribe el nombre de la metodología.");
                return null;
            }
            form.setMetodologia(otra);
        } else {
            form.setMetodologia(metodologiaOpcion);
        }
        try {
            Integer guardado = lnProyectos.guardar(form);
            Mensajes.conservar();
            Mensajes.info(form.getIdProyecto() == null
                    ? "El proyecto se registró en el acervo."
                    : "Los cambios del proyecto se guardaron.");
            return "/vista/publico/proyecto?faces-redirect=true&id=" + guardado;
        } catch (NegocioException e) {
            Mensajes.errorEn("formProyecto", e.getMessage());
            return null;
        }
    }

    public String getVolver() {
        boolean admin = FacesContext.getCurrentInstance().getExternalContext().isUserInRole("ADMIN");
        return admin ? "/vista/administracion/proyectos" : "/vista/estudiante/mis-proyectos";
    }

    public boolean isEdicion() {
        return form != null && form.getIdProyecto() != null;
    }

    public int getLargoResumen() {
        return form == null || form.getResumen() == null ? 0 : form.getResumen().trim().length();
    }

    public long getTamanoMaximo() {
        return Validaciones.TAMANO_MAXIMO_ARCHIVO;
    }

    public int getAnioActual() {
        return Validaciones.anioActual();
    }
    
        public List<String> getMetodologias() {
        return METODOLOGIAS;
    }

        public boolean isEscribirMetodologia() {
        return OTRA.equals(metodologiaOpcion);
    }

    public String getMetodologiaOpcion() {
        return metodologiaOpcion;
    }

    public void setMetodologiaOpcion(String metodologiaOpcion) {
        this.metodologiaOpcion = metodologiaOpcion;
    }

    public String getMetodologiaOtra() {
        return metodologiaOtra;
    }

    public void setMetodologiaOtra(String metodologiaOtra) {
        this.metodologiaOtra = metodologiaOtra;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public FormProyecto getForm() {
        return form;
    }

    public AutorForm getNuevoAutor() {
        return nuevoAutor;
    }

    public String getError() {
        return error;
    }
}
