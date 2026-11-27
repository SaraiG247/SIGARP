package controlador;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import logica_negocio.LnBitacora;
import modelo.Bitacora;

/** Control de vista/administracion/bitacora.xhtml. */
@Named
@ViewScoped
public class AdmBitacora implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private LnBitacora lnBitacora;

    private List<Bitacora> registros;
    private List<Bitacora> filtrados;

    @PostConstruct
    public void init() {
        registros = lnBitacora.listar(500);
    }

    public String severidad(String accion) {
        if ("ELIMINAR".equals(accion)) {
            return "danger";
        }
        if ("CREAR".equals(accion)) {
            return "success";
        }
        if ("MODERAR".equals(accion)) {
            return "warning";
        }
        return "info";
    }

    public List<Bitacora> getRegistros() {
        return registros;
    }

    public List<Bitacora> getFiltrados() {
        return filtrados;
    }

    public void setFiltrados(List<Bitacora> filtrados) {
        this.filtrados = filtrados;
    }
}
