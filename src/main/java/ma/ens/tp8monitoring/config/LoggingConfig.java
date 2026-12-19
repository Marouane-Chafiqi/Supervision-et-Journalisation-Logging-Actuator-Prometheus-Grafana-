package ma.ens.tp8monitoring.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

@Configuration
public class LoggingConfig {

    /**
     * Journalise chaque requete HTTP entrante (niveau DEBUG).
     * Les appels /actuator/** (scrape Prometheus toutes les 5 s) sont exclus pour ne pas noyer les logs.
     */
    @Bean
    public CommonsRequestLoggingFilter requestLoggingFilter() {
        CommonsRequestLoggingFilter filter = new CommonsRequestLoggingFilter() {
            @Override
            protected boolean shouldLog(HttpServletRequest request) {
                return !request.getRequestURI().startsWith("/actuator") && super.shouldLog(request);
            }
        };
        filter.setIncludeQueryString(true);
        filter.setIncludeClientInfo(false);
        filter.setIncludePayload(false);
        filter.setBeforeMessagePrefix("REQUETE : [");
        filter.setAfterMessagePrefix("REQUETE TERMINEE : [");
        return filter;
    }
}
