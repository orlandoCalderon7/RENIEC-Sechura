package reniec.sechura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import reniec.sechura.domain.Tramite;

import java.util.List;
import java.util.Optional;

public interface TramiteRepository extends JpaRepository<Tramite, Long> {
    
    // Listar trámites por persona
    List<Tramite> findByPersonaIdPersona(Long idPersona);
    
    // Buscar por código
    Optional<Tramite> findByCodigoTramite(String codigoTramite);
    
    //  NUEVOS MÉTODOS PARA VALIDACIÓN
    
    /**
     * Buscar trámite ACTIVO por persona y tipo
     * Retorna el trámite si existe uno ACTIVO (estado = 1)
     */
    @Query("SELECT t FROM Tramite t WHERE t.persona.idPersona = :idPersona " +
           "AND t.tipoTramite.idTipoTramite = :idTipoTramite AND t.estado = 1")
    Optional<Tramite> findActivoByPersonaAndTipo(
        @Param("idPersona") Long idPersona,
        @Param("idTipoTramite") Long idTipoTramite
    );
    
    /**
     * Contar trámites ACTIVOS por persona
     */
    @Query("SELECT COUNT(t) FROM Tramite t WHERE t.persona.idPersona = :idPersona AND t.estado = 1")
    long countActivosByPersona(@Param("idPersona") Long idPersona);
    
    /**
     * Listar todos los trámites ACTIVOS de una persona
     */
    @Query("SELECT t FROM Tramite t WHERE t.persona.idPersona = :idPersona AND t.estado = 1")
    List<Tramite> findAllActivosByPersona(@Param("idPersona") Long idPersona);
}
