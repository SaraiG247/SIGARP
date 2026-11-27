package logica_negocio;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Guarda los archivos del expediente en disco.
 * Carpeta: la propiedad de sistema "sigarp.archivos" o, si no existe,
 * la carpeta sigarp-archivos dentro de la carpeta del usuario
 * (en Windows: C:/Users/usuario/sigarp-archivos).
 */
public final class AlmacenArchivos {

    private static final Logger LOG = Logger.getLogger(AlmacenArchivos.class.getName());

    private AlmacenArchivos() {
    }

    public static Path carpetaBase() {
        String propia = System.getProperty("sigarp.archivos");
        Path base = (propia != null && !propia.trim().isEmpty())
                ? Paths.get(propia.trim())
                : Paths.get(System.getProperty("user.home"), "sigarp-archivos");
        return base.toAbsolutePath().normalize();
    }

    /** Revisa extensión, tamaño y que el contenido sea de verdad PDF o ZIP. */
    public static void validar(String nombre, long tamano, byte[] inicio) {
        String ext = extension(nombre);
        if (!"pdf".equals(ext) && !"zip".equals(ext)) {
            throw new NegocioException("«" + nombre + "» no es PDF ni ZIP. Solo se aceptan esos formatos.");
        }
        if (tamano <= 0) {
            throw new NegocioException("«" + nombre + "» está vacío.");
        }
        if (tamano > Validaciones.TAMANO_MAXIMO_ARCHIVO) {
            throw new NegocioException("«" + nombre + "» pesa " + tamanoLegible(tamano)
                    + "; el máximo es " + tamanoLegible(Validaciones.TAMANO_MAXIMO_ARCHIVO) + ".");
        }
        boolean esPdf = inicio != null && inicio.length >= 4
                && inicio[0] == '%' && inicio[1] == 'P' && inicio[2] == 'D' && inicio[3] == 'F';
        boolean esZip = inicio != null && inicio.length >= 2 && inicio[0] == 'P' && inicio[1] == 'K';
        if (("pdf".equals(ext) && !esPdf) || ("zip".equals(ext) && !esZip)) {
            throw new NegocioException("«" + nombre + "» está dañado o su contenido no corresponde a un ." + ext + ".");
        }
    }

    /** Guarda lo subido en una carpeta temporal; se mueve a su lugar al guardar el proyecto. */
    public static Path guardarTemporal(InputStream datos) throws IOException {
        Path tmp = carpetaBase().resolve("tmp");
        Files.createDirectories(tmp);
        Path destino = tmp.resolve(UUID.randomUUID().toString() + ".subida");
        Files.copy(datos, destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    /** Mueve un archivo temporal a la carpeta del proyecto y regresa su ruta relativa. */
    static String moverAProyecto(String rutaTemporal, int idProyecto, String nombreOriginal) {
        try {
            Path origen = Paths.get(rutaTemporal).toAbsolutePath().normalize();
            if (!origen.startsWith(carpetaBase().resolve("tmp")) || !Files.exists(origen)) {
                throw new NegocioException("El archivo «" + nombreOriginal + "» ya no está disponible; vuelve a subirlo.");
            }
            String relativa = "proyecto-" + idProyecto + "/"
                    + UUID.randomUUID().toString().substring(0, 8) + "_" + nombreSeguro(nombreOriginal);
            Path destino = carpetaBase().resolve(relativa);
            Files.createDirectories(destino.getParent());
            Files.move(origen, destino, StandardCopyOption.REPLACE_EXISTING);
            return relativa;
        } catch (IOException e) {
            throw new NegocioException("No se pudo guardar «" + nombreOriginal + "» en el servidor.");
        }
    }

    /** Ruta física de un archivo guardado (no permite salir de la carpeta base). */
    public static Path resolver(String rutaRelativa) {
        Path p = carpetaBase().resolve(rutaRelativa).normalize();
        if (!p.startsWith(carpetaBase())) {
            throw new NegocioException("Ruta de archivo no válida.");
        }
        return p;
    }

    static void borrar(String rutaRelativa) {
        try {
            Files.deleteIfExists(resolver(rutaRelativa));
        } catch (IOException | NegocioException e) {
            LOG.log(Level.WARNING, "No se pudo borrar " + rutaRelativa, e);
        }
    }

    static void borrarCarpetaProyecto(int idProyecto) {
        Path carpeta = carpetaBase().resolve("proyecto-" + idProyecto);
        if (!Files.exists(carpeta)) {
            return;
        }
        try (Stream<Path> s = Files.walk(carpeta)) {
            s.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException e) {
                    LOG.log(Level.WARNING, "No se pudo borrar " + p, e);
                }
            });
        } catch (IOException e) {
            LOG.log(Level.WARNING, "No se pudo borrar la carpeta " + carpeta, e);
        }
    }

    public static String extension(String nombre) {
        if (nombre == null || nombre.lastIndexOf('.') < 0) {
            return "";
        }
        return nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    public static String tamanoLegible(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        }
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    private static String nombreSeguro(String nombre) {
        String limpio = nombre == null ? "archivo" : nombre.replaceAll("[^A-Za-z0-9._-]", "_");
        return limpio.length() > 120 ? limpio.substring(limpio.length() - 120) : limpio;
    }
}
