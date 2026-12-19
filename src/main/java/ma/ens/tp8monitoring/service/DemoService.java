package ma.ens.tp8monitoring.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DemoService {

    private static final Logger logger = LoggerFactory.getLogger(DemoService.class);

    // Metriques personnalisees (Micrometer) -> visibles dans /actuator/prometheus :
    //   demo_process_count_total       (Counter)
    //   demo_process_duration_seconds  (Timer : _count, _sum, _max)
    private final Counter processCounter;
    private final Timer processTimer;

    public DemoService(MeterRegistry registry) {
        this.processCounter = Counter.builder("demo.process.count")
                .description("Nombre de traitements effectues")
                .register(registry);
        this.processTimer = Timer.builder("demo.process.duration")
                .description("Duree des traitements")
                .register(registry);
    }

    public String processData() {
        return processTimer.record(() -> {
            logger.info("Démarrage du traitement des données");
            pause(500); // Simulation d'un traitement
            processCounter.increment();
            logger.info("Traitement terminé avec succès");
            return "Traitement effectué";
        });
    }

    public String slowProcess(long ms) {
        long duration = Math.min(Math.max(ms, 0), 10_000); // borne 0..10 s
        logger.warn("Traitement lent demandé : {} ms", duration);
        pause(duration);
        return "Traitement lent terminé en " + duration + " ms";
    }

    public String fail() {
        logger.error("Erreur simulée dans le traitement");
        throw new IllegalStateException("Erreur simulée pour le TP de supervision");
    }

    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // bonne pratique : restaurer l'etat d'interruption
            logger.error("Erreur dans le traitement", e);
        }
    }
}
