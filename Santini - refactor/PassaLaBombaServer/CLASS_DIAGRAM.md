# Diagramma delle Classi - Passa la Bomba Server

```
┌─────────────────────────────────────────────────────────────────────┐
│                         MessageProtocol                             │
├─────────────────────────────────────────────────────────────────────┤
│ + MSG_CONNECT: String = "CNN>"                                      │
│ + MSG_ACCEPT: String = "ACC"                                        │
│ + MSG_STATE: String = "STE>"                                        │
│ + MSG_WORD: String = "WRD>"                                         │
│ + MSG_WORD_OK: String = "YOK"                                       │
│ + MSG_LOG: String = "LOG>"                                          │
│ + MSG_NOT_OK: String = "NOK>"                                       │
│ + MSG_BOMB_EXPLODED: String = "BOM>"                                │
│ + MSG_END_GAME: String = "END>"                                     │
│ + MSG_PENALTY_CARD: String = "PEN>"                                 │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                              Player                                 │
├─────────────────────────────────────────────────────────────────────┤
│ - id: Integer                                                       │
│ - nickname: String                                                  │
│ - penaltyCards: ArrayList<String>                                   │
├─────────────────────────────────────────────────────────────────────┤
│ + Player(id: Integer, nickname: String)                             │
│ + addPenaltyCard(syllable: String): void                            │
│ + getPenaltyCount(): int                                            │
│ + getPenaltyCards(): List<String>                                   │
│ + getId(): Integer                                                  │
│ + getNickname(): String                                             │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                            GameState                                │
├─────────────────────────────────────────────────────────────────────┤
│ + CONSTRAINT_ANYWHERE: int = 0                                      │
│ + CONSTRAINT_START: int = 1                                         │
│ + CONSTRAINT_END: int = 2                                           │
│ - ALL_SYLLABLES: List<String>                                       │
│ - availableSyllables: ArrayList<String>                             │
│ - currentSyllable: String                                           │
│ - currentConstraint: Integer                                        │
│ - currentPlayerNickname: String                                     │
│ - syllablesDrawnCount: int                                          │
│ - maxPenaltyCards: int                                              │
│ - gameInProgress: boolean                                           │
├─────────────────────────────────────────────────────────────────────┤
│ + GameState()                                                       │
│ + startGame(firstPlayerNickname: String): void                      │
│ + endGame(): void                                                   │
│ + drawNewSyllableAndConstraint(): void                              │
│ + isWordValid(word: String): boolean                                │
│ + getConstraintDescription(): String                                │
│ + isMaxPenaltyReached(): boolean                                    │
│ + getCurrentSyllable(): String                                      │
│ + getCurrentConstraint(): Integer                                   │
│ + getCurrentPlayerNickname(): String                                │
│ + setCurrentPlayerNickname(nickname: String): void                  │
│ + isGameInProgress(): boolean                                       │
│ + setMaxPenaltyCards(max: int): void                                │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                            BombTimer                                │
├─────────────────────────────────────────────────────────────────────┤
│ - MIN_BOMB_TIME: int = 10                                           │
│ - MAX_BOMB_TIME: int = 60                                           │
│ - timer: Timer                                                      │
│ - currentDuration: int                                              │
│ - explosionListener: BombExplosionListener                          │
├─────────────────────────────────────────────────────────────────────┤
│ + BombTimer()                                                       │
│ + setExplosionListener(listener: BombExplosionListener): void       │
│ + start(): int                                                      │
│ + stop(): void                                                      │
│ + isActive(): boolean                                               │
│ + getCurrentDuration(): int                                         │
├─────────────────────────────────────────────────────────────────────┤
│ «interface» BombExplosionListener                                   │
│   + onBombExploded(): void                                          │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                          ClientHandler                              │
├─────────────────────────────────────────────────────────────────────┤
│ - clientSocket: Socket                                              │
│ - server: GameOperativeCenter                                       │
│ - in: BufferedReader                                                │
│ - out: PrintWriter                                                  │
│ - player: Player                                                    │
├─────────────────────────────────────────────────────────────────────┤
│ + ClientHandler(socket: Socket, server: GameOperativeCenter)       │
│ + initializePlayer(id: Integer, nickname: String): void             │
│ + sendMessage(message: String): void                                │
│ + close(): void                                                     │
│ + run(): void                                                       │
│ + addPenaltyCard(syllable: String): void                            │
│ + getNickname(): String                                             │
│ + getId(): Integer                                                  │
│ + getPlayer(): Player                                               │
│ - handleConnection(): boolean                                       │
│ - processMessages(): void                                           │
│ - handleWordMessage(message: String): void                          │
│ - isMyTurn(): boolean                                               │
│ - requestAdminValidation(word: String): boolean                     │
│ - acceptWord(word: String): void                                    │
│ - rejectWord(): void                                                │
│ - cleanup(): void                                                   │
└─────────────────────────────────────────────────────────────────────┘
                           │
                           │ implements Runnable
                           ▼

┌─────────────────────────────────────────────────────────────────────┐
│                      GameOperativeCenter                            │
├─────────────────────────────────────────────────────────────────────┤
│ - serverSocket: ServerSocket                                        │
│ - clients: ArrayList<ClientHandler>                                 │
│ - nextClientId: int                                                 │
│ - serverRunning: boolean                                            │
│ - serverPort: int                                                   │
│ - logTextArea: JTextArea                                            │
│ - statusLabel: JLabel                                               │
│ - gameState: GameState                                              │
│ - bombTimer: BombTimer                                              │
├─────────────────────────────────────────────────────────────────────┤
│ + GameOperativeCenter(port: int, logTextArea: JTextArea,           │
│                       statusLabel: JLabel)                          │
│ + log(message: String): void                                        │
│ + logError(message: String): void                                   │
│ + avviaServer(): void                                               │
│ + fermaServer(): void                                               │
│ + registerClient(handler: ClientHandler, nickname: String): void    │
│ + unregisterClient(handler: ClientHandler): void                    │
│ + broadcast(message: String): void                                  │
│ + avviaPartita(): void                                              │
│ + passTurn(currentHandler: ClientHandler): void                     │
│ + isWordValidForCurrentConstraint(word: String): boolean            │
│ + isGameInProgress(): boolean                                       │
│ + getCurrentPlayerNickname(): String                                │
│ + getCurrentSyllable(): String                                      │
│ + getCurrentConstraintDescription(): String                         │
│ + setMaxS(maxS: int): void                                          │
│ - closeServerSocket(): void                                         │
│ - getClientByNickname(nickname: String): ClientHandler              │
│ - findClientIndex(handler: ClientHandler): int                      │
│ - calculateNextPlayerIndex(currentIndex: int): int                  │
│ - handleBombExplosion(): void                                       │
│ - processBombExplosion(player: ClientHandler): void                 │
│ - endGameAndDeclareWinner(): void                                   │
│ - determineWinner(): String                                         │
│ - startBombTimer(): void                                            │
│ - updateGUI(): void                                                 │
│ - updatePlayerListTextArea(): void                                  │
│ - updateStatusLabel(): void                                         │
│ - broadcastGameState(): void                                        │
│ - sendGameStateToClient(handler: ClientHandler): void               │
└─────────────────────────────────────────────────────────────────────┘


RELAZIONI TRA LE CLASSI:

GameOperativeCenter "1" ──┬── "1" GameState
                          │
                          ├── "1" BombTimer
                          │
                          └── "0..*" ClientHandler

ClientHandler "1" ────────── "1" Player

GameOperativeCenter ──uses──> MessageProtocol
ClientHandler ──uses──> MessageProtocol

BombTimer ──implements──> BombExplosionListener
GameOperativeCenter ──implements──> BombExplosionListener
```

## Legenda

- **Attributi:**
  - `+` pubblico
  - `-` privato
  - `«interface»` interfaccia

- **Relazioni:**
  - `──>` usa/dipende da
  - `────` ha/contiene
  - `▼` implementa

## Descrizione delle Relazioni

1. **GameOperativeCenter → GameState (1:1)**
   - Il centro operativo gestisce un singolo stato di gioco

2. **GameOperativeCenter → BombTimer (1:1)**
   - Il centro operativo utilizza un timer per la bomba

3. **GameOperativeCenter → ClientHandler (1:N)**
   - Il centro operativo gestisce multipli handler per i client connessi

4. **ClientHandler → Player (1:1)**
   - Ogni handler gestisce un singolo giocatore

5. **GameOperativeCenter → MessageProtocol (uso)**
   - Utilizza le costanti del protocollo per la comunicazione

6. **ClientHandler → MessageProtocol (uso)**
   - Utilizza le costanti del protocollo per la comunicazione

7. **BombTimer ↔ BombExplosionListener (implementazione)**
   - Il timer notifica tramite il listener quando esplode
