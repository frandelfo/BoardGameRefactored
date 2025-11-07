# Best Practices per la Manutenzione del Codice

## 🎯 Principi Generali

### 1. Single Responsibility Principle (SRP)
**Ogni classe deve avere una sola responsabilità**

✅ **Buono:**
```java
// MessageProtocol gestisce SOLO le costanti del protocollo
public class MessageProtocol {
    public static final String MSG_CONNECT = "CNN>";
    // ...
}
```

❌ **Da Evitare:**
```java
// Una classe che fa troppe cose
public class GameServer {
    // Gestisce socket
    // Gestisce logica di gioco
    // Gestisce timer
    // Gestisce giocatori
}
```

### 2. Open/Closed Principle (OCP)
**Le classi devono essere aperte all'estensione ma chiuse alla modifica**

✅ **Buono:**
```java
// Aggiungi nuovi vincoli senza modificare codice esistente
public class GameState {
    public static final int CONSTRAINT_ANYWHERE = 0;
    public static final int CONSTRAINT_START = 1;
    public static final int CONSTRAINT_END = 2;
    // Aggiungi CONSTRAINT_MIDDLE = 3 senza modificare altro
}
```

### 3. Dependency Inversion Principle (DIP)
**Dipendi da astrazioni, non da implementazioni concrete**

✅ **Buono:**
```java
// BombTimer dipende dall'interfaccia
public interface BombExplosionListener {
    void onBombExploded();
}
```

## 📝 Convenzioni di Naming

### Classi
- **PascalCase**: `GameOperativeCenter`, `ClientHandler`, `BombTimer`
- **Nomi descrittivi**: Devono indicare chiaramente la responsabilità

### Metodi
- **camelCase**: `startGame()`, `addPenaltyCard()`, `isGameInProgress()`
- **Verbi per azioni**: `start`, `stop`, `add`, `remove`, `update`
- **is/has per boolean**: `isActive()`, `hasStarted()`, `isGameInProgress()`
- **get/set per getter/setter**: `getPlayer()`, `setMaxPenaltyCards()`

### Variabili
- **camelCase**: `currentPlayer`, `penaltyCards`, `gameState`
- **Costanti UPPER_CASE**: `MAX_BOMB_TIME`, `MIN_BOMB_TIME`, `MSG_CONNECT`
- **Nomi significativi**: Evita abbreviazioni come `cp`, usa `currentPlayer`

### Package
- **lowercase**: `passalabombaserver`
- **Gerarchico**: Riflette la struttura logica

## 🔧 Linee Guida per le Modifiche

### Aggiungere una Nuova Funzionalità

1. **Identifica la classe responsabile**
   - Nuovi messaggi → `MessageProtocol`
   - Nuova logica di gioco → `GameState`
   - Nuovi dati giocatore → `Player`

2. **Verifica il principio SRP**
   - La funzionalità appartiene a questa classe?
   - Serve una nuova classe?

3. **Documenta con Javadoc**
   ```java
   /**
    * Descrizione breve del metodo.
    * 
    * @param parametro Descrizione del parametro
    * @return Descrizione del valore di ritorno
    * @throws Exception Descrizione dell'eccezione
    */
   public void nuovoMetodo(String parametro) {
       // Implementazione
   }
   ```

4. **Scrivi test**
   - Aggiungi test in `ManualTests.java`
   - O crea test JUnit

### Modificare Codice Esistente

1. **Comprendi prima di modificare**
   - Leggi la documentazione della classe
   - Comprendi le dipendenze
   - Verifica i test esistenti

2. **Fai modifiche piccole e incrementali**
   - Una funzionalità alla volta
   - Testa dopo ogni modifica
   - Commit frequenti con messaggi chiari

3. **Mantieni la compatibilità**
   - Non cambiare firme di metodi pubblici
   - Non rimuovere funzionalità esistenti
   - Depreca invece di rimuovere

## 🐛 Debugging e Logging

### Logging Efficace

✅ **Buono:**
```java
log("Avvio partita per " + players.size() + " giocatori");
log("Sillaba pescata: " + syllable + ", Vincolo: " + constraint);
logError("Errore durante la connessione del client: " + e.getMessage());
```

❌ **Da Evitare:**
```java
System.out.println("test");
System.out.println(x);
// Log senza contesto
```

### Livelli di Logging Consigliati
- **INFO**: Eventi importanti (connessione, inizio partita)
- **DEBUG**: Dettagli del flusso (cambio turno, pescaggio sillaba)
- **ERROR**: Errori che richiedono attenzione (eccezioni, problemi di rete)

## 🧪 Testing

### Test Unitari
Ogni classe dovrebbe avere test per:
- **Stato iniziale**: Verifica valori di default
- **Operazioni normali**: Test del flusso positivo
- **Casi limite**: Valori nulli, vuoti, estremi
- **Gestione errori**: Comportamento con input invalidi

### Esempio di Test Strutturato
```java
public static boolean testPlayer() {
    try {
        // Arrange (Preparazione)
        Player player = new Player(1, "TestPlayer");
        
        // Act (Azione)
        player.addPenaltyCard("CA");
        
        // Assert (Verifica)
        assert player.getPenaltyCount() == 1;
        
        return true;
    } catch (AssertionError e) {
        System.err.println("Test fallito: " + e.getMessage());
        return false;
    }
}
```

## 🔐 Sicurezza e Robustezza

### Validazione Input
✅ **Sempre validare:**
```java
public void setNickname(String nickname) {
    if (nickname == null || nickname.trim().isEmpty()) {
        throw new IllegalArgumentException("Nickname non può essere vuoto");
    }
    this.nickname = nickname.trim();
}
```

### Gestione Null
```java
// Usa Optional quando appropriato
public Optional<Player> findPlayer(String nickname) {
    return players.stream()
        .filter(p -> p.getNickname().equals(nickname))
        .findFirst();
}
```

### Sincronizzazione Thread
```java
// Metodi che modificano stato condiviso devono essere synchronized
public synchronized void addClient(ClientHandler client) {
    clients.add(client);
    updateGUI();
}
```

## 📚 Documentazione

### Javadoc Obbligatorio Per:
- Tutte le classi pubbliche
- Tutti i metodi pubblici
- Parametri complessi
- Valori di ritorno non ovvi
- Eccezioni lanciate

### Esempio Completo:
```java
/**
 * Gestisce lo stato della partita di "Passa la Bomba".
 * Include la gestione delle sillabe, dei vincoli e del turno corrente.
 * 
 * <p>Esempio di utilizzo:
 * <pre>
 * GameState state = new GameState();
 * state.setMaxPenaltyCards(10);
 * state.startGame("Player1");
 * </pre>
 * 
 * @author Nome Cognome
 * @version 1.0
 * @since 2025-10-30
 */
public class GameState {
    // ...
}
```

## 🔄 Workflow di Sviluppo

### Prima di Modificare
1. ✅ Comprendi il requisito
2. ✅ Identifica la classe/i coinvolta/e
3. ✅ Leggi la documentazione esistente
4. ✅ Verifica i test esistenti

### Durante lo Sviluppo
1. ✅ Scrivi codice pulito e leggibile
2. ✅ Aggiungi commenti dove necessario
3. ✅ Segui le convenzioni di naming
4. ✅ Mantieni metodi corti (max 20-30 righe)

### Dopo la Modifica
1. ✅ Testa il codice
2. ✅ Aggiorna la documentazione
3. ✅ Verifica che non ci siano errori di compilazione
4. ✅ Esegui i test esistenti
5. ✅ Commit con messaggio descrittivo

## 🚫 Anti-Pattern da Evitare

### 1. God Object
❌ Una classe che fa tutto
```java
// NO!
public class GameServer {
    // 100+ metodi
    // 1000+ righe
    // Fa tutto
}
```

### 2. Magic Numbers
❌ Numeri senza significato
```java
// NO!
if (count > 10) { ... }

// SÌ!
private static final int MAX_PENALTY_CARDS = 10;
if (count > MAX_PENALTY_CARDS) { ... }
```

### 3. Long Method
❌ Metodi troppo lunghi
```java
// NO!
public void processGame() {
    // 200 righe di codice
}

// SÌ! Dividi in metodi più piccoli
public void processGame() {
    initializeGame();
    startTimer();
    broadcastState();
}
```

### 4. Codice Duplicato
❌ Copy-paste
```java
// NO! Codice duplicato
if (player1.getPenalty() > 5) { endGame(); }
if (player2.getPenalty() > 5) { endGame(); }

// SÌ! Estrai in metodo
private void checkGameEnd(Player player) {
    if (player.getPenalty() > MAX_PENALTIES) {
        endGame();
    }
}
```

## 🎨 Code Style

### Formattazione
- **Indentazione**: 4 spazi (no tab)
- **Lunghezza riga**: Max 120 caratteri
- **Spazi**: Intorno agli operatori
- **Parentesi**: Sempre usare anche per singola linea if

### Esempio:
```java
// Buona formattazione
public void updateScore(Player player) {
    if (player != null) {
        int newScore = player.getScore() + 10;
        player.setScore(newScore);
        log("Score aggiornato: " + newScore);
    }
}
```

## 📞 Supporto e Risorse

- **Documentazione**: Vedi [INDEX.md](./INDEX.md)
- **Esempi**: Vedi [UsageExample.java](./src/passalabombaserver/UsageExample.java)
- **Test**: Vedi [ManualTests.java](./src/passalabombaserver/ManualTests.java)
- **Architettura**: Vedi [CLASS_DIAGRAM.md](./CLASS_DIAGRAM.md)

## ✅ Checklist Prima del Commit

- [ ] Codice compila senza errori
- [ ] Codice compila senza warning
- [ ] Test passano
- [ ] Javadoc aggiornato
- [ ] Nessun codice commentato
- [ ] Nessun TODO lasciato
- [ ] Convenzioni di naming rispettate
- [ ] Codice formattato correttamente

---

**Ricorda**: Codice pulito è codice che altri possono leggere, comprendere e modificare facilmente!
