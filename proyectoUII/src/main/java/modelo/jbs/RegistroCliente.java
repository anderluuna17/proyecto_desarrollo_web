package modelo.jbs;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.Map;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import modelo.Cliente;
import modelo.seguridad.ConfiguracionSeguridad;

/**
 * Bean del formulario de registro de clientes (registrarCliente.xhtml).
 * El formato de cada campo se valida en la página; aquí se comprueba la
 * confirmación de contraseña y se da de alta el cliente.
 */
@Named("oRegistro")
@RequestScoped
public class RegistroCliente implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private Pbkdf2PasswordHash generadorHash;

    private String clave;
    private String psswd;
    private String psswd2;
    private String nombre;
    private String apellidoP;
    private String apellidoM;
    private String telefonoF;
    private String telefonoC;
    private String correoE;

    @PostConstruct
    void iniciar() {
        // Mismos parámetros que el IdentityStore (ConfiguracionSeguridad)
        generadorHash.initialize(Map.of(
                "Pbkdf2PasswordHash.Algorithm", ConfiguracionSeguridad.ALGORITMO,
                "Pbkdf2PasswordHash.Iterations", ConfiguracionSeguridad.ITERACIONES,
                "Pbkdf2PasswordHash.SaltSizeBytes", "32",
                "Pbkdf2PasswordHash.KeySizeBytes", "32"));
    }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getPsswd() { return psswd; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getPsswd2() { return psswd2; }
    public void setPsswd2(String psswd2) { this.psswd2 = psswd2; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellidoP() { return apellidoP; }
    public void setApellidoP(String apellidoP) { this.apellidoP = apellidoP; }
    public String getApellidoM() { return apellidoM; }
    public void setApellidoM(String apellidoM) { this.apellidoM = apellidoM; }
    public String getTelefonoF() { return telefonoF; }
    public void setTelefonoF(String telefonoF) { this.telefonoF = telefonoF; }
    public String getTelefonoC() { return telefonoC; }
    public void setTelefonoC(String telefonoC) { this.telefonoC = telefonoC; }
    public String getCorreoE() { return correoE; }
    public void setCorreoE(String correoE) { this.correoE = correoE; }

    /**
     * Da de alta al cliente. Si todo sale bien manda al login con un aviso;
     * si hay un problema se queda en el formulario con un mensaje visible.
     */
    public String registrar() {
        FacesContext ctx = FacesContext.getCurrentInstance();

        if (psswd == null || !psswd.equals(psswd2)) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Las contraseñas no coinciden.", null));
            return null;
        }

        Cliente oCli = new Cliente();
        oCli.setClave(clave);
        oCli.setPsswd(generadorHash.generate(psswd.toCharArray()));
        oCli.setNombreUsuario(nombre);
        oCli.setApellidoP(apellidoP);
        oCli.setApellidoM(apellidoM);
        oCli.setTelefonoF(telefonoF);
        // El teléfono celular es opcional: vacío se guarda como NULL
        oCli.setTelefonoC(telefonoC == null || telefonoC.trim().isEmpty() ? null : telefonoC.trim());
        oCli.setCorreoE(correoE);

        try {
            oCli.insertar();
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {  // clave duplicada
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "El nombre de cuenta \"" + clave + "\" ya existe. Elija otro.", null));
            } else {
                e.printStackTrace();
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "No se pudo completar el registro. Intente de nuevo.", null));
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No se pudo completar el registro. Intente de nuevo.", null));
            return null;
        }

        // Conserva el aviso hasta que se muestre en la página de login
        ctx.getExternalContext().getFlash().setKeepMessages(true);
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Registro exitoso. Ya puede iniciar sesión con la cuenta " + clave + ".", null));
        return "login?faces-redirect=true";
    }
}
