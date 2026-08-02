package reniec.sechura.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import reniec.sechura.domain.TipoTramite;
import java.util.List;

public interface TipoTramiteRepository extends JpaRepository<TipoTramite, Long> {
    List<TipoTramite> findByEstadoTrue();
}
