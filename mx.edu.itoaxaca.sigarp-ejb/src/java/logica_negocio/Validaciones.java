package logica_negocio;

import java.time.Year;
import java.util.regex.Pattern;

/** Reglas de formato que comparten la lógica de negocio y las páginas. */
public final class Validaciones {

    public static final String REGEX_CORREO = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String REGEX_NUM_CONTROL = "^[A-Za-z]?\\d{8}$";
    public static final String REGEX_TELEFONO = "^\\d{10}$";
    public static final String REGEX_NOMBRE = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ .'-]+$";
    public static final String REGEX_URL = "^https?://\\S+$";

    public static final int ANIO_MINIMO = 2000;
    public static final long TAMANO_MAXIMO_ARCHIVO = 50L * 1024 * 1024;

    private static final Pattern CORREO = Pattern.compile(REGEX_CORREO);
    private static final Pattern NUM_CONTROL = Pattern.compile(REGEX_NUM_CONTROL);
    private static final Pattern TELEFONO = Pattern.compile(REGEX_TELEFONO);
    private static final Pattern NOMBRE = Pattern.compile(REGEX_NOMBRE);
    private static final Pattern URL = Pattern.compile(REGEX_URL);

    private Validaciones() {
    }

    public static String limpiar(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }

    public static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean esCorreo(String s) {
        return s != null && CORREO.matcher(s.trim()).matches();
    }

    public static boolean esNumControl(String s) {
        return s != null && NUM_CONTROL.matcher(s.trim()).matches();
    }

    public static boolean esTelefono(String s) {
        return s != null && TELEFONO.matcher(s.trim()).matches();
    }

    public static boolean esNombrePersona(String s) {
        return s != null && NOMBRE.matcher(s.trim()).matches();
    }

    public static boolean esUrl(String s) {
        return s != null && URL.matcher(s.trim()).matches();
    }

    public static int anioActual() {
        return Year.now().getValue();
    }

    /** Lanza NegocioException si el texto no tiene la longitud indicada. */
    public static String texto(String valor, String campo, int min, int max) {
        String v = limpiar(valor);
        if (v.isEmpty()) {
            throw new NegocioException(campo + " es obligatorio.");
        }
        if (v.length() < min) {
            throw new NegocioException(campo + " debe tener al menos " + min + " caracteres.");
        }
        if (v.length() > max) {
            throw new NegocioException(campo + " admite como máximo " + max + " caracteres.");
        }
        return v;
    }

    /** Igual que texto(), pero el campo puede quedar vacío (regresa null). */
    public static String textoOpcional(String valor, String campo, int max) {
        String v = limpiar(valor);
        if (v.isEmpty()) {
            return null;
        }
        if (v.length() > max) {
            throw new NegocioException(campo + " admite como máximo " + max + " caracteres.");
        }
        return v;
    }
}
