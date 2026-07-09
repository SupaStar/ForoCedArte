package model.clases;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

@Entity
@Table(name = "clases")
@SQLDelete(sql = "UPDATE clases SET activo = false WHERE id_clas = ?")
@Where(clause = "activo = 1")
public class Clase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_clas")
    private int idClas;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "costo", nullable = false)
    private int costo;

    @Column(name = "dias", nullable = false)
    private String dias;

    @Column(name = "lunes", nullable = false)
    private String lunes;

    @Column(name = "martes", nullable = false)
    private String martes;

    @Column(name = "miercoles", nullable = false)
    private String miercoles;

    @Column(name = "jueves", nullable = false)
    private String jueves;

    @Column(name = "viernes", nullable = false)
    private String viernes;

    @Column(name = "sabado", nullable = false)
    private String sabado;

    @Column(name = "domingo", nullable = false)
    private String domingo;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public Clase() {
    }

    public int getIdClas() {
        return idClas;
    }

    public void setIdClas(int idClas) {
        this.idClas = idClas;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getCosto() {
        return costo;
    }

    public void setCosto(int costo) {
        this.costo = costo;
    }

    public String getDias() {
        return dias;
    }

    public void setDias(String dias) {
        this.dias = dias;
    }

    public String getLunes() {
        return lunes;
    }

    public void setLunes(String lunes) {
        this.lunes = lunes;
    }

    public String getMartes() {
        return martes;
    }

    public void setMartes(String martes) {
        this.martes = martes;
    }

    public String getMiercoles() {
        return miercoles;
    }

    public void setMiercoles(String miercoles) {
        this.miercoles = miercoles;
    }

    public String getJueves() {
        return jueves;
    }

    public void setJueves(String jueves) {
        this.jueves = jueves;
    }

    public String getViernes() {
        return viernes;
    }

    public void setViernes(String viernes) {
        this.viernes = viernes;
    }

    public String getSabado() {
        return sabado;
    }

    public void setSabado(String sabado) {
        this.sabado = sabado;
    }

    public String getDomingo() {
        return domingo;
    }

    public void setDomingo(String domingo) {
        this.domingo = domingo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
