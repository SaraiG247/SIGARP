package controlador;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import logica_negocio.LnProyectos;
import logica_negocio.NegocioException;
import modelo.Archivo;

/**
 * Descargas:
 *   /descargas/ficha?id=N    ficha técnica del proyecto en PDF
 *   /descargas/archivo?id=N  archivo del expediente (según la confidencialidad)
 * Los permisos los revisa LnProyectos.
 */
@WebServlet(urlPatterns = "/descargas/*")
public class DescargaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnProyectos lnProyectos;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String accion = req.getPathInfo() == null ? "" : req.getPathInfo();
        Integer id = numero(req.getParameter("id"));
        if (id == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            if ("/ficha".equals(accion)) {
                String url = urlBase(req) + "/vista/publico/proyecto.xhtml?id=" + id;
                byte[] pdf = lnProyectos.fichaPdf(id, url);
                enviarEncabezados(resp, "application/pdf", "Ficha_SIGARP_" + id + ".pdf", pdf.length);
                try (OutputStream out = resp.getOutputStream()) {
                    out.write(pdf);
                }
            } else if ("/archivo".equals(accion)) {
                Archivo a = lnProyectos.archivoParaDescarga(id);
                Path ruta = lnProyectos.rutaFisica(a);
                if (!Files.exists(ruta)) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                String tipo = a.getNombreOriginal().toLowerCase().endsWith(".pdf") ? "application/pdf" : "application/zip";
                enviarEncabezados(resp, tipo, a.getNombreOriginal(), Files.size(ruta));
                try (OutputStream out = resp.getOutputStream()) {
                    Files.copy(ruta, out);
                }
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (NegocioException e) {
            if (req.getUserPrincipal() == null) {
                resp.sendRedirect(req.getContextPath() + "/vista/acceso/login.xhtml");
            } else {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            }
        }
    }

    private void enviarEncabezados(HttpServletResponse resp, String tipo, String nombre, long largo) {
        String ascii = nombre.replaceAll("[^A-Za-z0-9._-]", "_");
        String utf8 = URLEncoder.encode(nombre, StandardCharsets.UTF_8).replace("+", "%20");
        resp.setContentType(tipo);
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + ascii + "\"; filename*=UTF-8''" + utf8);
        resp.setContentLengthLong(largo);
        resp.setHeader("X-Content-Type-Options", "nosniff");
    }

    private String urlBase(HttpServletRequest req) {
        String base = getServletContext().getInitParameter("sigarp.URL_BASE");
        if (base == null || base.trim().isEmpty()) {
            base = req.getScheme() + "://" + req.getServerName() + ":" + req.getServerPort() + req.getContextPath();
        }
        base = base.trim();
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }

    private static Integer numero(String s) {
        try {
            return s == null ? null : Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
