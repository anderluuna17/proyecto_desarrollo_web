package modelo;

public class Cliente extends Usuario {
    private String nombreUsuario;
    private String apellidoP;
    private String apellidoM;
    private String telefonoF;
    private String telefonoC;
    private String correoE;
    
    transient AccesoDatos oAD = null;
    
    public String getNombreUsuario() { return this.nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getApellidoP() { return this.apellidoP; }
    public void setApellidoP(String apellidoP) { this.apellidoP = apellidoP; }
    public String getApellidoM() { return this.apellidoM; }
    public void setApellidoM(String apellidoM) { this.apellidoM = apellidoM; }
    public String getTelefonoF() { return this.telefonoF; }
    public void setTelefonoF(String telefonoF) { this.telefonoF = telefonoF; }
    public String getTelefonoC() { return this.telefonoC; }
    public void setTelefonoC(String telefonoC) { this.telefonoC = telefonoC; }
    public String getCorreoE() { return this.correoE; }
    public void setCorreoE(String correoE) { this.correoE = correoE; }
    
    /**
     * Da de alta usuario y cliente en una transacción. La contraseña debe llegar
     * ya con hash (el bean RegistroCliente se encarga de generarlo).
     */
    public int insertar() throws Exception {
        int nRet = 0;
        
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Cliente.insertar: error de programación, faltan datos");
	} else {
            nRet = 0;
            // Las dos altas van en una sola transacción (usuario y cliente)
            String[] sqls = {
                "insert into usuario (clave, psswd, rol) values (?, ?, 'CLIENTE')",
                "insert into cliente(clave, nombreUsuario, apellidoP, apellidoM, telefonoF, telefonoC, correoE)"
                    + " values (?, ?, ?, ?, ?, ?, ?)"
            };
            Object[][] params = {
                { this.clave, this.psswd },
                { this.clave, this.nombreUsuario, this.apellidoP, this.apellidoM,
                  this.telefonoF, this.telefonoC, this.correoE }
            };

            /*Si oAD es nulo, tiene que crearlo y conectarlo, de otro modo
              supone que ya viene conectado*/
            if (oAD == null){
                try (AccesoDatos ad = new AccesoDatos()) {
                    ad.conectar();
                    nRet = ad.ejecutarTransaccion(sqls, params);
                }
            }
            else{
		nRet = oAD.ejecutarTransaccion(sqls, params);
            }
	}
        return nRet;
    }
}