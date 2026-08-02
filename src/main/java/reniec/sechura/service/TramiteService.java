package reniec.sechura.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reniec.sechura.domain.Tramite;
import reniec.sechura.repository.TramiteRepository;

import java.util.List;
import java.util.Optional;

@Service
public class TramiteService {

    @Autowired
    private TramiteRepository tramiteRepository;

    /**
     * Crear trámite CON VALIDACIÓN de duplicados
     */
    @Transactional
    public Tramite crearTramite(Tramite tramite) {
        
        //  VALIDACIÓN 1: Verificar si ya existe un trámite ACTIVO del MISMO TIPO
        Optional<Tramite> tramiteActivo = tramiteRepository.findActivoByPersonaAndTipo(
            tramite.getPersona().getIdPersona().longValue(),  //  Convertir a Long
            tramite.getTipoTramite().getIdTipoTramite().longValue()  //  Convertir a Long
        );
        
        if (tramiteActivo.isPresent()) {
            throw new RuntimeException(
                " NO SE PUEDE CREAR: Ya existe un trámite ACTIVO de tipo '" + 
                tramite.getTipoTramite().getNombre() + 
                "' para esta persona. Código: " + tramiteActivo.get().getCodigoTramite() +
                ". Debe cancelar o completar el trámite anterior primero."
            );
        }
        
        // VALIDACIÓN 2: Contar trámites activos totales
        long tramitesActivos = tramiteRepository.countActivosByPersona(
            tramite.getPersona().getIdPersona().longValue()  //  Convertir a Long
        );
        
        System.out.println(" Trámites activos de la persona: " + tramitesActivos);
        
        //  VALIDACIÓN 3: Guardar el trámite
        return tramiteRepository.save(tramite);
    }

    /**
     * Obtener trámite por ID
     */
    public Optional<Tramite> obtenerTramite(Long idTramite) {
        return tramiteRepository.findById(idTramite);
    }

    /**
     * Listar trámites por persona
     */
    public List<Tramite> listarTramitesPorPersona(Long idPersona) {
        return tramiteRepository.findByPersonaIdPersona(idPersona);
    }

    /**
     * Listar SOLO trámites ACTIVOS de una persona
     */
    public List<Tramite> listarTramitesActivosPorPersona(Long idPersona) {
        return tramiteRepository.findAllActivosByPersona(idPersona);
    }

    /**
     * Verificar si existe un trámite activo del mismo tipo
     */
    public boolean existeTramiteActivoDelMismoTipo(Long idPersona, Long idTipoTramite) {
        return tramiteRepository.findActivoByPersonaAndTipo(idPersona, idTipoTramite).isPresent();
    }

    /**
     * Cancelar trámite
     */
    @Transactional
    public Tramite cancelarTramite(Long idTramite) {
        Tramite tramite = tramiteRepository.findById(idTramite)
            .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));
        
        tramite.setEstado(3); // 3 = Cancelado
        
        System.out.println("  Trámite cancelado: " + tramite.getCodigoTramite());
        
        return tramiteRepository.save(tramite);
    }

    /**
     * Completar trámite (marcar como recogido/terminado)
     */
    @Transactional
    public Tramite completarTramite(Long idTramite) {
        Tramite tramite = tramiteRepository.findById(idTramite)
            .orElseThrow(() -> new RuntimeException("Trámite no encontrado"));
        
        tramite.setEstado(2); // 2 = Completado/Recogido
        
        System.out.println("  Trámite completado: " + tramite.getCodigoTramite());
        
        return tramiteRepository.save(tramite);
    }
}
