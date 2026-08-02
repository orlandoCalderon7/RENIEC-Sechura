package reniec.sechura.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "verificacion_biofac")
public class VerificacionBiofacial {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVerificacion;
    
    @ManyToOne
    @JoinColumn(name = "id_persona", nullable = false)
    private Persona persona;
    
    @ManyToOne
    @JoinColumn(name = "id_tramite", nullable = false)
    private Tramite tramite;
    
    @Column(nullable = false)
    private LocalDateTime fechaVerificacion;
    
    @Column(nullable = false)
    private LocalDateTime fotoVerificado;
    
    @Column(nullable = false)
    private Boolean aprobado;
    
    @Column(nullable = false)
    private Double puntajeCoincidencia;

    // CONSTRUCTORES
    public VerificacionBiofacial() {}

    public VerificacionBiofacial(Persona persona, Tramite tramite, 
                                 LocalDateTime fechaVerificacion, 
                                 LocalDateTime fotoVerificado, 
                                 Boolean aprobado, 
                                 Double puntajeCoincidencia) {
        this.persona = persona;
        this.tramite = tramite;
        this.fechaVerificacion = fechaVerificacion;
        this.fotoVerificado = fotoVerificado;
        this.aprobado = aprobado;
        this.puntajeCoincidencia = puntajeCoincidencia;
    }

    // GETTERS Y SETTERS
    public Long getIdVerificacion() {
        return idVerificacion;
    }

    public void setIdVerificacion(Long idVerificacion) {
        this.idVerificacion = idVerificacion;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public Tramite getTramite() {
        return tramite;
    }

    public void setTramite(Tramite tramite) {
        this.tramite = tramite;
    }

    public LocalDateTime getFechaVerificacion() {
        return fechaVerificacion;
    }

    public void setFechaVerificacion(LocalDateTime fechaVerificacion) {
        this.fechaVerificacion = fechaVerificacion;
    }

    public LocalDateTime getFotoVerificado() {
        return fotoVerificado;
    }

    public void setFotoVerificado(LocalDateTime fotoVerificado) {
        this.fotoVerificado = fotoVerificado;
    }

    public Boolean getAprobado() {
        return aprobado;
    }

    public void setAprobado(Boolean aprobado) {
        this.aprobado = aprobado;
    }

    public Double getPuntajeCoincidencia() {
        return puntajeCoincidencia;
    }

    public void setPuntajeCoincidencia(Double puntajeCoincidencia) {
        this.puntajeCoincidencia = puntajeCoincidencia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VerificacionBiofacial that = (VerificacionBiofacial) o;
        return idVerificacion != null && idVerificacion.equals(that.idVerificacion);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "VerificacionBiofacial{" +
                "idVerificacion=" + idVerificacion +
                ", persona=" + persona +
                ", tramite=" + tramite +
                ", fechaVerificacion=" + fechaVerificacion +
                ", fotoVerificado=" + fotoVerificado +
                ", aprobado=" + aprobado +
                ", puntajeCoincidencia=" + puntajeCoincidencia +
                '}';
    }
}
