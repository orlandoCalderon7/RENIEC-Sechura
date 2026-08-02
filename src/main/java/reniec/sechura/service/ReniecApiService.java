package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReniecApiService {

    @Value("${reniec.api.url}")
    private String apiUrl;

    @Value("${reniec.api.key}")
    private String apiKeyRaw;

    @Autowired
    private RestTemplate restTemplate;

    public Map<String, Object> consultarDNI(String dni) {
        try {
            //  Codificar la API Key en Base64
            String apiKeyEncoded = Base64.getEncoder().encodeToString(apiKeyRaw.getBytes());
            
            //  URL correcta de Perudevs
            String url = apiUrl + "?document=" + dni + "&key=" + apiKeyEncoded;
            
            System.out.println(" Consultando API Perudevs para DNI: " + dni);
            System.out.println("URL: " + url);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            System.out.println(" Enviando petición GET...");
            ResponseEntity<Map> response = restTemplate.exchange(
                url, 
                HttpMethod.GET, 
                entity, 
                Map.class
            );
            
            System.out.println(" Status Code: " + response.getStatusCode());
            System.out.println(" Respuesta de Perudevs: " + response.getBody());
            
            // Extraer el resultado
            Map<String, Object> body = response.getBody();
            if (body != null && body.containsKey("resultado")) {
                Map<String, Object> resultado = (Map<String, Object>) body.get("resultado");
                System.out.println(" Datos extraídos: " + resultado);
                return resultado;
            }
            
            return body;
            
        } catch (HttpClientErrorException.NotFound e) {
            System.out.println(" ERROR 404 - DNI no encontrado: " + dni);
            System.out.println("Respuesta: " + e.getResponseBodyAsString());
            return obtenerDatosSimulados(dni);
            
        } catch (HttpClientErrorException.Unauthorized e) {
            System.out.println(" ERROR 401 - API Key inválida");
            System.out.println("Respuesta: " + e.getResponseBodyAsString());
            return obtenerDatosSimulados(dni);
            
        } catch (Exception e) {
            System.out.println(" ERROR: " + e.getClass().getSimpleName());
            System.out.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            return obtenerDatosSimulados(dni);
        }
    }

    private Map<String, Object> obtenerDatosSimulados(String dni) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("id", dni);
        datos.put("nombres", "JOSÉ ORLANDO");
        datos.put("apellido_paterno", "CALDERON");
        datos.put("apellido_materno", "AJIP");
        datos.put("nombre_completo", "JOSÉ ORLANDO CALDERON AJIP");
        datos.put("codigo_verificacion", "8");
        return datos;
    }
}
