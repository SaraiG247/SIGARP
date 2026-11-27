package logica_negocio;

import java.security.SecureRandom;
import java.util.regex.Pattern;

/**
 * Reglas de contraseña (igual que MindBox):
 * mínimo 8 caracteres, al menos una mayúscula, un número y un carácter especial.
 */
public final class PoliticaPassword {

    public static final String DESCRIPCION =
            "Mínimo 8 caracteres, con al menos una mayúscula, un número y un carácter especial.";

    private static final Pattern REGLA =
            Pattern.compile("^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,64}$");

    // Sin caracteres que se confunden al leer (O/0, l/1/I)
    private static final String MAYUSCULAS = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijkmnpqrstuvwxyz";
    private static final String NUMEROS = "23456789";
    private static final String ESPECIALES = "!@#$%&*?";
    private static final String TODOS = MAYUSCULAS + MINUSCULAS + NUMEROS + ESPECIALES;

    private static final SecureRandom AZAR = new SecureRandom();

    private PoliticaPassword() {
    }

    public static boolean cumple(String password) {
        return password != null && REGLA.matcher(password).matches();
    }

    /** Lanza NegocioException si la contraseña no cumple la política. */
    public static void validar(String password) {
        if (!cumple(password)) {
            throw new NegocioException("La contraseña no es segura. " + DESCRIPCION);
        }
    }

    /** Genera una contraseña temporal de 12 caracteres que siempre cumple la política. */
    public static String generarTemporal() {
        char[] c = new char[12];
        c[0] = elegir(MAYUSCULAS);
        c[1] = elegir(NUMEROS);
        c[2] = elegir(ESPECIALES);
        c[3] = elegir(MINUSCULAS);
        for (int i = 4; i < c.length; i++) {
            c[i] = elegir(TODOS);
        }
        // Revolver para que el primer carácter no sea siempre mayúscula
        for (int i = c.length - 1; i > 0; i--) {
            int j = AZAR.nextInt(i + 1);
            char t = c[i];
            c[i] = c[j];
            c[j] = t;
        }
        return new String(c);
    }

    private static char elegir(String fuente) {
        return fuente.charAt(AZAR.nextInt(fuente.length()));
    }
}
