package reniec.sechura.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.Persona;
import reniec.sechura.service.PersonaService;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/personas")
@CrossOrigin(origins = "*")
public class PersonaController {

    private static final Logger logger = LoggerFactory.getLogger(PersonaController.class);
    
    private final PersonaService personaService;
    private final ObjectMapper objectMapper;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Autentica persona por DNI
     */
    @PostMapping("/autenticar")
    public ResponseEntity<Map<String, Object>> autenticar(@RequestParam String dni) {
        logger.info("Autenticando persona con DNI: {}", dni);
        
        try {
            Persona persona = personaService.autenticar(dni);
            
            Map<String, Object> respuesta = new HashMap<>();
            respuesta.put("exito", true);
            respuesta.put("mensaje", "Autenticación exitosa");
            respuesta.put("persona", persona);
            respuesta.put("idPersona", persona.getIdPersona());
            respuesta.put("nombre", persona.getNombres());
            respuesta.put("apellidos", persona.getApellidos());
            respuesta.put("dni", persona.getDni());
            
            return ResponseEntity.ok(respuesta);
            
        } catch (Exception e) {
            logger.error("Error en autenticación: {}", e.getMessage());
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Obtiene datos de la persona en JSON
     */
    @GetMapping("/datos/{dni}")
    public ResponseEntity<Map<String, Object>> obtenerDatos(@PathVariable String dni) {
        logger.info("Obteniendo datos para DNI: {}", dni);
        
        try {
            var persona = personaService.obtenerPersonaPorDni(dni);
            
            if (persona.isEmpty()) {
                throw new RuntimeException("Persona no encontrada");
            }
            
            Persona p = persona.get();
            
            Map<String, Object> datos = new HashMap<>();
            datos.put("exito", true);
            datos.put("idPersona", p.getIdPersona());
            datos.put("dni", p.getDni());
            datos.put("nombres", p.getNombres());
            datos.put("apellidos", p.getApellidos());
            datos.put("estado", p.getEstado());
            datos.put("fechaCreacion", p.getFechaCreacion());
            
            return ResponseEntity.ok(datos);
                    
        } catch (Exception e) {
            logger.error("Error obteniendo datos: {}", e.getMessage());
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Descarga datos de la persona en JSON
     */
    @GetMapping("/descargar/{dni}")
    public ResponseEntity<byte[]> descargarDatos(@PathVariable String dni) {
        logger.info("Descargando datos para DNI: {}", dni);
        
        try {
            var persona = personaService.obtenerPersonaPorDni(dni);
            
            if (persona.isEmpty()) {
                throw new RuntimeException("Persona no encontrada");
            }
            
            Persona p = persona.get();
            
            Map<String, Object> datos = new HashMap<>();
            datos.put("idPersona", p.getIdPersona());
            datos.put("dni", p.getDni());
            datos.put("nombres", p.getNombres());
            datos.put("apellidos", p.getApellidos());
            datos.put("estado", p.getEstado());
            datos.put("fechaCreacion", p.getFechaCreacion());
            
            byte[] contenido = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsBytes(datos);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setContentDispositionFormData("attachment", "persona_" + dni + ".json");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(contenido);
                    
        } catch (Exception e) {
            logger.error("Error descargando datos: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Obtiene persona por ID
     */
    @GetMapping("/{idPersona}")
    public ResponseEntity<Map<String, Object>> obtenerPersonaPorId(@PathVariable Long idPersona) {
        logger.info("Obteniendo persona con ID: {}", idPersona);
        
        try {
            var persona = personaService.obtenerPersonaPorId(idPersona);
            
            if (persona.isEmpty()) {
                throw new RuntimeException("Persona no encontrada");
            }
            
            Persona p = persona.get();
            
            Map<String, Object> datos = new HashMap<>();
            datos.put("exito", true);
            datos.put("idPersona", p.getIdPersona());
            datos.put("dni", p.getDni());
            datos.put("nombres", p.getNombres());
            datos.put("apellidos", p.getApellidos());
            datos.put("estado", p.getEstado());
            datos.put("fechaCreacion", p.getFechaCreacion());
            
            return ResponseEntity.ok(datos);
                    
        } catch (Exception e) {
            logger.error("Error obteniendo persona: {}", e.getMessage());
            
            Map<String, Object> error = new HashMap<>();
            error.put("exito", false);
            error.put("mensaje", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }
}
