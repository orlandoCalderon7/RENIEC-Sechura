package reniec.sechura.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.Persona;
import reniec.sechura.domain.TipoTramite;
import reniec.sechura.domain.Tramite;
import reniec.sechura.repository.PersonaRepository;
import reniec.sechura.repository.TipoTramiteRepository;
import reniec.sechura.service.TramiteService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/tramites")
@CrossOrigin(origins = "*")
public class TramiteController {

    @Autowired
    private TramiteService tramiteService;

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private TipoTramiteRepository tipoTramiteRepository;

    /**
     * Crear trámite
     */
    @PostMapping
    public ResponseEntity<?> crearTramite(@RequestBody Map<String, Object> body) {
        try {
            System.out.println(" ===== RECIBIENDO SOLICITUD DE CREAR TRÁMITE =====");
            System.out.println(" Body: " + body);
            
            //  EXTRAER datos
            Map<String, Object> ciudadanoData = (Map<String, Object>) body.get("ciudadano");
            Map<String, Object> tipoTramiteData = (Map<String, Object>) body.get("tipoTramite");
            
            if (ciudadanoData == null || tipoTramiteData == null) {
                throw new RuntimeException("Datos incompletos: ciudadano y tipoTramite son requeridos");
            }
            
            Long idUsuario = ((Number) ciudadanoData.get("idUsuario")).longValue();
            Long idTipo = ((Number) tipoTramiteData.get("idTipo")).longValue();
            
            System.out.println(" ID Usuario: " + idUsuario);
            System.out.println(" ID Tipo Trámite: " + idTipo);
            
            //  OBTENER persona (IMPORTANTE: debe existir en BD)
            Persona persona = personaRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Persona no encontrada con ID: " + idUsuario));
            
            System.out.println(" Persona encontrada: " + persona.getIdPersona());
            
            //  OBTENER tipo de trámite (IMPORTANTE: debe existir en BD)
            TipoTramite tipo = tipoTramiteRepository.findById(idTipo)
                .orElseThrow(() -> new RuntimeException("Tipo de trámite no encontrado con ID: " + idTipo));
            
            System.out.println(" Tipo de trámite encontrado: " + tipo.getNombre());
            
            // CREAR trámite con objetos PERSISTIDOS
            Tramite tramite = new Tramite();
            tramite.setPersona(persona);                          //  Objeto persistido
            tramite.setTipoTramite(tipo);                         //  Objeto persistido
            tramite.setCodigoTramite(generarCodigoTramite());      // Generar código único
            tramite.setEstado(1);                                 // 1 = ACTIVO
            tramite.setFechaCreacion(LocalDateTime.now());        // Fecha actual
            tramite.setFechaActualizacion(LocalDateTime.now());   // Fecha actual
            
            System.out.println(" VALIDACIÓN EXITOSA: Creando trámite...");
            System.out.println(" Código Trámite: " + tramite.getCodigoTramite());
            
            Tramite tramiteCreado = tramiteService.crearTramite(tramite);
            
            System.out.println(" ===== TRÁMITE CREADO EXITOSAMENTE =====");
            System.out.println(" ID: " + tramiteCreado.getIdTramite());
            System.out.println(" Código: " + tramiteCreado.getCodigoTramite());
            System.out.println(" Fecha Creación: " + tramiteCreado.getFechaCreacion());
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("mensaje", "Trámite creado exitosamente");
            response.put("idTramite", tramiteCreado.getIdTramite());
            response.put("codigoTramite", tramiteCreado.getCodigoTramite());
            response.put("estado", tramiteCreado.getEstado());
            response.put("fechaSolicitud", tramiteCreado.getFechaCreacion()); 
            response.put("fechaCreacion", tramiteCreado.getFechaCreacion());  
            response.put("tramite", tramiteCreado);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.out.println(" ===== ERROR AL CREAR TRÁMITE =====");
            System.out.println(" Mensaje: " + e.getMessage());
            e.printStackTrace();
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }


    /**
     * Generar código de trámite único
     */
    private String generarCodigoTramite() {
        // Formato: TRM-YYYYMMDD-XXXXXX (ejemplo: TRM-20260707-A1B2C3)
        String timestamp = java.time.LocalDate.now().toString().replace("-", "");
        String randomCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TRM-" + timestamp + "-" + randomCode;
    }

    /**
     * Obtener trámite por ID
     */
    @GetMapping("/{idTramite}")
    public ResponseEntity<?> obtenerTramite(@PathVariable Long idTramite) {
        try {
            Tramite tramite = tramiteService.obtenerTramite(idTramite)
                .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));
            return ResponseEntity.ok(tramite);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Listar trámites por persona
     */
    @GetMapping("/ciudadano/{idPersona}")
    public ResponseEntity<?> listarTramitesPorPersona(@PathVariable Long idPersona) {
        try {
            List<Tramite> tramites = tramiteService.listarTramitesPorPersona(idPersona);
            
            //  ASEGURAR que TipoTramite está cargado
            tramites.forEach(t -> {
                if (t.getTipoTramite() != null) {
                    // Forzar carga del objeto
                    t.getTipoTramite().getNombre();
                }
            });
            
            return ResponseEntity.ok(tramites);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }


    /**
     * Cancelar trámite
     */
    @PutMapping("/{idTramite}/cancelar")
    public ResponseEntity<?> cancelarTramite(@PathVariable Long idTramite) {
        try {
            Tramite tramite = tramiteService.cancelarTramite(idTramite);
            
            Map<String, Object> response = new HashMap<>();
            response.put("exito", true);
            response.put("mensaje", "Trámite cancelado exitosamente");
            response.put("tramite", tramite);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
