# TP 27 : Test de charge & Observabilité : Concurrence + Verrou DB + Resilience4j + Actuator Metrics

## Architecture
- **MySQL** : Base de données partagée (port 3306)
- **pricing-service** : Service de pricing (port 8082)
- **book-service-1/2/3** : 3 instances du service book (ports 8081, 8083, 8084)

## Prérequis
- Docker et Docker Compose
- Maven
- Git Bash (pour Windows) ou terminal Linux/Mac

## Démarrage
```bash
docker compose up -d --build
```

## Vérification des services
```bash
curl -s http://localhost:8082/actuator/health
curl -s http://localhost:8081/actuator/health
curl -s http://localhost:8083/actuator/health
curl -s http://localhost:8084/actuator/health
```

## Partie A - Créer un livre avec stock connu
```bash
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"TP-Concurrency","author":"Demo","stock":10}'
```

Récupérer l'ID :
```bash
curl -s http://localhost:8081/api/books
```

## Partie B - Test sanity check
```bash
curl -X POST http://localhost:8081/api/books/BOOK_ID/borrow
```

## Partie C - Test de charge (Linux/Mac)
```bash
chmod +x loadtest.sh
./loadtest.sh BOOK_ID 50
```

## Partie D - Test de charge (Windows PowerShell)
```powershell
.\loadtest.ps1 -BookId BOOK_ID -Requests 50
```

## Partie E - Vérification du stock
```bash
curl -s http://localhost:8081/api/books
```

## Partie F - Test de résilience
1. Arrêter pricing-service :
```bash
docker compose stop pricing-service
```

2. Créer un nouveau livre :
```bash
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"TP-Fallback","author":"Demo","stock":10}'
```

3. Lancer le test de charge :
```bash
./loadtest.sh ID_FALLBACK 30
```

4. Relancer pricing-service :
```bash
docker compose start pricing-service
```

## Partie G - Métriques Actuator
```bash
curl -s http://localhost:8081/actuator/metrics | grep -i resilience
```

Ou PowerShell :
```powershell
(Invoke-RestMethod http://localhost:8081/actuator/metrics).names | Select-String -Pattern "resilience"
```

## Résultats attendus
- **Stock initial = 10, requests = 50** :
  - Success (200) ≈ 10
  - Conflict (409) ≈ 40
  - Other ≈ 0
- **Avec pricing down** : price = 0.0 (fallback)
- **Stock jamais négatif** : grâce au verrou DB
- **Métriques Resilience4j** : Retry et CircuitBreaker activés

## Points clés démontrés
1. **Verrou DB** : `findByIdForUpdate()` avec `@Lock(LockModeType.PESSIMISTIC_WRITE)`
2. **Circuit Breaker** : Bascule automatique sur fallback quand pricing-service est down
3. **Retry** : Tentatives automatiques en cas d'échec
4. **Load balancing** : Répartition sur 3 instances
5. **Observabilité** : Métriques via Actuator
