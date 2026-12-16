package modelo.seguridad;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.identitystore.DatabaseIdentityStoreDefinition;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

/**
 * Configuración de Jakarta Security: valida usuario y contraseña contra la
 * tabla usuario (pool jdbc/tiendasw) y entrega el rol (columna rol) como grupo.
 * Las contraseñas se guardan con PBKDF2; los parámetros deben coincidir con los
 * de script/HashPassword.java.
 */
@DatabaseIdentityStoreDefinition(
        dataSourceLookup = "jdbc/tiendasw",
        callerQuery = "select psswd from usuario where clave = ?",
        groupsQuery = "select rol from usuario where clave = ?",
        hashAlgorithm = Pbkdf2PasswordHash.class,
        hashAlgorithmParameters = {
            "Pbkdf2PasswordHash.Algorithm=" + ConfiguracionSeguridad.ALGORITMO,
            "Pbkdf2PasswordHash.Iterations=" + ConfiguracionSeguridad.ITERACIONES,
            "Pbkdf2PasswordHash.SaltSizeBytes=32",
            "Pbkdf2PasswordHash.KeySizeBytes=32"
        })
@ApplicationScoped
public class ConfiguracionSeguridad {
    public static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    public static final String ITERACIONES = "210000";

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_CLIENTE = "CLIENTE";
}
