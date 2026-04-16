# Simulateur de Parking Intelligent

## 1. But du projet

Ce projet est une simulation concurrente d'un parking avec interface graphique JavaFX.
Il montre comment plusieurs voitures (threads) accedent a un nombre limite de places, en respectant un ordre equitable grace a un semaphore.

Objectifs pedagogiques :
- Comprendre la concurrence en Java (threads, synchronization, semaphore).
- Visualiser en temps reel les entrees/sorties des voitures.
- Separer la logique metier de l'interface graphique.

## 2. Fonctionnement general

Le systeme simule un parking de n places (3 par defaut).
Les voitures arrivent en parallele depuis plusieurs portes (3 par defaut).
Chaque voiture est un thread independant :
- Elle demande l'entree du parking.
- Si une place est disponible, elle entre.
- Elle reste garee un temps aleatoire.
- Elle sort et libere la place.

Un flux continu de nouvelles voitures est genere automatiquement.

## 3. Architecture du projet (pas a pas)

### Etape 1 - Point d'entree
- Fichier : `src/main/java/parking/Main.java`
- Role : lance JavaFX et demarre plusieurs threads generateurs (une porte = un flux de voitures).

### Etape 2 - Interface graphique
- Fichier : `src/main/java/parking/ParkingGUI.java`
- Role : affiche :
  - les voitures en attente par porte,
  - le nombre de places libres,
  - la liste des voitures presentes,
  - le journal des evenements.

### Etape 3 - Logique du parking
- Fichier : `src/main/java/parking/Parking.java`
- Role : gere l'acces concurrent au parking.
- Mecanisme cle : `Semaphore(capacity, true)`
  - `capacity` limite le nombre de voitures simultanees,
  - `true` active l'equite (FIFO) pour eviter la famine.

### Etape 4 - Comportement d'une voiture
- Fichier : `src/main/java/parking/Car.java`
- Role : represente une voiture executee dans son propre thread.
- Cycle de vie : demander entree -> se garer -> sortir.

### Etape 5 - Style visuel
- Fichier : `src/main/resources/style.css`
- Role : personnalise l'apparence JavaFX.

## 4. Concurrence utilisee

Le projet utilise :
- `Thread` : chaque voiture s'execute en parallele.
- `Semaphore` : controle du nombre de places disponibles.
- `AtomicInteger` : suivi thread-safe du nombre de voitures presentes.
- `Platform.runLater(...)` : mise a jour sure de l'UI JavaFX depuis des threads de fond.

## 5. Prerequis

- Java 17 (JDK 17)
- Maven 3.8+
- OS compatible JavaFX (Windows, Linux, macOS)

## 6. Installation et execution

Depuis la racine du projet :

```bash
mvn clean javafx:run
```

Si tout est correct :
- la fenetre JavaFX s'ouvre,
- les logs defilent dans le terminal,
- l'interface affiche les voitures et les evenements en direct.

## 7. Sorties attendues

Exemples de messages :
- `Voiture 1 demande a entrer...`
- `Voiture 1 est ENTREE dans le parking.`
- `Voiture 1 est SORTIE du parking.`

Exemple de compteur visuel dans l'interface :
- `Porte 1 : 2 voiture(s)`
- `Porte 2 : 0 voiture(s)`
- `Porte 3 : 4 voiture(s)`

## 8. Parametres modifiables

Dans `Main.java`, vous pouvez ajuster :
- la capacite du parking (constante `CAPACITE_PARKING`),
- le nombre de portes (constante `NOMBRE_PORTES`),
- la frequence d'arrivee des voitures,
- et dans `Car.java`, la duree de stationnement.

## 9. Pistes d'amelioration

- Ajouter des statistiques (temps moyen d'attente, taux d'occupation).
- Ajouter plusieurs types de vehicules.
- Permettre de modifier la capacite depuis l'interface.
- Exporter les logs dans un fichier.

## 10. Resume

Ce projet est une base simple et claire pour apprendre la programmation concurrente en Java avec visualisation JavaFX.
Il met en pratique des concepts essentiels (threads, semaphore, FIFO, UI thread-safe) dans un cas concret et facile a etendre.
