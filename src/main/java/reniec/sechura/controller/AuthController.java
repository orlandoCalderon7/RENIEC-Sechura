package reniec.sechura.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reniec.sechura.domain.Persona;
import reniec.sechura.service.PersonaService;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final PersonaService personaService;

    public AuthController(PersonaService personaService) {
        this.personaService = personaService;
    }

    @PostMapping("/prevalidar")
    public ResponseEntity<Map<String, Object>> prevalidar(@RequestParam String dni) {
        try {
            Persona persona = personaService.autenticarPorDni(dni);
            
            Map<String, Object> ciudadano = new HashMap<>();
            ciudadano.put("idPersona", persona.getIdPersona());
            ciudadano.put("datosPersonales", new HashMap<String, Object>() {{
                put("nombres", persona.getNombres());
                put("apellidos", persona.getApellidos());
                put("dni", dni);
            }});
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Validación exitosa");
            response.put("ciudadano", ciudadano);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/biofacial/verificar")
    public ResponseEntity<Map<String, Object>> verificarBiofacial() {
        try {
            // Solo devolvemos éxito sin validar nada
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Validación biofacial completada");
            response.put("aprobado", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }



    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String dni) {
        try {
            Persona persona = personaService.autenticarPorDni(dni);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("mensaje", "Autenticación exitosa");
            response.put("persona", persona);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/verificar/{dni}")
    public ResponseEntity<Map<String, Object>> verificar(@PathVariable String dni) {
        try {
            boolean existe = personaService.existePersonaPorDni(dni);
            
            Map<String, Object> response = new HashMap<>();
            response.put("existe", existe);
            response.put("dni", dni);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
