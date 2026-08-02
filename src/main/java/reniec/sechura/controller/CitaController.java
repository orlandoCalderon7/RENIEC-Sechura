package reniec.sechura.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.Cita;
import reniec.sechura.service.CitaService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "*")
public class CitaController {

    @Autowired
    private CitaService citaService;

    /**
     * Listar citas por persona
     */
    @GetMapping("/persona/{idPersona}")
    public ResponseEntity<?> listarCitasPorPersona(@PathVariable Long idPersona) {
        try {
            List<Cita> citas = citaService.listarCitasPorUsuario(idPersona);
            return ResponseEntity.ok(citas);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Obtener cita activa de la persona
     */
    @GetMapping("/ciudadano/{idPersona}/activa")
    public ResponseEntity<?> obtenerCitaActivaPersona(@PathVariable Long idPersona) {
        try {
            Optional<Cita> citaOpt = citaService.obtenerCitaActivaUsuario(idPersona);
            
            Map<String, Object> response = new HashMap<>();
            response.put("tieneCitaActiva", citaOpt.isPresent());
            
            if (citaOpt.isPresent()) {
                response.put("cita", citaOpt.get());
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Reservar cita
     * URL: /api/citas/reservar?idTramite=26&fechaCita=2026-07-17&horaInicio=08:00
     */
    @PostMapping("/reservar")
    public ResponseEntity<?> reservarCita(
            @RequestParam Long idTramite,
            @RequestParam String fechaCita,
            @RequestParam String horaInicio) {
        try {
            System.out.println(" ===== RECIBIENDO SOLICITUD DE RESERVA DE CITA =====");
            System.out.println(" idTramite: " + idTramite);
            System.out.println(" fechaCita: " + fechaCita);
            System.out.println(" horaInicio: " + horaInicio);
            
            LocalDate fecha = LocalDate.parse(fechaCita);
            LocalTime hora = LocalTime.parse(horaInicio);
            
            System.out.println(" Parámetros parseados correctamente");
            
            Cita cita = citaService.reservarCita(idTramite, fecha, hora);
            
            System.out.println(" ===== CITA RESERVADA EXITOSAMENTE =====");
            System.out.println(" ID Cita: " + cita.getIdCita());
            System.out.println(" Fecha: " + cita.getFechaCita());
            System.out.println(" Hora: " + cita.getHoraCita());
            System.out.println(" Ticket: " + cita.getNumTicket());
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("mensaje", "Cita reservada exitosamente");
            response.put("idCita", cita.getIdCita());
            response.put("fechaCita", cita.getFechaCita());
            response.put("horaCita", cita.getHoraCita());
            response.put("ticketDigital", cita.getNumTicket());
            response.put("numTicket", cita.getNumTicket());
            response.put("cita", cita);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println(" ===== ERROR AL RESERVAR CITA =====");
            System.out.println(" Mensaje: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Reprogramar cita
     */
    @PutMapping("/{idCita}/reprogramar")
    public ResponseEntity<?> reprogramarCita(
            @PathVariable Long idCita,
            @RequestParam String fechaCita,
            @RequestParam String horaInicio) {
        try {
            System.out.println(" ===== RECIBIENDO SOLICITUD DE REPROGRAMACIÓN =====");
            System.out.println(" idCita: " + idCita);
            System.out.println(" fechaCita: " + fechaCita);
            System.out.println(" horaInicio: " + horaInicio);
            
            LocalDate fecha = LocalDate.parse(fechaCita);
            LocalTime hora = LocalTime.parse(horaInicio);
            
            Cita cita = citaService.reprogramarCita(idCita, fecha, hora);
            
            System.out.println(" ===== CITA REPROGRAMADA EXITOSAMENTE =====");
            System.out.println(" ID Cita: " + cita.getIdCita());
            System.out.println(" Nueva Fecha: " + cita.getFechaCita());
            System.out.println(" Nueva Hora: " + cita.getHoraCita());
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("mensaje", "Cita reprogramada exitosamente");
            response.put("idCita", cita.getIdCita());
            response.put("fechaCita", cita.getFechaCita());
            response.put("horaCita", cita.getHoraCita());
            response.put("ticketDigital", cita.getNumTicket());
            response.put("numTicket", cita.getNumTicket());
            response.put("cita", cita);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println(" ===== ERROR AL REPROGRAMAR CITA =====");
            System.out.println(" Mensaje: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Obtener horarios disponibles para un trámite
     */
    @GetMapping("/horarios/{idTramite}")
    public ResponseEntity<?> obtenerHorariosDisponibles(@PathVariable Long idTramite) {
        try {
            List<Map<String, Object>> horarios = citaService.obtenerHorariosDisponibles(idTramite);
            return ResponseEntity.ok(horarios);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Listar citas por ciudadano
     */
    @GetMapping("/ciudadano/{idUsuario}")
    public ResponseEntity<?> listarCitasPorCiudadano(@PathVariable Long idUsuario) {
        try {
            System.out.println(" GET /api/citas/ciudadano/" + idUsuario);
            List<Cita> citas = citaService.listarCitasPorUsuario(idUsuario);
            System.out.println(" Citas encontradas: " + citas.size());
            return ResponseEntity.ok(citas);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Cancelar cita
     *  CAMBIAR DE @DeleteMapping A @PutMapping
     */
    @PutMapping("/{idCita}/cancelar")
    public ResponseEntity<?> cancelarCita(@PathVariable Long idCita) {
        try {
            System.out.println(" ===== CANCELANDO CITA =====");
            System.out.println(" idCita: " + idCita);
            
            Cita cita = citaService.cancelarCita(idCita);
            
            System.out.println(" ===== CITA CANCELADA EXITOSAMENTE =====");
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("mensaje", "Cita cancelada exitosamente");
            response.put("cita", cita);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println(" ===== ERROR AL CANCELAR CITA =====");
            System.out.println(" Mensaje: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
