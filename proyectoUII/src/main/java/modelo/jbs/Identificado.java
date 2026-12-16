package modelo.jbs;

import java.io.Serializable;
import java.security.Principal;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import modelo.Usuario;
import modelo.seguridad.ConfiguracionSeguridad;

/**
 * Expone a las páginas (oIdentificado.identificado, .administrador, .cliente,
 * .usuario.clave) la identidad y el rol que Jakarta Security tiene del usuario.
 */
@Named("oIdentificado")
@RequestScoped
public class Identificado implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private SecurityContext securityContext;

    public Usuario getUsuario() {
        Principal p = securityContext.getCallerPrincipal();
        if (p == null) {
            return null;
        }
        Usuario oUsu = new Usuario();
        oUsu.setClave(p.getName());
        return oUsu;
    }

    public boolean isIdentificado() {
        return securityContext.getCallerPrincipal() != null;
    }

    public boolean isCliente() {
        return securityContext.isCallerInRole(ConfiguracionSeguridad.ROL_CLIENTE);
    }

    public boolean isAdministrador() {
        return securityContext.isCallerInRole(ConfiguracionSeguridad.ROL_ADMIN);
    }
}
