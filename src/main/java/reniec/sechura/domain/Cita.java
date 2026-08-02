package reniec.sechura.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "cita")
public class Cita {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCita;
    
    @ManyToOne
    @JoinColumn(name = "id_tramite", nullable = false)
    private Tramite tramite;
    
    @Column(nullable = false)
    private Integer capacidadMax;
    
    @Column(nullable = false)
    private LocalDate fechaCita;
    
    @Column(nullable = false)
    private LocalTime horaCita;
    
    @Column(nullable = false)
    private Boolean estadoCita = true;  // true=Confirmada, false=Cancelada
    
    @Column(nullable = false)
    private LocalDateTime fechaCreacion;
    
    @Column(nullable = false, unique = true, length = 50)
    private String numTicket;  

    // CONSTRUCTORES
    public Cita() {}

    public Cita(Tramite tramite, Integer capacidadMax, LocalDate fechaCita, 
                LocalTime horaCita, Boolean estadoCita, LocalDateTime fechaCreacion, String numTicket) {
        this.tramite = tramite;
        this.capacidadMax = capacidadMax;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.estadoCita = estadoCita;
        this.fechaCreacion = fechaCreacion;
        this.numTicket = numTicket;  
    }

    // GETTERS Y SETTERS
    public Long getIdCita() {
        return idCita;
    }

    public void setIdCita(Long idCita) {
        this.idCita = idCita;
    }

    public Tramite getTramite() {
        return tramite;
    }

    public void setTramite(Tramite tramite) {
        this.tramite = tramite;
    }

    public Integer getCapacidadMax() {
        return capacidadMax;
    }

    public void setCapacidadMax(Integer capacidadMax) {
        this.capacidadMax = capacidadMax;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public LocalTime getHoraCita() {
        return horaCita;
    }

    public void setHoraCita(LocalTime horaCita) {
        this.horaCita = horaCita;
    }

    public Boolean getEstadoCita() {
        return estadoCita;
    }

    public void setEstadoCita(Boolean estadoCita) {
        this.estadoCita = estadoCita;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getNumTicket() {  
        return numTicket;
    }

    public void setNumTicket(String numTicket) {  
        this.numTicket = numTicket;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cita cita = (Cita) o;
        return idCita != null && idCita.equals(cita.idCita);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Cita{" +
                "idCita=" + idCita +
                ", tramite=" + tramite +
                ", capacidadMax=" + capacidadMax +
                ", fechaCita=" + fechaCita +
                ", horaCita=" + horaCita +
                ", estadoCita=" + estadoCita +
                ", fechaCreacion=" + fechaCreacion +
                ", numTicket='" + numTicket + '\'' +
                '}';
    }
}
