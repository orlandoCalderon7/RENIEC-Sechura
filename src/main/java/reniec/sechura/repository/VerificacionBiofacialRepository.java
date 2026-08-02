package reniec.sechura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import reniec.sechura.domain.VerificacionBiofacial;
import java.util.List;
import java.util.Optional;

public interface VerificacionBiofacialRepository extends JpaRepository<VerificacionBiofacial, Long> {
    List<VerificacionBiofacial> findByPersonaIdPersona(Long idPersona);
    Optional<VerificacionBiofacial> findByTramiteIdTramite(Long idTramite);
}
