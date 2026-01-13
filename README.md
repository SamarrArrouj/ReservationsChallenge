# Challenge Backend – API de Gestion de Réservations

API REST Spring Boot permettant de réserver des ressources partagées, avec gestion stricte de la concurrence et validation des règles métier.

## Fonctionnalités principales
- Création de réservations temporelles
- Vérification automatique des conflits (pas de double réservation)
- Consultation des réservations par ressource
- Gestion des utilisateurs et ressources (via base de données)

## Règles métier retenues
1. **Avance minimale** : une réservation doit être faite **au moins 1 heure à l’avance**.  
   → *Justification* : éviter les réservations de dernière minute qui perturbent la planification.
2. **Exclusivité temporelle** : deux réservations ne peuvent **jamais chevaucher** le même créneau sur la même ressource.  
   → *Justification* : garantir l’unicité d’accès à la ressource.
3. **Limite utilisateur** : un utilisateur ne peut avoir **plus de 5 réservations actives** en même temps.  
   → *Justification* : prévenir l’accaparement des ressources par un seul utilisateur.
4. **Validité temporelle** : le créneau doit respecter `start < end`.  
   → *Justification* : intégrité des données.

## Arbitrages techniques
- **Base de données** : **H2 en mémoire**  
  → *Pourquoi ?* Permet un démarrage immédiat sans installation externe, facilitant l’évaluation du code.
- **Gestion de la concurrence** : isolation `SERIALIZABLE` au niveau transactionnel  
  → *Pourquoi ?* C’est la seule isolation qui garantit l’absence de double réservation même sous forte charge concurrente.
- **Architecture** : couche service isolée pour la logique métier, contrôleur léger, entités JPA propres  
  → *Pourquoi ?* Séparation claire des responsabilités, testabilité, maintenabilité.
- **Tests** : couvrent les cas critiques (création valide, détection de conflit) avec H2  
  → *Pourquoi ?* Valider la robustesse de la logique métier sans dépendance externe.

## Endpoints disponibles
- `POST /api/reservations?userId=1&resourceId=1&start=2026-03-01T10:00:00&endTime=2026-03-01T11:00:00`  
  → Crée une réservation
- `GET /api/reservations/resource/{resourceId}`  
  → Liste les réservations d’une ressource

> **Données de test** : insérer via la console H2 (`http://localhost:8084/h2-console`) :
> ```sql
> INSERT INTO APP_USER (id, name, email) VALUES (1, 'Samar', 'samar@test.com');
> INSERT INTO RESSOURCE (id, name) VALUES (1, 'Salle A');
> ```

## Limites connues
- Pas d’authentification (hors scope du challenge).
- Pas d’annulation de réservation implémentée (mais statut `CANCELLED` prévu pour l’évolutivité).
- Pas de pagination (volume de données faible attendu).

## Lancement
```bash
mvn spring-boot:run
