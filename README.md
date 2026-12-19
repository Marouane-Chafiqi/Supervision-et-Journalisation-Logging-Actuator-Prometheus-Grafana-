# TP16 – Supervision et journalisation (Actuator + Prometheus + Grafana)

Prérequis : **Docker Desktop** (ou Docker Engine + Compose). Java/Maven non nécessaires (compilation dans Docker).

## Démarrage
```bash
docker compose up -d --build
docker compose ps
```
| Service | URL | Identifiants |
|---|---|---|
| Application | http://localhost:8080/process | – |
| Actuator – health | http://localhost:8080/actuator/health | – |
| Actuator – métriques | http://localhost:8080/actuator/metrics | – |
| Format Prometheus | http://localhost:8080/actuator/prometheus | – |
| Prometheus | http://localhost:9090 (Status → Targets, Alerts) | – |
| Grafana | http://localhost:3000 | admin / admin |

Grafana est **pré-configuré** : la source Prometheus et le dashboard *« Spring Boot – Supervision (TP) »*
(dossier *TP Supervision*) sont déjà là, rien à importer.

## Générer du trafic
```bash
./scripts/load.sh            # trafic normal
./scripts/load.sh errors     # + erreurs HTTP 500  (alerte HighErrorRate)
./scripts/load.sh slow       # + requêtes lentes   (alerte HighLatency)
```
Sans bash (Windows PowerShell) : `1..60 | ForEach-Object { curl.exe -s http://localhost:8080/process; Start-Sleep -Milliseconds 500 }`

Endpoints de démonstration : `/process` (500 ms), `/slow?ms=3000`, `/fail` (HTTP 500).

## Logs
```bash
docker compose logs -f app                                   # console
docker compose exec app tail -f logs/application.log         # fichier
```
Changer le niveau **sans redémarrer** (endpoint `loggers`) :
```bash
curl -X POST http://localhost:8080/actuator/loggers/ma.ens.tp8monitoring \
     -H "Content-Type: application/json" -d '{"configuredLevel":"TRACE"}'
curl http://localhost:8080/actuator/loggers/ma.ens.tp8monitoring
```

## Requêtes PromQL (dans Prometheus ou Grafana → Explore)
```
sum(rate(http_server_requests_seconds_count{uri!~"/actuator.*"}[1m]))     # requêtes / seconde
jvm_memory_used_bytes{area="heap"}                                         # mémoire utilisée
histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[1m])))   # p95
demo_process_count_total                                                   # compteur personnalisé
rate(logback_events_total{level="error"}[1m])                              # erreurs loguées / s
up{job="spring-boot-app"}                                                  # 1 = UP, 0 = DOWN
```

## Alertes (Prometheus → onglet *Alerts*)
`ApplicationDown`, `HighLatency`, `HighErrorRate`, `HighHeapUsage` : fichier `prometheus/alerts.yml`.
Test : `docker compose stop app` → après ~10 s, `ApplicationDown` passe en *Pending* puis *Firing*.
`docker compose start app` pour revenir à la normale.
(Pas d’Alertmanager dans ce TP : les alertes sont visibles dans l’interface ; l’envoi d’emails/Slack se configure
dans Grafana Alerting – *Alerting → Contact points* puis *Alert rules*.)

## Variante sans Docker
1. `mvn spring-boot:run`  (logs dans `logs/application.log`)
2. Télécharger Prometheus, puis `./prometheus --config.file=prometheus/prometheus.local.yml`
   (copier aussi `alerts.yml` à côté du fichier de config)
3. Télécharger Grafana, `./bin/grafana-server`, source de données **http://localhost:9090**.
4. Dashboards → Import → ID **4701** (nécessite le tag `application`, déjà ajouté par `management.metrics.tags.application`).

## Sécurité (bonne pratique)
`management.endpoints.web.exposure.include=*` expose aussi `env`, `beans`, `heapdump`… : à ne jamais faire en production.
Ici seuls `health, info, metrics, prometheus, loggers` sont exposés. En production : port de gestion séparé
(`management.server.port`), Spring Security sur `/actuator/**`, ou accès restreint au réseau interne.

## Différences avec l’énoncé (et pourquoi)
- **Étape 4 manquante dans l’énoncé** : ajout de **métriques personnalisées** (Counter + Timer Micrometer) et d’un filtre de journalisation des requêtes (`LoggingConfig`).
- **Cible Prometheus `app:8080`** dans Docker (et non `host.docker.internal`) ; **source Grafana `http://prometheus:9090`** (et non `localhost`, qui désignerait le conteneur Grafana lui-même).
- **`rule_files` ajouté** dans `prometheus.yml` : sans cela, `alerts.yml` n’est jamais chargé.
- Tag **`application`** sur toutes les métriques et histogrammes HTTP activés (p95, dashboard 4701).
- `version: '3.8'` supprimé (obsolète) ; versions d’images **épinglées** (pas de `latest`).
- Provisioning Grafana (datasource + dashboard) : tout est prêt au démarrage, reproductible.
- Rotation des logs (10 Mo / 7 jours) et exclusion de `/actuator` des logs de requêtes (scrape toutes les 5 s).
