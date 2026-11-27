package logica_negocio;

/**
 * Nombres de los roles del sistema. Son constantes para poder usarlas en
 * anotaciones (@RolesAllowed, @DeclareRoles) y deben coincidir con los
 * valores de la columna usuario.rol y con web.xml.
 */
public final class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String DOCENTE = "DOCENTE";
    public static final String ESTUDIANTE = "ESTUDIANTE";

    private Roles() {
    }

    public static boolean esValido(String rol) {
        return ADMIN.equals(rol) || DOCENTE.equals(rol) || ESTUDIANTE.equals(rol);
    }

    /** Texto para mostrar en pantalla. */
    public static String etiqueta(String rol) {
        if (rol == null) {
            return "";
        }
        switch (rol) {
            case ADMIN:
                return "Administrador";
            case DOCENTE:
                return "Docente";
            case ESTUDIANTE:
                return "Estudiante";
            default:
                return rol;
        }
    }
}
