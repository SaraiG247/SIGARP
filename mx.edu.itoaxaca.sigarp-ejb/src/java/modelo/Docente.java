package modelo;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

@Entity
@Table(name = "docente")
@NamedQueries({
    @NamedQuery(name = "Docente.findAll", query = "SELECT x FROM Docente x ORDER BY x.nombre"),
    @NamedQuery(name = "Docente.findByIdDocente", query = "SELECT x FROM Docente x WHERE x.idDocente = :idDocente"),
    @NamedQuery(name = "Docente.findByNombre", query = "SELECT x FROM Docente x WHERE LOWER(x.nombre) = LOWER(:nombre)")})
public class Docente implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id_docente")
    private Integer idDocente;

    @Basic(optional = false)
    @NotNull
    @Size(min = 3, max = 120)
    @Column(name = "nombre")
    private String nombre;

    @Size(max = 120)
    @Column(name = "correo")
    private String correo;

    @JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario")
    @OneToOne
    private Usuario idUsuario;

    public Docente() {
    }

    public Docente(Integer idDocente) {
        this.idDocente = idDocente;
    }

    public Integer getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(Integer idDocente) {
        this.idDocente = idDocente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public Usuario getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Usuario idUsuario) {
        this.idUsuario = idUsuario;
    }

    @Override
    public int hashCode() {
        return idDocente != null ? idDocente.hashCode() : 0;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Docente)) {
            return false;
        }
        Docente other = (Docente) object;
        return this.idDocente != null && this.idDocente.equals(other.idDocente);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
