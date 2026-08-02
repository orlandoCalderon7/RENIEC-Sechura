package reniec.sechura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import reniec.sechura.domain.Cita;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    
    //  Buscar citas por persona
    List<Cita> findByTramitePersonaIdPersona(Long idPersona);
    
    //  Buscar cita activa por trámite
    Optional<Cita> findByTramiteIdTramite(Long idTramite);
    
    //  Verificar si existe cita en fecha y hora
    boolean existsByFechaCitaAndHoraCita(LocalDate fechaCita, LocalTime horaCita);
    
    //  Contar citas en rango de horas
    @Query("SELECT COUNT(c) FROM Cita c WHERE c.fechaCita = :fecha AND c.horaCita >= :horaInicio AND c.horaCita < :horaFin AND c.estadoCita = true")
    long countByFechaCitaAndHoraCitaBetween(@Param("fecha") LocalDate fecha, @Param("horaInicio") LocalTime horaInicio, @Param("horaFin") LocalTime horaFin);
}
