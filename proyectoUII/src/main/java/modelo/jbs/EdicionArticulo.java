package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;

@Named("oEdicion")
@SessionScoped
public class EdicionArticulo implements Serializable {
    private String sOpe = "";
    private String claveArticulo = "";
    //private String sDescOpe = "";
    private Articulo oArticulo = new Articulo();

    @Inject
    private SecurityContext securityContext;
    
    public String almacena() {
        String sRet = "consultarCatalogo";
        int nAfec = 0;

        // Solo el rol ADMIN puede agregar, modificar o eliminar artículos
        if (!securityContext.isCallerInRole("ADMIN")) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR, "No tiene permiso para esta operación.", null));
            return null;
        }
        
        try {
            if (this.sOpe.equals("insertar"))
                nAfec = this.oArticulo.insertar();
            else if (this.sOpe.equals("eliminar"))
                nAfec = this.oArticulo.eliminar();
            else
                nAfec = this.oArticulo.modificar();
            if (nAfec <1)
                sRet = "failure";
            sOpe = "";
            claveArticulo = "";
            oArticulo = new Articulo();
        } catch(Exception e) {
            sRet = "error";
            e.printStackTrace();
        }
        return sRet;
    }
    
    public void setArticulo(Articulo oArticulo) {
        this.oArticulo = oArticulo;
    }
    public Articulo getArticulo() {
        if(oArticulo.getClave() == null || oArticulo.getClave().equals("")) {
            try {
                oArticulo.setClave(claveArticulo);
                oArticulo.buscar();
            } catch(Exception e){
                e.printStackTrace();
            }
        }
        return oArticulo;
    }
    
    public String getDescOpe() {
    String sRet="Agregar";
        if (this.sOpe.equals("eliminar"))
            sRet = "Eliminar";
        else if (this.sOpe.equals("modificar"))
            sRet = "Modificar";
        return sRet;
    }
    public String getOpe() { return sOpe; }
    public void setOpe(String sOpe) {
        // Cada vez que se elige una operación (Agregar/Modificar/Eliminar) se
        // descarta el artículo que hubiera quedado en sesión de una edición
        // anterior no guardada; si no, se muestra el artículo viejo.
        this.sOpe = sOpe;
        this.claveArticulo = "";
        this.oArticulo = new Articulo();
    }
    public String getClaveArticulo(){ return claveArticulo; }
    public void setClaveArticulo(String pclave) { this.claveArticulo=pclave; }
}
