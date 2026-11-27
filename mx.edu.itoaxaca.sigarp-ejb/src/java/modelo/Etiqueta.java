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
@Table(name = "etiqueta")
@NamedQueries({
    @NamedQuery(name = "Etiqueta.findAll", query = "SELECT x FROM Etiqueta x ORDER BY x.nombre"),
    @NamedQuery(name = "Etiqueta.findByIdEtiqueta", query = "SELECT x FROM Etiqueta x WHERE x.idEtiqueta = :idEtiqueta"),
    @NamedQuery(name = "Etiqueta.findByNombre", query = "SELECT x FROM Etiqueta x WHERE LOWER(x.nombre) = LOWER(:nombre)")})
public class Etiqueta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_etiqueta")
    private Integer idEtiqueta;

    @Basic(optional = false)
    @NotNull
    @Size(min = 2, max = 60)
    @Column(name = "nombre")
    private String nombre;

    public Etiqueta() {
    }

    public Etiqueta(Integer idEtiqueta) {
        this.idEtiqueta = idEtiqueta;
    }

    public Integer getIdEtiqueta() {
        return idEtiqueta;
    }

    public void setIdEtiqueta(Integer idEtiqueta) {
        this.idEtiqueta = idEtiqueta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public int hashCode() {
        return idEtiqueta != null ? idEtiqueta.hashCode() : 0;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Etiqueta)) {
            return false;
        }
        Etiqueta other = (Etiqueta) object;
        return this.idEtiqueta != null && this.idEtiqueta.equals(other.idEtiqueta);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
