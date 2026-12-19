package ma.ens.tp8monitoring.controller;

import ma.ens.tp8monitoring.service.DemoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    private final DemoService service;

    public DemoController(DemoService service) {
        this.service = service;
    }

    /** Traitement normal (~500 ms) : alimente compteur, timer et logs INFO. */
    @GetMapping("/process")
    public String process() {
        return service.processData();
    }

    /** Requete lente (par defaut 3 s) : sert a declencher l'alerte de latence. */
    @GetMapping("/slow")
    public String slow(@RequestParam(defaultValue = "3000") long ms) {
        return service.slowProcess(ms);
    }

    /** Provoque une erreur HTTP 500 : sert a voir les erreurs dans les metriques et les logs ERROR. */
    @GetMapping("/fail")
    public String fail() {
        return service.fail();
    }
}
