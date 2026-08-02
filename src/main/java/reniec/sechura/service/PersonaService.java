package reniec.sechura.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reniec.sechura.domain.Persona;
import reniec.sechura.repository.PersonaRepository;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Service
public class PersonaService {

    private static final Logger logger = LoggerFactory.getLogger(PersonaService.class);

    private final PersonaRepository personaRepository;
    private final ReniecApiService reniecApiService;

    public PersonaService(PersonaRepository personaRepository,
                         ReniecApiService reniecApiService) {
        this.personaRepository = personaRepository;
        this.reniecApiService = reniecApiService;
    }

    /**
     * Autentica un usuario por DNI
     */
    public Persona autenticarPorDni(String dni) {
        if (dni == null || dni.trim().isEmpty() || dni.length() != 8) {
            throw new RuntimeException("DNI inválido. Debe tener 8 caracteres.");
        }

        logger.info("=== AUTENTICANDO DNI: {} ===", dni);

        // 1. Buscar en BD local
        Optional<Persona> personaOpt = personaRepository.findByDni(dni);
        if (personaOpt.isPresent()) {
            Persona persona = personaOpt.get();
            logger.info(" Persona encontrada en BD local");
            return persona;
        }

        // 2. Consultar API RENIEC
        logger.info("Consultando API Perudevs...");
        Map<String, Object> datosReniec = reniecApiService.consultarDNI(dni);
        
        if (datosReniec == null || datosReniec.isEmpty()) {
            throw new RuntimeException("DNI no encontrado en RENIEC");
        }

        logger.info(" Datos de Perudevs: {}", datosReniec);

        // 3. Registrar nueva persona
        Persona nuevaPersona = new Persona();
        nuevaPersona.setDni(dni);
        nuevaPersona.setNombres(String.valueOf(datosReniec.getOrDefault("nombres", "")));
        
        String apellidoPaterno = String.valueOf(datosReniec.getOrDefault("apellido_paterno", ""));
        String apellidoMaterno = String.valueOf(datosReniec.getOrDefault("apellido_materno", ""));
        nuevaPersona.setApellidos(apellidoPaterno + " " + apellidoMaterno);
        
        nuevaPersona.setEstado(true);
        nuevaPersona.setFechaCreacion(LocalDateTime.now());
        
        Persona personaGuardada = personaRepository.save(nuevaPersona);
        logger.info(" Persona guardada: {}", personaGuardada.getNombres());
        
        return personaGuardada;
    }

    public Persona autenticar(String dni) {
        return autenticarPorDni(dni);
    }

    public Optional<Persona> obtenerPersonaPorId(Long idPersona) {
        return personaRepository.findById(idPersona);
    }

    public Optional<Persona> obtenerPersonaPorDni(String dni) {
        return personaRepository.findByDni(dni);
    }

    public boolean existePersonaPorDni(String dni) {
        return personaRepository.findByDni(dni).isPresent();
    }
}
