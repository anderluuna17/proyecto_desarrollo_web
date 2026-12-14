package modelo;

import java.sql.Date;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Vector;

/**
 * Clase que realiza el acceso a la base de datos.
 * Driver, sUrl, sUsr, sPwd están fijos, pero deben leerse de un archivo encriptado
 * Autor: Beatriz A. Olivares Zepahua
 * Fecha: Enero 2004
 */
public final class AccesoDatos implements AutoCloseable {

    private static String sUrl = null;  // sUrl de conexión
    private static String sUsr = null; // Usuario
    private static String sPwd = null;  // Contraseña
    private java.sql.Connection oConexion;  // La conexión
    
   public AccesoDatos() throws Exception {
        sUrl = "jdbc:postgresql://localhost/tiendasw";
        sUsr = "usrtiendasw";
        sPwd = "usrtiendasw";
    }

    /**
     * Realiza la conexión a la base de datos.
     */
    public void conectar() throws Exception {
		
        try 
		{
            // Solo registra el driver (el JDBC 4 lo autoregistra, pero no siempre si va dentro del WAR)
            Class.forName("org.postgresql.Driver");
            oConexion = DriverManager.getConnection(sUrl, sUsr, sPwd);
        } catch(SQLException e) {
            throw e;
        }
    }

    /**
     * Realiza la desconexión a la base de datos.
     */
    public void desconectar() throws Exception {
        close();
    }

    /**
     * Cierra la conexión si está abierta. Al implementar AutoCloseable permite
     * try-with-resources y reemplaza a finalize(), deprecado desde Java 9.
     */
    @Override
    public void close() throws SQLException {
        if (oConexion != null) {
            oConexion.close();
            oConexion = null;
        }
    }
        
    /**
     * Realiza una consulta parametrizada y retorna un vector de resultados.
     * El SQL solo debe contener marcadores ? ; los valores se pasan en params
     * y nunca se concatenan al texto de la consulta.
     */
    public synchronized Vector ejecutarConsulta(String psQuery, Object... params) throws Exception {
        try (PreparedStatement ps = oConexion.prepareStatement(psQuery)) {
            asignarParametros(ps, params);
            try (ResultSet rset = ps.executeQuery()) {
                ResultSetMetaData rsmd = rset.getMetaData();
                return convierteAVector(rset, rsmd, rsmd.getColumnCount());
            }
        }
    }

    /**
     * Realiza una modificación de datos parametrizada, retornando
     * el número de registros afectados.
     */
    public synchronized int ejecutarComando(String psStatement, Object... params) throws Exception {
        return ejecutarTransaccion(new String[] { psStatement }, new Object[][] { params });
    }

    /**
     * Ejecuta varias modificaciones parametrizadas en una sola transacción:
     * si una falla, se deshacen todas. psStatements[i] usa los valores pparams[i].
     * Retorna el número total de registros afectados.
     */
    public synchronized int ejecutarTransaccion(String[] psStatements, Object[][] pparams)
            throws Exception {
        int ret = 0;
        try {
            oConexion.setAutoCommit(false);
            for (int i = 0; i < psStatements.length; i++) {
                try (PreparedStatement ps = oConexion.prepareStatement(psStatements[i])) {
                    asignarParametros(ps, pparams[i]);
                    ret += ps.executeUpdate();
                }
            }
            oConexion.commit();
        } catch (SQLException e) {
            oConexion.rollback();
            throw e;
        }
        return ret;
    }

    /** Asigna los valores a los marcadores ? de la sentencia. */
    private void asignarParametros(PreparedStatement ps, Object[] params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p instanceof java.sql.Date) {
                ps.setDate(i + 1, (java.sql.Date) p);
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    /**
     * Recorre un result set y entrega el vector resultante.
     */
    private synchronized Vector convierteAVector( ResultSet rset, 
                                              ResultSetMetaData rsmd,
                                              int nNumCols ) 
            throws Exception {
        Vector vrset = new Vector();
        Vector vrsettmp = null;
        int i=0;
        
        while (rset.next()) {
            vrsettmp = new Vector();
            for (i = 1; i <= nNumCols; i++) {   

                switch (rsmd.getColumnType(i)) {
                case Types.REAL:
                    vrsettmp.addElement(Float.valueOf(rset.getFloat(i)));
                    break;
                case Types.CHAR:
                case Types.VARCHAR:
                    String varchar = "" + doubleQuote(rset.getString(i));
                    vrsettmp.addElement(varchar);
                    break;
                case Types.INTEGER:
                    vrsettmp.addElement(Long.valueOf(rset.getLong(i)));
                    break;
                case Types.SMALLINT:
                    vrsettmp.addElement(Integer.valueOf(rset.getInt(i)));             
                    break;
                case Types.BIGINT:
                case Types.NUMERIC:
                case Types.DECIMAL:
                case Types.DOUBLE:
                    vrsettmp.addElement(Double.valueOf(rset.getDouble(i)));
                    break;
                case Types.DATE:
                case Types.TIME:
                case Types.TIMESTAMP:
                    vrsettmp.addElement((rset.getTimestamp(i)==null?null:new Date(rset.getTimestamp(i).getTime())));
                    break;
               default:
                    String str = "" + rset.getString(i);
                    vrsettmp.addElement(str);
                } //switch  
            }  //for
            vrset.addElement(vrsettmp);
        } //while
        return vrset;
    }
        
    /**
     * Imprime en forma adecuada este objeto.
     * @return String los datos del objeto.
     */
    @Override
    public String toString() {
        StringBuffer s = new StringBuffer();
        s.append("Class = DataAccess \n");
        s.append("    static sUrl  = " + sUrl + "\n");
        s.append("    static sUsr = " + sUsr + "\n");
        s.append("    static sPwd  = " + sPwd + "\n");
        s.append("    oConexion = " + oConexion + "\n");
        return s.toString();
    }
    
    /**
     * Si la cadena contiene comillas en la base de datos, convierte a código.
     * @return String cadena sin las comillas internas.
     */
	private String doubleQuote(String psCadena){
		if(psCadena == null){
			psCadena = "";
		}
		String CadenaEntrada="";
		if(psCadena.equals("")){
			return psCadena;
		} else if(psCadena.equals("\"")){
			return "&quot;";
		} else {
			int indice = -2;
			CadenaEntrada=psCadena;
			while((indice = CadenaEntrada.indexOf("\"",indice+2))!=-1)
				CadenaEntrada=CadenaEntrada.substring(0,CadenaEntrada.indexOf("\"",indice))+"&quot;"+CadenaEntrada.substring(CadenaEntrada.indexOf("\"",indice)+1);
		}
		return CadenaEntrada;
	}
}