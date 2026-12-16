package modelo;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String clave;
    protected String psswd;
    
    transient AccesoDatos oAD = null;
    
    public void setClave(String clave) { this.clave = clave; }
    public String getClave() { return this.clave; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getPsswd() { return this.psswd; }
    
    /**
     * Da de alta un usuario administrador. La contraseña debe llegar ya con hash
     * (ver script/HashPassword.java); la autenticación la hace Jakarta Security.
     */
    public int insertar() throws Exception {
        int nRet = 0;
        String sQuery = "";
        
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Usuario.insertar: error de programación, faltan datos");
	}
	else {
            sQuery = "insert into usuario (clave, psswd, rol)" +
                    " values (?, ?, 'ADMIN')";

            /*Si oAD es nulo, tiene que crearlo y conectarlo, de otro modo
              supone que ya viene conectado*/
            if (oAD == null){
                try (AccesoDatos ad = new AccesoDatos()) {
                    ad.conectar();
                    nRet = ad.ejecutarComando(sQuery, this.clave, this.psswd);
                }
            }
            else{
		nRet = oAD.ejecutarComando(sQuery, this.clave, this.psswd);
            }
	}
        return nRet;
    }
}