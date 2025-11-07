# Refactoring del Progetto PassaLaBombaServer

## Panoramica
Il refactoring ha ristrutturato il codice del server "Passa la Bomba" separando le responsabilità in classi distinte per migliorare la manutenibilità, la leggibilità e la testabilità del codice.

## Struttura Prima del Refactoring
In origine, tutta la logica era concentrata in un'unica classe `GameOperativeCenter.java` (~538 righe) che gestiva:
- Connessioni di rete
- Stato del gioco
- Timer della bomba
- Gestione dei client
- Interfaccia GUI
- Protocollo di comunicazione

## Struttura Dopo il Refactoring

### 1. **MessageProtocol.java**
**Responsabilità:** Definisce tutte le costanti del protocollo di comunicazione
- Messaggi di connessione (CNN>, ACC)
- Messaggi di stato (STE>, LOG>)
- Messaggi di gioco (WRD>, YOK, NOK>)
- Messaggi di eventi (BOM>, END>, PEN>)

**Vantaggi:**
- Centralizza tutte le costanti di protocollo
- Facilita la manutenzione del protocollo
- Riduce gli errori di battitura

### 2. **Player.java**
**Responsabilità:** Modello dati per un giocatore
- ID univoco del giocatore
- Nickname
- Gestione delle carte penalità

**Vantaggi:**
- Separazione chiara tra dati e logica
- Facilita l'estensione delle informazioni del giocatore
- Immutabilità parziale per maggiore sicurezza

### 3. **GameState.java**
**Responsabilità:** Gestisce lo stato della partita
- Sillabe disponibili e pescate
- Vincoli posizionali (inizio, fine, ovunque)
- Turno corrente
- Validazione delle parole
- Conteggio delle carte penalità

**Metodi principali:**
- `startGame()` - Inizializza una nuova partita
- `endGame()` - Termina la partita
- `drawNewSyllableAndConstraint()` - Pesca nuova sillaba e vincolo
- `isWordValid()` - Verifica se una parola rispetta il vincolo
- `isMaxPenaltyReached()` - Controlla se è stato raggiunto il limite

**Vantaggi:**
- Logica di gioco isolata e testabile
- Facilita l'aggiunta di nuove regole
- Gestione centralizzata dello stato

### 4. **BombTimer.java**
**Responsabilità:** Gestisce il timer della bomba
- Durata casuale tra 10 e 60 secondi
- Avvio e arresto del timer
- Notifica di esplosione tramite listener

**Interfaccia:**
- `BombExplosionListener` - Callback per l'evento di esplosione

**Vantaggi:**
- Timer completamente indipendente dal resto del gioco
- Facilmente testabile e sostituibile
- Pattern Observer per le notifiche

### 5. **ClientHandler.java**
**Responsabilità:** Gestisce la connessione con un singolo client
- Comunicazione socket con il client
- Ricezione e validazione dei messaggi
- Interazione con l'amministratore per validazione parole
- Gestione del ciclo di vita della connessione

**Metodi principali:**
- `handleConnection()` - Gestisce la connessione iniziale
- `processMessages()` - Elabora i messaggi ricevuti
- `handleWordMessage()` - Gestisce l'invio di una parola
- `requestAdminValidation()` - Richiede conferma all'admin

**Vantaggi:**
- Gestione client isolata e indipendente
- Codice più leggibile e manutenibile
- Facilita l'aggiunta di nuovi tipi di messaggi

### 6. **GameOperativeCenter.java** (Refactorizzato)
**Responsabilità:** Coordinatore principale del server
- Avvio e arresto del server
- Registrazione e rimozione dei client
- Coordinamento del flusso di gioco
- Aggiornamento dell'interfaccia GUI
- Broadcasting dei messaggi

**Metodi principali:**
- `avviaServer()` / `fermaServer()` - Gestione del server
- `registerClient()` / `unregisterClient()` - Gestione client
- `avviaPartita()` - Avvia una nuova partita
- `passTurn()` - Passa al turno successivo
- `handleBombExplosion()` - Gestisce l'esplosione della bomba
- `updateGUI()` - Aggiorna l'interfaccia grafica

**Vantaggi:**
- Codice ridotto da ~538 a ~500 righe più leggibili
- Responsabilità chiare e ben definite
- Più facile da debuggare e mantenere

## Benefici del Refactoring

### 1. **Separazione delle Responsabilità (SRP)**
Ogni classe ha una singola responsabilità ben definita, seguendo il principio SOLID.

### 2. **Manutenibilità**
- Modifiche al protocollo: toccare solo `MessageProtocol.java`
- Modifiche alla logica di gioco: toccare solo `GameState.java`
- Modifiche al timer: toccare solo `BombTimer.java`

### 3. **Testabilità**
Ogni componente può essere testato in isolamento:
- `GameState` - Test della logica di gioco
- `BombTimer` - Test del timing
- `Player` - Test dei dati del giocatore

### 4. **Riusabilità**
Le classi possono essere riutilizzate in altri progetti:
- `MessageProtocol` - Per altri giochi con protocollo simile
- `BombTimer` - Per qualsiasi gioco con timer casuale
- `Player` - Come base per altri modelli di giocatore

### 5. **Leggibilità**
- Nomi di metodi più descrittivi e chiari
- Suddivisione logica del codice
- Javadoc completo per ogni classe e metodo pubblico

### 6. **Estensibilità**
Facile aggiungere nuove funzionalità:
- Nuovi tipi di vincoli in `GameState`
- Nuovi messaggi in `MessageProtocol`
- Nuove statistiche in `Player`

## Pattern di Design Utilizzati

1. **Observer Pattern**: `BombTimer` utilizza un listener per notificare l'esplosione
2. **Model-View-Controller (MVC)**: Separazione tra dati (`Player`, `GameState`), vista (GUI) e controllo (`GameOperativeCenter`)
3. **Single Responsibility Principle**: Ogni classe ha una responsabilità unica
4. **Dependency Injection**: `GameOperativeCenter` riceve le dipendenze nel costruttore

## Compatibilità
Il refactoring mantiene la compatibilità con:
- Il protocollo di comunicazione esistente
- Il client `PassaLaBombaClient`
- L'interfaccia grafica `FrameServer`

## Prossimi Passi Suggeriti

1. **Test Unitari**: Creare test per ogni classe
2. **Logging Framework**: Sostituire `System.out.println` con un framework di logging (es. Log4j)
3. **Configuration File**: Esternalizzare le configurazioni (porta, tempi, sillabe)
4. **Database**: Salvare statistiche e storico partite
5. **Thread Pool**: Utilizzare un ExecutorService per gestire i client
6. **Exception Handling**: Creare eccezioni personalizzate per gestire errori specifici

## Autore del Refactoring
Refactoring eseguito per migliorare la qualità del codice del progetto "Passa la Bomba".

---
*Nota: Tutto il codice è stato documentato con Javadoc per facilitare la comprensione e la manutenzione futura.*
