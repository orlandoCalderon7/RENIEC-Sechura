package reniec.sechura.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseStartupFix {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseStartupFix.class);
    private final JdbcTemplate jdbcTemplate;

    public DatabaseStartupFix(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void inicializarBaseDatos() {
        logger.info("Inicializando base de datos...");
        
        try {
            // Verificar que las tablas existan
            jdbcTemplate.queryForObject("SELECT 1 FROM persona LIMIT 1", Integer.class);
            logger.info(" Tabla persona existe");
        } catch (Exception e) {
            logger.warn(" Tabla persona no existe o está vacía");
        }

        try {
            jdbcTemplate.queryForObject("SELECT 1 FROM tramite LIMIT 1", Integer.class);
            logger.info(" Tabla tramite existe");
        } catch (Exception e) {
            logger.warn(" Tabla tramite no existe o está vacía");
        }

        try {
            jdbcTemplate.queryForObject("SELECT 1 FROM cita LIMIT 1", Integer.class);
            logger.info(" Tabla cita existe");
        } catch (Exception e) {
            logger.warn(" Tabla cita no existe o está vacía");
        }

        logger.info(" Inicialización de BD completada");
    }
}
