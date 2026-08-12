package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reniec.sechura.domain.Cita;
import reniec.sechura.domain.Tramite;
import reniec.sechura.repository.CitaRepository;
import reniec.sechura.repository.TramiteRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private TramiteRepository tramiteRepository;

    /**
     * Listar citas por usuario
     */
    public List<Cita> listarCitasPorUsuario(Long idUsuario) {
        return citaRepository.findByTramitePersonaIdPersona(idUsuario);
    }

    /**
     * Obtener cita activa del usuario
     */
    public Optional<Cita> obtenerCitaActivaUsuario(Long idUsuario) {
        List<Cita> citas = citaRepository.findByTramitePersonaIdPersona(idUsuario);
        return citas.stream()
            .filter(c -> c.getEstadoCita() != null && c.getEstadoCita() == true)
            .findFirst();
    }

    /**
     * Obtener horarios disponibles para un trámite
     * SOLO LUNES-VIERNES en dos bloques: 08:00-12:00 y 14:00-18:00
     * MÍNIMO 7 DÍAS DESPUÉS DE HOY
     */
    public List<Map<String, Object>> obtenerHorariosDisponibles(Long idTramite) {
        try {
            Tramite tramite = tramiteRepository.findById(idTramite)
                .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));

            List<Map<String, Object>> horarios = new ArrayList<>();
            
            // DOS BLOQUES DE HORARIO PERMITIDOS
            String[] bloques = {"08:00", "14:00"};
            String[] finales = {"12:00", "18:00"};

            // Generar horarios para los próximos 30 días (empezando desde 7 días después)
            LocalDate hoy = LocalDate.now();
            for (int i = 7; i < 37; i++) {  // Comienza en día 7, no en día 0
                LocalDate fecha = hoy.plusDays(i);
                
                // VALIDACIÓN: Solo lunes (1) a viernes (5)
                int diaSemana = fecha.getDayOfWeek().getValue();
                if (diaSemana < 1 || diaSemana > 5) {
                    System.out.println(" ⏭️ Saltando " + fecha + " (día " + diaSemana + ")");
                    continue;  // Saltar sábado (6) y domingo (7)
                }
                
                for (int j = 0; j < bloques.length; j++) {
                    String horaInicio = bloques[j];
                    String horaFin = finales[j];
                    
                    // Contar citas en este bloque
                    long citasEnBloque = citaRepository.countByFechaCitaAndHoraCitaBetween(
                        fecha,
                        LocalTime.parse(horaInicio),
                        LocalTime.parse(horaFin)
                    );
                    
                    int capacidadMax = 50;
                    int citasActuales = (int) citasEnBloque;
                    
                    Map<String, Object> horario = new HashMap<>();
                    horario.put("fecha", fecha.toString());
                    horario.put("horaInicio", horaInicio);
                    horario.put("horaFin", horaFin);
                    horario.put("capacidadMax", capacidadMax);
                    horario.put("citasActuales", citasActuales);
                    
                    horarios.add(horario);
                }
            }
            
            System.out.println("  Horarios disponibles (solo L-V, mínimo 7 días): " + horarios.size());
            return horarios;
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener horarios: " + e.getMessage());
        }
    }


    /**
     * Reservar cita CON VALIDACIÓN DE DÍA DE SEMANA Y MÍNIMO 7 DÍAS
     */
    @Transactional
    public Cita reservarCita(Long idTramite, LocalDate fecha, LocalTime hora) {
        try {
            Tramite tramite = tramiteRepository.findById(idTramite)
                .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));

            // VALIDACIÓN 1: Mínimo 7 días después de hoy
            LocalDate hoy = LocalDate.now();
            if (fecha.isBefore(hoy.plusDays(7))) {
                throw new RuntimeException("La cita debe ser programada mínimo 7 días después de hoy");
            }

            // VALIDACIÓN 2: Solo lunes-viernes
            int diaSemana = fecha.getDayOfWeek().getValue();
            if (diaSemana < 1 || diaSemana > 5) {
                throw new RuntimeException("Las citas solo se pueden programar de lunes a viernes");
            }

            // VALIDACIÓN 3: Solo en dos horarios (08:00 o 14:00)
            int hora_int = hora.getHour();
            if (hora_int != 8 && hora_int != 14) {
                throw new RuntimeException("Los horarios permitidos son 08:00-12:00 y 14:00-18:00");
            }

            // VALIDACIÓN 4: Validar capacidad
            long citasEnBloque = citaRepository.countByFechaCitaAndHoraCitaBetween(
                fecha,
                hora,
                hora.plusHours(4)
            );
            
            if (citasEnBloque >= 50) {
                throw new RuntimeException("No hay cupos disponibles para este horario");
            }

            Cita cita = new Cita();
            cita.setTramite(tramite);
            cita.setFechaCita(fecha);
            cita.setHoraCita(hora);
            cita.setEstadoCita(true);
            cita.setCapacidadMax(50);
            cita.setFechaCreacion(LocalDateTime.now());
            cita.setNumTicket(generarNumeroTicket());

            System.out.println("  Cita reservada para " + fecha + " a las " + hora);

            return citaRepository.save(cita);
        } catch (Exception e) {
            throw new RuntimeException("Error al reservar cita: " + e.getMessage());
        }
    }


    /**
     * Reprogramar cita CON VALIDACIONES (incluyendo día de semana y mínimo 7 días)
     */
    @Transactional
    public Cita reprogramarCita(Long idCita, LocalDate fecha, LocalTime hora) {
        try {
            Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

            // VALIDACIÓN 1: No se puede reprogramar si está cancelada
            if (cita.getEstadoCita() == false) {
                throw new RuntimeException("No se puede reprogramar una cita cancelada");
            }

            // VALIDACIÓN 2: Mínimo 7 días después de hoy
            LocalDate hoy = LocalDate.now();
            if (fecha.isBefore(hoy.plusDays(7))) {
                throw new RuntimeException("La cita debe ser programada mínimo 7 días después de hoy");
            }

            // VALIDACIÓN 3: Solo lunes-viernes
            int diaSemana = fecha.getDayOfWeek().getValue();
            if (diaSemana < 1 || diaSemana > 5) {
                throw new RuntimeException("Las citas solo se pueden programar de lunes a viernes");
            }

            // VALIDACIÓN 4: Solo en dos horarios (08:00 o 14:00)
            int hora_int = hora.getHour();
            if (hora_int != 8 && hora_int != 14) {
                throw new RuntimeException("Los horarios permitidos son 08:00-12:00 y 14:00-18:00");
            }

            // VALIDACIÓN 5: Validar capacidad en nueva fecha/hora
            long citasEnBloque = citaRepository.countByFechaCitaAndHoraCitaBetween(
                fecha,
                hora,
                hora.plusHours(4)
            );
            
            if (citasEnBloque >= 50) {
                throw new RuntimeException("No hay cupos disponibles para este horario");
            }

            System.out.println("  Reprogramando cita para " + fecha + " a las " + hora);

            cita.setFechaCita(fecha);
            cita.setHoraCita(hora);

            return citaRepository.save(cita);
        } catch (Exception e) {
            throw new RuntimeException("Error al reprogramar cita: " + e.getMessage());
        }
    }


    /**
     * Generar número de ticket único
     * Formato: TKT-YYYYMMDD-XXXXXX (ejemplo: TKT-20260708-A1B2C3)
     */
    private String generarNumeroTicket() {
        String timestamp = java.time.LocalDate.now().toString().replace("-", "");
        String randomCode = java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TKT-" + timestamp + "-" + randomCode;
    }

    /**
     * Cancelar cita CON VALIDACIONES
     */
    @Transactional
    public Cita cancelarCita(Long idCita) {
        try {
            Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

            // VALIDACIÓN: No se puede cancelar si ya está cancelada
            if (cita.getEstadoCita() == false) {
                throw new RuntimeException("La cita ya está cancelada");
            }

            System.out.println(" Cancelando cita: " + idCita);

            cita.setEstadoCita(false);  // false = Cancelada

            return citaRepository.save(cita);
        } catch (Exception e) {
            throw new RuntimeException("Error al cancelar cita: " + e.getMessage());
        }
    }

}
