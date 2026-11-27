package logica_negocio;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Generador sencillo de PDF (texto, títulos, secciones y datos en dos columnas)
 * sin bibliotecas externas. Usa las fuentes estándar Helvetica del PDF.
 */
public class DocumentoPdf {

    private static final float ANCHO = 595.28f;
    private static final float ALTO = 841.89f;
    private static final float MARGEN = 50f;
    private static final float ANCHO_UTIL = ANCHO - 2 * MARGEN;
    private static final float LIMITE_INFERIOR = 60f;
    private static final Charset WIN1252 = Charset.forName("windows-1252");

    private static final String AZUL = "0.110 0.224 0.557";
    private static final String GRIS = "0.420 0.447 0.502";
    private static final String NEGRO = "0.122 0.161 0.216";

    private final List<StringBuilder> paginas = new ArrayList<>();
    private StringBuilder actual;
    private float y;
    private final String tituloEncabezado;

    private static Font fuenteNormal;
    private static Font fuenteNegrita;
    private static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    public DocumentoPdf(String tituloEncabezado) {
        this.tituloEncabezado = tituloEncabezado;
        nuevaPagina();
    }

    // ===================== Contenido =====================

    public void titulo(String texto) {
        escribirEnvuelto(texto, true, 17, NEGRO, MARGEN, ANCHO_UTIL, 21);
        y -= 4;
    }

    public void subtitulo(String texto) {
        escribirEnvuelto(texto, false, 10.5f, GRIS, MARGEN, ANCHO_UTIL, 14);
        y -= 6;
    }

    public void seccion(String texto) {
        espacio(30);
        y -= 10;
        texto(MARGEN, y, texto.toUpperCase(Locale.forLanguageTag("es-MX")), true, 10.5f, AZUL);
        y -= 5;
        actual.append(AZUL).append(" RG 0.8 w ").append(f(MARGEN)).append(' ').append(f(y))
                .append(" m ").append(f(ANCHO - MARGEN)).append(' ').append(f(y)).append(" l S\n");
        y -= 14;
    }

    public void parrafo(String texto) {
        if (texto == null) {
            return;
        }
        for (String linea : texto.split("\\r?\\n")) {
            if (linea.trim().isEmpty()) {
                y -= 6;
            } else {
                escribirEnvuelto(linea.trim(), false, 10, NEGRO, MARGEN, ANCHO_UTIL, 14);
            }
        }
        y -= 4;
    }

    /** Fila de dos columnas: dato a la izquierda en negrita, valor a la derecha. */
    public void dato(String clave, String valor) {
        float anchoClave = 150;
        List<String> lineas = envolver(valor == null || valor.isEmpty() ? "—" : valor, false, 10, ANCHO_UTIL - anchoClave);
        espacio(14 * lineas.size());
        texto(MARGEN, y, clave, true, 10, GRIS);
        for (String l : lineas) {
            espacio(14);
            texto(MARGEN + anchoClave, y, l, false, 10, NEGRO);
            y -= 14;
        }
        y -= 2;
    }

    public void vineta(String texto) {
        List<String> lineas = envolver(texto, false, 10, ANCHO_UTIL - 14);
        boolean primera = true;
        for (String l : lineas) {
            espacio(14);
            if (primera) {
                texto(MARGEN + 2, y, "•", true, 10, AZUL);
                primera = false;
            }
            texto(MARGEN + 14, y, l, false, 10, NEGRO);
            y -= 14;
        }
        y -= 1;
    }

    public void nota(String texto) {
        escribirEnvuelto(texto, false, 8.5f, GRIS, MARGEN, ANCHO_UTIL, 11);
    }

    // ===================== Resultado =====================

    public byte[] generar() {
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-MX")).format(new Date());
        int total = paginas.size();
        for (int i = 0; i < total; i++) {
            StringBuilder c = paginas.get(i);
            c.append("0.898 0.906 0.922 RG 0.6 w ").append(f(MARGEN)).append(" 45 m ")
                    .append(f(ANCHO - MARGEN)).append(" 45 l S\n");
            textoEn(c, MARGEN, 32, "SIGARP · Instituto Tecnológico de Oaxaca · Generado el " + fecha, false, 8, GRIS);
            String pag = "Página " + (i + 1) + " de " + total;
            textoEn(c, ANCHO - MARGEN - ancho(pag, false, 8), 32, pag, false, 8, GRIS);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        escribir(out, "%PDF-1.4\n%âãÏÓ\n");

        int numObjetos = 4 + 2 * total;
        offsets.add(out.size());
        escribir(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < total; i++) {
            kids.append(5 + 2 * i).append(" 0 R ");
        }
        offsets.add(out.size());
        escribir(out, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + total + " >>\nendobj\n");

        offsets.add(out.size());
        escribir(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");
        offsets.add(out.size());
        escribir(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        for (int i = 0; i < total; i++) {
            int idPagina = 5 + 2 * i;
            int idContenido = idPagina + 1;
            byte[] contenido = paginas.get(i).toString().getBytes(WIN1252);

            offsets.add(out.size());
            escribir(out, idPagina + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + f(ANCHO) + " " + f(ALTO)
                    + "] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + idContenido + " 0 R >>\nendobj\n");

            offsets.add(out.size());
            escribir(out, idContenido + " 0 obj\n<< /Length " + contenido.length + " >>\nstream\n");
            out.write(contenido, 0, contenido.length);
            escribir(out, "\nendstream\nendobj\n");
        }

        int inicioXref = out.size();
        StringBuilder xref = new StringBuilder("xref\n0 " + (numObjetos + 1) + "\n0000000000 65535 f \n");
        for (Integer o : offsets) {
            xref.append(String.format("%010d 00000 n \n", o));
        }
        xref.append("trailer\n<< /Size ").append(numObjetos + 1).append(" /Root 1 0 R >>\nstartxref\n")
                .append(inicioXref).append("\n%%EOF\n");
        escribir(out, xref.toString());
        return out.toByteArray();
    }

    // ===================== Apoyo =====================

    private void nuevaPagina() {
        actual = new StringBuilder();
        paginas.add(actual);
        actual.append(AZUL).append(" rg 0 ").append(f(ALTO - 70)).append(' ').append(f(ANCHO)).append(" 70 re f\n");
        actual.append("0.961 0.702 0.004 rg 0 ").append(f(ALTO - 74)).append(' ').append(f(ANCHO)).append(" 4 re f\n");
        texto(MARGEN, ALTO - 36, "SIGARP", true, 18, "1 1 1");
        texto(MARGEN, ALTO - 54, tituloEncabezado, false, 9.5f, "1 1 1");
        String der = "Oficina de Vinculación · ITO";
        texto(ANCHO - MARGEN - ancho(der, false, 9), ALTO - 36, der, false, 9, "1 1 1");
        y = ALTO - 110;
    }

    private void espacio(float necesario) {
        if (y - necesario < LIMITE_INFERIOR) {
            nuevaPagina();
        }
    }

    private void escribirEnvuelto(String texto, boolean negrita, float tam, String color, float x, float anchoMax, float salto) {
        for (String l : envolver(texto, negrita, tam, anchoMax)) {
            espacio(salto);
            texto(x, y, l, negrita, tam, color);
            y -= salto;
        }
    }

    private List<String> envolver(String texto, boolean negrita, float tam, float anchoMax) {
        List<String> lineas = new ArrayList<>();
        StringBuilder linea = new StringBuilder();
        for (String palabra : texto.split("\\s+")) {
            String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
            if (ancho(prueba, negrita, tam) <= anchoMax || linea.length() == 0) {
                if (linea.length() == 0 && ancho(palabra, negrita, tam) > anchoMax) {
                    String resto = palabra;
                    while (ancho(resto, negrita, tam) > anchoMax && resto.length() > 1) {
                        int corte = resto.length() - 1;
                        while (corte > 1 && ancho(resto.substring(0, corte), negrita, tam) > anchoMax) {
                            corte--;
                        }
                        lineas.add(resto.substring(0, corte));
                        resto = resto.substring(corte);
                    }
                    linea = new StringBuilder(resto);
                } else {
                    linea = new StringBuilder(prueba);
                }
            } else {
                lineas.add(linea.toString());
                linea = new StringBuilder(palabra);
            }
        }
        if (linea.length() > 0) {
            lineas.add(linea.toString());
        }
        return lineas;
    }

    private void texto(float x, float yy, String s, boolean negrita, float tam, String color) {
        textoEn(actual, x, yy, s, negrita, tam, color);
    }

    private static void textoEn(StringBuilder c, float x, float yy, String s, boolean negrita, float tam, String color) {
        c.append("BT ").append(color).append(" rg /").append(negrita ? "F2 " : "F1 ").append(f(tam))
                .append(" Tf ").append(f(x)).append(' ').append(f(yy)).append(" Td (")
                .append(escapar(s)).append(") Tj ET\n");
    }

    private static String escapar(String s) {
        StringBuilder r = new StringBuilder();
        for (char ch : s.toCharArray()) {
            if (ch == '\\' || ch == '(' || ch == ')') {
                r.append('\\').append(ch);
            } else if (ch < 32) {
                r.append(' ');
            } else if (!WIN1252.newEncoder().canEncode(ch)) {
                r.append('?');
            } else {
                r.append(ch);
            }
        }
        return r.toString();
    }

    private static synchronized float ancho(String s, boolean negrita, float tam) {
        try {
            if (fuenteNormal == null) {
                fuenteNormal = new Font("Arial", Font.PLAIN, 100);
                fuenteNegrita = new Font("Arial", Font.BOLD, 100);
            }
            Font fuente = negrita ? fuenteNegrita : fuenteNormal;
            return (float) (fuente.getStringBounds(s, FRC).getWidth() * tam / 100.0);
        } catch (Throwable e) {
            return s.length() * tam * (negrita ? 0.58f : 0.53f);
        }
    }

    private static String f(float v) {
        return String.format(Locale.US, "%.2f", v);
    }

    private static void escribir(ByteArrayOutputStream out, String s) {
        byte[] b = s.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        out.write(b, 0, b.length);
    }
}
