package modelo.seguridad;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.AutoApplySession;
import jakarta.security.enterprise.authentication.mechanism.http.HttpAuthenticationMechanism;
import jakarta.security.enterprise.authentication.mechanism.http.HttpMessageContext;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStoreHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Mecanismo de autenticación: el formulario de login (LoginJB) lo invoca con
 * SecurityContext.authenticate(); si las credenciales son válidas, la identidad
 * queda en la sesión (@AutoApplySession). Si alguien pide una página protegida
 * sin haber iniciado sesión, se le manda al login.
 */
@ApplicationScoped
@AutoApplySession
public class MecanismoAutenticacion implements HttpAuthenticationMechanism {

    @Inject
    private IdentityStoreHandler identityStoreHandler;

    @Override
    public AuthenticationStatus validateRequest(HttpServletRequest request,
            HttpServletResponse response, HttpMessageContext context) {

        if (context.isAuthenticationRequest()) {
            Credential credencial = context.getAuthParameters().getCredential();
            CredentialValidationResult resultado = identityStoreHandler.validate(credencial);
            if (resultado.getStatus() == CredentialValidationResult.Status.VALID) {
                return context.notifyContainerAboutLogin(resultado);
            }
            return AuthenticationStatus.SEND_FAILURE;
        }

        if (context.isProtected() && context.getCallerPrincipal() == null) {
            return context.redirect(request.getContextPath() + "/faces/login.xhtml");
        }
        return context.doNothing();
    }
}
