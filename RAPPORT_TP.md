# Rapport TP 27 - Test de charge & Observabilité

## Objectifs du TP
Ce TP permet de vérifier :
- Des emprunts concurrents sur 3 instances (8081/8083/8084)
- Le verrou DB empêche le stock de devenir négatif
- Quand pricing-service tombe, book-service continue grâce au fallback
- Les métriques Actuator confirment que Retry et CircuitBreaker se déclenchent

## Architecture implémentée

### Services
1. **MySQL** (port 3306) : Base de données partagée
2. **pricing-service** (port 8082) : Service de pricing avec Resilience4j
3. **book-service-1/2/3** (ports 8081, 8083, 8084) : 3 instances du service book

### Technologies utilisées
- Spring Boot 3.2.0
- Spring Data JPA avec MySQL
- Resilience4j (Retry + CircuitBreaker)
- Spring Boot Actuator
- Docker & Docker Compose

## Implémentation clé

### 1. Verrouillage pessimiste (BookRepository.java)
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT b FROM Book b WHERE b.id = :id")
Optional<Book> findByIdForUpdate(Long id);
```

### 2. Service de résilience (PricingServiceClient.java)
```java
@Retry(name = "pricingService", fallbackMethod = "getPriceFallback")
@CircuitBreaker(name = "pricingService", fallbackMethod = "getPriceFallback")
public double getPrice(Long bookId) {
    // Appel au pricing service
}
```

### 3. Configuration Resilience4j (application.yml)
```yaml
resilience4j:
  retry:
    instances:
      pricingService:
        maxAttempts: 3
        waitDuration: 1000
  circuitbreaker:
    instances:
      pricingService:
        failureRateThreshold: 50
        waitDurationInOpenState: 30s
        slidingWindowSize: 10
```

## Scripts de test

### Load test Bash (loadtest.sh)
- Répartit 50 requêtes sur 3 instances
- Compte les succès (200), conflits (409), et erreurs
- Génère des fichiers de détail

### Load test PowerShell (loadtest.ps1)
- Version Windows utilisant les jobs PowerShell
- Même logique de répartition et comptage

## Résultats attendus

### Test normal (stock=10, requests=50)
- **Success (200)** : ≈ 10 (emprunts réussis)
- **Conflict (409)** : ≈ 40 (stock épuisé)
- **Other** : ≈ 0 (erreurs)

### Test avec pricing-service down
- **Success** : ≈ 10 avec price = 0.0 (fallback)
- **Conflict** : ≈ 20 (stock épuisé)
- **Fallback activé** : prix à 0.0 quand service down

### Vérification du stock
- Stock final = 0 (jamais négatif)
- Preuve du verrouillage DB fonctionnel

## Métriques observables

### Actuator endpoints
- `/actuator/health` : État des services
- `/actuator/metrics` : Métriques Resilience4j
- Métriques disponibles :
  - `resilience4j_circuitbreaker_calls`
  - `resilience4j_retry_calls`
  - `resilience4j_circuitbreaker_state`

## Preuves à collecter

1. **Load test results** : Capture de `./loadtest.sh BOOK_ID 50`
2. **Stock final** : Capture de `curl /api/books` montrant stock = 0
3. **Fallback test** : Capture avec pricing down + price = 0.0
4. **Métriques** : Capture de `/actuator/metrics` avec métriques resilience

## Conclusion

### Le verrou DB est nécessaire en multi-instances
Car sans verrouillage, les accès concurrents au même livre depuis différentes instances peuvent créer des incohérences :
- Lecture simultanée du même stock
- Décrémentation multiple du même stock
- Stock négatif ou incohérent

### Rôle du Circuit Breaker et Fallback
- **Circuit Breaker** : Détecte les pannes du pricing-service et ouvre le circuit après seuil d'erreurs
- **Fallback** : Fournit une réponse par défaut (price = 0.0) quand le service est indisponible
- **Retry** : Tente automatiquement plusieurs fois avant de déclarer l'échec
- **Résilience** : Le book-service continue de fonctionner même si pricing-service est down

Ce TP démontre l'importance de la résilience et de la gestion de la concurrence dans les architectures microservices.
