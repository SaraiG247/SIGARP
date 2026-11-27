package controlador;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;
import logica_negocio.PoliticaPassword;

/**
 * Valida la política de contraseña en la página (antes de llegar al EJB).
 * Uso: <p:password ... validator="validadorPassword"/> o <f:validator validatorId="validadorPassword"/>
 */
@FacesValidator("validadorPassword")
public class ValidadorPassword implements Validator<String> {

    @Override
    public void validate(FacesContext ctx, UIComponent componente, String valor) {
        if (valor != null && !valor.isEmpty() && !PoliticaPassword.cumple(valor)) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Contraseña no válida", PoliticaPassword.DESCRIPCION));
        }
    }
}
