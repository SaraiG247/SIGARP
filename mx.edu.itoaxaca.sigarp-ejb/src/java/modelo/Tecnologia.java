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
@Table(name = "tecnologia")
@NamedQueries({
    @NamedQuery(name = "Tecnologia.findAll", query = "SELECT x FROM Tecnologia x ORDER BY x.nombre"),
    @NamedQuery(name = "Tecnologia.findByIdTecnologia", query = "SELECT x FROM Tecnologia x WHERE x.idTecnologia = :idTecnologia"),
    @NamedQuery(name = "Tecnologia.findByNombre", query = "SELECT x FROM Tecnologia x WHERE LOWER(x.nombre) = LOWER(:nombre)")})
public class Tecnologia implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_tecnologia")
    private Integer idTecnologia;

    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 80)
    @Column(name = "nombre")
    private String nombre;

    public Tecnologia() {
    }

    public Tecnologia(Integer idTecnologia) {
        this.idTecnologia = idTecnologia;
    }

    public Integer getIdTecnologia() {
        return idTecnologia;
    }

    public void setIdTecnologia(Integer idTecnologia) {
        this.idTecnologia = idTecnologia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public int hashCode() {
        return idTecnologia != null ? idTecnologia.hashCode() : 0;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Tecnologia)) {
            return false;
        }
        Tecnologia other = (Tecnologia) object;
        return this.idTecnologia != null && this.idTecnologia.equals(other.idTecnologia);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
