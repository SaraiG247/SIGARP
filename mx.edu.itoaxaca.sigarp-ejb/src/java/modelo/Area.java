package modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

@Entity
@Table(name = "area")
@NamedQueries({
    @NamedQuery(name = "Area.findAll", query = "SELECT x FROM Area x ORDER BY x.nombre"),
    @NamedQuery(name = "Area.findByIdArea", query = "SELECT x FROM Area x WHERE x.idArea = :idArea"),
    @NamedQuery(name = "Area.findByNombre", query = "SELECT x FROM Area x WHERE LOWER(x.nombre) = LOWER(:nombre)")})
public class Area implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_area")
    private Integer idArea;

    @Basic(optional = false)
    @NotNull
    @Size(min = 2, max = 100)
    @Column(name = "nombre")
    private String nombre;

    public Area() {
    }

    public Area(Integer idArea) {
        this.idArea = idArea;
    }

    public Integer getIdArea() {
        return idArea;
    }

    public void setIdArea(Integer idArea) {
        this.idArea = idArea;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public int hashCode() {
        return idArea != null ? idArea.hashCode() : 0;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Area)) {
            return false;
        }
        Area other = (Area) object;
        return this.idArea != null && this.idArea.equals(other.idArea);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
