import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Genera el hash de una contraseña con el mismo formato que usa
 * Jakarta Security (Pbkdf2PasswordHash) para la tabla usuario.
 *
 * Uso (JDK 17, sin compilar):
 *   java script/HashPassword.java miContraseña
 * Pega el resultado en la columna psswd del usuario.
 */
public class HashPassword {
    // Deben coincidir con ConfiguracionSeguridad.java
    static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    static final int ITERACIONES = 210000;
    static final int SAL_BYTES = 32;
    static final int CLAVE_BYTES = 32;

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("Uso: java script/HashPassword.java <contraseña>");
            System.exit(1);
        }
        byte[] sal = new byte[SAL_BYTES];
        new SecureRandom().nextBytes(sal);
        PBEKeySpec spec = new PBEKeySpec(args[0].toCharArray(), sal, ITERACIONES, CLAVE_BYTES * 8);
        byte[] hash = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        Base64.Encoder b64 = Base64.getEncoder();
        System.out.println(ALGORITMO + ":" + ITERACIONES + ":" + b64.encodeToString(sal) + ":" + b64.encodeToString(hash));
    }
}
