package modelo.jbs;

import java.io.Serializable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.Password;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Named("oLogin")
@RequestScoped
public class LoginJB implements Serializable {
    private static final long serialVersionUID = 1L;
    private String cve;
    private String pwd;

    @Inject
    private SecurityContext securityContext;

    public String getCve(){return cve;}
    public void setCve(String value){cve = value;}
    public String getPwd(){return pwd;}
    public void setPwd(String value){pwd = value;}

    /** Valida las credenciales con Jakarta Security (contraseña con hash, rol en la BD). */
    public String login() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ExternalContext ec = facesContext.getExternalContext();
        AuthenticationStatus estado = securityContext.authenticate(
                (HttpServletRequest) ec.getRequest(),
                (HttpServletResponse) ec.getResponse(),
                AuthenticationParameters.withParams()
                        .credential(new UsernamePasswordCredential(cve, new Password(pwd))));

        if (estado == AuthenticationStatus.SUCCESS) {
            return "index?faces-redirect=true";
        }
        facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "Usuario o contraseña incorrectos.", null));
        return null;
    }

    public String logout() throws Exception {
        ExternalContext ec = FacesContext.getCurrentInstance().getExternalContext();
        ((HttpServletRequest) ec.getRequest()).logout();
        HttpSession session = (HttpSession) ec.getSession(false);
        if (session != null){
            session.invalidate();
        }
        return "index?faces-redirect=true";
    }
}
