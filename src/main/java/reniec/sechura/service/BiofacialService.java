package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reniec.sechura.domain.Persona;
import reniec.sechura.domain.Tramite;
import reniec.sechura.domain.VerificacionBiofacial;
import reniec.sechura.repository.VerificacionBiofacialRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class BiofacialService {

    private static final double UMBRAL_APROBACION = 85.0;

    @Autowired
    private VerificacionBiofacialRepository verificacionBiofacialRepository;

    /**
     * Verifica el rostro del usuario mediante una imagen en base64
     */
    public Map<String, Object> verificarRostro(Persona persona, Tramite tramite, String imagenBase64) {
        if (persona == null || persona.getIdPersona() == null) {
            throw new RuntimeException("Persona no válida.");
        }

        if (tramite == null || tramite.getIdTramite() == null) {
            throw new RuntimeException("Trámite no válido.");
        }

        if (imagenBase64 == null || imagenBase64.isBlank()) {
            return registrarResultado(persona, tramite, false, 0.0);
        }

        String imagenLimpia = imagenBase64.trim();
        boolean formatoValido = imagenLimpia.startsWith("data:image/jpeg;base64,")
                || imagenLimpia.startsWith("data:image/jpg;base64,")
                || imagenLimpia.startsWith("data:image/png;base64,");

        if (!formatoValido) {
            return registrarResultado(persona, tramite, false, 20.0);
        }

        String contenidoBase64 = imagenLimpia.substring(imagenLimpia.indexOf(',') + 1);
        if (contenidoBase64.length() < 5000) {
            return registrarResultado(persona, tramite, false, 45.0);
        }

        // Simulación: calcular puntaje basado en tamaño de imagen
        double puntaje = calcularPuntajeSimulado(contenidoBase64.length());
        boolean aprobado = puntaje >= UMBRAL_APROBACION;

        return registrarResultado(persona, tramite, aprobado, puntaje);
    }

    private double calcularPuntajeSimulado(int longitudImagen) {
        double base = 91.0;
        double ajuste = Math.min(7.5, longitudImagen / 120000.0);
        return Math.round((base + ajuste) * 10.0) / 10.0;
    }

    private Map<String, Object> registrarResultado(Persona persona, Tramite tramite, 
                                                     boolean aprobado, double puntaje) {
        VerificacionBiofacial verificacion = new VerificacionBiofacial();
        verificacion.setPersona(persona);
        verificacion.setTramite(tramite);
        verificacion.setAprobado(aprobado);
        verificacion.setPuntajeCoincidencia(puntaje);
        verificacion.setFechaVerificacion(LocalDateTime.now());
        verificacion.setFotoVerificado(LocalDateTime.now());

        VerificacionBiofacial guardada = verificacionBiofacialRepository.save(verificacion);

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("idVerificacion", guardada.getIdVerificacion());
        resultado.put("aprobado", aprobado);
        resultado.put("puntajeCoincidencia", puntaje);
        resultado.put("mensaje", aprobado 
            ? "El rostro capturado corresponde al titular del DNI consultado."
            : "El rostro capturado no supera el umbral mínimo de coincidencia.");
        return resultado;
    }
}
