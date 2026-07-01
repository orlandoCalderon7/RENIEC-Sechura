package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import reniec.sechura.domain.Ciudadano;
import reniec.sechura.domain.Persona;

import reniec.sechura.repository.CiudadanoRepository;

import java.util.Map;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private CiudadanoRepository ciudadanoRepository;

    private final String API_TOKEN = "cGVydWRldnMucHJvZHVjdGlvbi5maXRjb2RlcnMuNmExMjkxOTExYzlhY2M1YmI0MjI2Yjg1";
    private final String API_URL = "https://api.perudevs.com/api/v1/dni/simple";

    @SuppressWarnings("unchecked")
        public Ciudadano autenticarPorDni(String dni) {
        // 1. Consultar si ya existe en nuestra BD local
        Optional<Ciudadano> ciudadanoOpt = ciudadanoRepository.findByDatosPersonalesDni(dni);
        if (ciudadanoOpt.isPresent()) {
            return ciudadanoOpt.get();
        }

        // 2. Si no existe, validar con la nueva API externa
        RestTemplate restTemplate = new RestTemplate();
        String url = API_URL + "?document=" + dni + "&key=" + API_TOKEN;

        try {
            // Cambio: Especificamos que el Map es <String, Object> desde el inicio
            ResponseEntity<Map<String, Object>> response = restTemplate.getForEntity(url, (Class<Map<String, Object>>) (Class<?>) Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                
                // Cambio: Usamos Map<String, Object> para 'data' para evitar el cast forzado
                Map<String, Object> data;
                if (body.containsKey("resultado")) {
                    data = (Map<String, Object>) body.get("resultado");
                } else {
                    data = body;
                }

                if (data != null && data.containsKey("nombres")) {
                    // 3. Registrar automáticamente al nuevo ciudadano
                    Persona persona = new Persona();
                    persona.setDni(dni);
                    // Usamos String.valueOf() para asegurar que el objeto se convierta a texto sin errores
                    persona.setNombres(String.valueOf(data.get("nombres")));
                    persona.setApellidos(data.get("apellido_paterno") + " " + data.get("apellido_materno"));

                    Ciudadano nuevoCiudadano = new Ciudadano();
                    nuevoCiudadano.setUsername(dni);
                    nuevoCiudadano.setPasswordHash("AUTO_LOGIN");
                    nuevoCiudadano.setRol("CIUDADANO");
                    nuevoCiudadano.setDatosPersonales(persona);

                    return ciudadanoRepository.save(nuevoCiudadano);
                } else {
                    throw new RuntimeException("DNI no encontrado en la base externa.");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error de conexión al consultar el DNI: " + e.getMessage());
        }

        throw new RuntimeException("No se pudo validar el DNI proporcionado.");
    }

}
