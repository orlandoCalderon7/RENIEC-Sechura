package reniec.sechura.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "tipo_tramite")
public class TipoTramite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTipoTramite;
    
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;
    
    @Column(nullable = false)
    private Boolean estado = true;

    // CONSTRUCTORES
    public TipoTramite() {}

    public TipoTramite(String nombre) {
        this.nombre = nombre;
        this.estado = true;
    }

    public TipoTramite(String nombre, Boolean estado) {
        this.nombre = nombre;
        this.estado = estado;
    }

    // GETTERS Y SETTERS
    public Long getIdTipoTramite() {
        return idTipoTramite;
    }

    public void setIdTipoTramite(Long idTipoTramite) {
        this.idTipoTramite = idTipoTramite;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TipoTramite that = (TipoTramite) o;
        return idTipoTramite != null && idTipoTramite.equals(that.idTipoTramite);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "TipoTramite{" +
                "idTipoTramite=" + idTipoTramite +
                ", nombre='" + nombre + '\'' +
                ", estado=" + estado +
                '}';
    }
}
