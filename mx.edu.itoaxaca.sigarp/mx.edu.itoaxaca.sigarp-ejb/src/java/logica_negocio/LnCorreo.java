package logica_negocio;

import jakarta.annotation.Resource;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Envío de correos. Usa la "JavaMail Session" que se configura en la consola
 * de Payara con el nombre JNDI mail/sigarp (servidor de Gmail, usuario y
 * contraseña de aplicación). Aquí no va ninguna contraseña.
 *
 * Es @Asynchronous: la página no espera a que el correo salga.
 */
@Stateless
@LocalBean
public class LnCorreo {

    private static final Logger LOG = Logger.getLogger(LnCorreo.class.getName());

    @Resource(lookup = "mail/sigarp")
    private Session sesionCorreo;

    /**
     * Correo con el usuario, la contraseña temporal y el enlace para entrar.
     *
     * @param restablecimiento true si es un restablecimiento hecho por el administrador
     */
    @Asynchronous
    public void enviarCredenciales(String para, String nombre, String usuario,
                                   String passwordTemporal, String urlLogin,
                                   boolean restablecimiento) {
        String asunto = restablecimiento
                ? "SIGARP · Tu contraseña fue restablecida"
                : "SIGARP · Tu cuenta fue creada";
        String intro = restablecimiento
                ? "La Oficina de Vinculación restableció tu contraseña de SIGARP."
                : "La Oficina de Vinculación creó tu cuenta en SIGARP, el acervo de residencias profesionales del ITO.";

        String html =
                "<div style='font-family:Segoe UI,Arial,sans-serif;max-width:520px;color:#1f2937'>"
                + "<div style='background:#1C398E;color:#fff;padding:16px 20px;border-radius:10px 10px 0 0'>"
                + "<strong style='font-size:18px;letter-spacing:1px'>SIGARP</strong></div>"
                + "<div style='border:1px solid #e5e7eb;border-top:none;padding:20px;border-radius:0 0 10px 10px'>"
                + "<p>Hola, " + esc(nombre) + ":</p>"
                + "<p>" + intro + " Estos son tus datos de acceso:</p>"
                + "<table style='background:#f4f6f9;border-radius:8px;padding:12px 16px;margin:12px 0'>"
                + "<tr><td style='padding:4px 12px 4px 0;color:#6b7280'>Usuario</td><td><strong>" + esc(usuario) + "</strong></td></tr>"
                + "<tr><td style='padding:4px 12px 4px 0;color:#6b7280'>Contraseña temporal</td>"
                + "<td><strong style='font-family:Consolas,monospace;font-size:15px'>" + esc(passwordTemporal) + "</strong></td></tr>"
                + "</table>"
                + "<p><a href='" + esc(urlLogin) + "' style='display:inline-block;background:#F5B301;color:#1f2937;"
                + "padding:10px 18px;border-radius:8px;text-decoration:none;font-weight:600'>Entrar a SIGARP</a></p>"
                + "<p style='color:#6b7280;font-size:13px'>Al entrar por primera vez el sistema te pedirá cambiar esta "
                + "contraseña por una propia. No compartas este correo.</p>"
                + "</div></div>";

        enviar(para, asunto, html);
    }

    private void enviar(String para, String asunto, String html) {
        try {
            MimeMessage msg = new MimeMessage(sesionCorreo);
            msg.setFrom();   // usa el "Default Sender Address" configurado en Payara
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(para));
            msg.setSubject(asunto, "UTF-8");
            msg.setContent(html, "text/html; charset=UTF-8");
            Transport.send(msg);
            LOG.log(Level.INFO, "Correo enviado a {0}", para);
        } catch (MessagingException e) {
            // Al ser asíncrono no se puede avisar a la página: queda en el log de Payara.
            LOG.log(Level.SEVERE, "No se pudo enviar el correo a " + para, e);
        }
    }

    /** Escapa texto para meterlo en HTML. */
    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("'", "&#39;").replace("\"", "&quot;");
    }
}
