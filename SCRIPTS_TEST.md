# Scripts de Test - TP 27

## Commandes à exécuter dans l'ordre

### 1. Démarrage des services
```bash
docker compose up -d --build
```

### 2. Vérification des health checks
```bash
curl -s http://localhost:8082/actuator/health
curl -s http://localhost:8081/actuator/health
curl -s http://localhost:8083/actuator/health
curl -s http://localhost:8084/actuator/health
```

### 3. Partie A - Création livre test
```bash
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"TP-Concurrency","author":"Demo","stock":10}'
```

### 4. Récupération ID livre
```bash
curl -s http://localhost:8081/api/books | grep "TP-Concurrency"
```
Note : Remplacer BOOK_ID par l'ID obtenu

### 5. Partie B - Test simple
```bash
curl -X POST http://localhost:8081/api/books/BOOK_ID/borrow
```

### 6. Partie C - Load test Bash
```bash
chmod +x loadtest.sh
./loadtest.sh BOOK_ID 50
```

### 7. Partie D - Load test PowerShell
```powershell
.\loadtest.ps1 -BookId BOOK_ID -Requests 50
```

### 8. Partie E - Vérification stock final
```bash
curl -s http://localhost:8081/api/books | grep "TP-Concurrency"
```

### 9. Partie F - Test résilience

#### 9.1 Stop pricing-service
```bash
docker compose stop pricing-service
```

#### 9.2 Créer livre fallback
```bash
curl -X POST http://localhost:8081/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"TP-Fallback","author":"Demo","stock":10}'
```

#### 9.3 Récupérer ID fallback
```bash
curl -s http://localhost:8081/api/books | grep "TP-Fallback"
```

#### 9.4 Load test avec fallback
```bash
./loadtest.sh ID_FALLBACK 30
```

#### 9.5 Relancer pricing-service
```bash
docker compose start pricing-service
```

### 10. Partie G - Métriques Resilience4j

#### 10.1 Linux/Mac
```bash
curl -s http://localhost:8081/actuator/metrics | grep -i resilience
```

#### 10.2 Windows PowerShell
```powershell
(Invoke-RestMethod http://localhost:8081/actuator/metrics).names | Select-String -Pattern "resilience"
```

#### 10.3 Logs Resilience4j (optionnel)
```bash
docker compose logs -f book-service-1
```

## Résultats attendus

### Load test normal
- Success (200): 10
- Conflict (409): 40
- Other: 0

### Load test avec pricing down
- Success (200): 10 (avec price=0.0)
- Conflict (409): 20
- Other: 0

### Stock final
- TP-Concurrency: stock = 0
- TP-Fallback: stock = 0
- Jamais de stock négatif

### Métriques visibles
- resilience4j_circuitbreaker_calls
- resilience4j_retry_calls
- resilience4j_circuitbreaker_state
