package core;

import javax.swing.JPanel;

import entities.Bullet;
import entities.NPC;
import entities.Player;
import input.Inputhandler;
import ui.Dialoguemanager;
import ui.Drawmenu;
import ui.TimerBar;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.awt.Dimension;

import levels.Mission1;
import levels.RoomManager;
import levels.Room;

import ui.UIStyle;
import music.BackgroundMusic;

public class Gamepanel extends JPanel {

    private boolean useContainScaling = false;

    public void toggleScaleMode() {
        useContainScaling = !useContainScaling;
        System.out.println("Modo de escalado cambiado. useContainScaling=" + useContainScaling);
        repaint();
    }

    public boolean isUseContainScaling() {
        return useContainScaling;
    }

    public Gamestate gameState = Gamestate.MENU;
    private Gamestate prevGameState = Gamestate.MENU;
    
    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        setPreferredSize(new Dimension(width, height));
    }


    public static final int VIRTUAL_WIDTH = 800;
    public static final int VIRTUAL_HEIGHT = 600;
    List<NPC> npcs;
    Camera camera;
    Player player;
    Inputhandler input;
    boolean dialogoActivo = false;
    NPC npcDialogando = null;
    int lineaDialogo = 0;
    List<List<String>> npcDialogos;
    TimerBar timerBar;
    boolean needsReset = false;
    Drawmenu menu = new Drawmenu();
    ui.RankingScreen rankingScreen = new ui.RankingScreen();
    List<Bullet> bullets = new ArrayList<>();
    Mission1 shootingMission;
    levels.Mission2 dodgeMission;
    levels.Mission3 drinkMission;
    levels.Mission4 protectMission;
    public levels.Mission5 danceMission;
    
    RoomManager roomManager;
    
    ui.MissionInstructions missionInstructions;
    private boolean waitingForMissionStart = false;
    private Runnable pendingMissionStart = null;
    
    ui.MissionTracker missionTracker;
    
    ui.TemporaryMessage temporaryMessage;
    
    public ui.GameOverScreen gameOverScreen;
    
    public ui.VictoryScreen victoryScreen;
    
    utils.ScoreCalculator scoreCalculator;
    
    public ui.NameInputDialog nameInputDialog;

    private long lastTokenChangeTime = 0;
    private boolean roomTransitionActive = false;
    private int pendingRoomId = -1;
    private long roomTransitionStart = 0;
    private int roomTransitionDuration = 800;

    private String playerName = "Anónimo";

    public void setPlayerName(String name) {
        this.playerName = name;
    }
    
    public String getPlayerName() {
        return playerName;
    }
    
    public void finalizeGame() {
        scoreCalculator.finalizeGame();
        int finalScore = scoreCalculator.calculateScore();
        
        utils.RankingManager.RankingEntry newEntry = new utils.RankingManager.RankingEntry(
            playerName,
            finalScore,
            scoreCalculator.getMissionsCompleted()
        );
        
        List<utils.RankingManager.RankingEntry> ranking = utils.RankingManager.loadRanking();
        ranking.add(newEntry);
        
        utils.RankingManager.saveRanking(ranking);
        
        gameOverScreen.show(scoreCalculator.getScoreBreakdown());
    }

    public Gamepanel() throws IOException {
        scoreCalculator = new utils.ScoreCalculator();
        nameInputDialog = new ui.NameInputDialog();
        
        int baseTimerSeconds = 20;
    int adjustedTimerSeconds = (int) (baseTimerSeconds * DifficultyManager.getDificultad().getMultiplicadorTiempo());
        timerBar = new TimerBar(VIRTUAL_WIDTH - 180, 50, 150, 30, adjustedTimerSeconds);
	    input = new Inputhandler(this);
	    this.addKeyListener(input);
	    this.addMouseListener(input);
	    this.addMouseMotionListener(input);
	    this.setFocusable(true);
	    this.requestFocusInWindow();
	    setPreferredSize(new Dimension(VIRTUAL_WIDTH, VIRTUAL_HEIGHT));
	    setBackground(Color.BLACK);

	    camera = new Camera(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
	    player = new Player(400, 300, input);
	    npcs = new ArrayList<>();
	    npcDialogos = Dialoguemanager.cargarDialogos();
	    
	    roomManager = new RoomManager(npcDialogos);
	    
	    npcs = roomManager.getCurrentRoomNPCs();
        System.out.println("Sistema de habitaciones inicializado");
        System.out.println("Habitacion actual: " + roomManager.getCurrentRoom().getRoomName());
        System.out.println("NPCs en habitacion: " + npcs.size());
        
        Room initialRoom = roomManager.getCurrentRoom();
        if (initialRoom != null) {
            camera.setMapaD(initialRoom.getMapWidth(), initialRoom.getMapHeight());
        }
        
        missionInstructions = new ui.MissionInstructions(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        
        missionTracker = new ui.MissionTracker();
        
        temporaryMessage = new ui.TemporaryMessage();
        
        gameOverScreen = new ui.GameOverScreen();
        
        victoryScreen = new ui.VictoryScreen();
        scoreCalculator = new utils.ScoreCalculator();
        
        nameInputDialog = new ui.NameInputDialog();
	}



    public void update() {
    if (nameInputDialog != null) {
        nameInputDialog.update();
    }
    
    if (temporaryMessage != null) {
        temporaryMessage.update();
    }
    
    if (missionInstructions != null) {
        missionInstructions.update();
        if (missionInstructions.isActive() && input.shoot) {
            missionInstructions.dismiss();
            input.shoot = false;
            
            if (waitingForMissionStart && pendingMissionStart != null) {
                pendingMissionStart.run();
                waitingForMissionStart = false;
                pendingMissionStart = null;
            }
        }
    }
    
    if (prevGameState != gameState) {
        handleStateChange(prevGameState, gameState);
        prevGameState = gameState;
    }
    
    if (gameState == Gamestate.NAME_JUGADOR) {
        if (!nameInputDialog.isActive()) {
            nameInputDialog.show("¡Bienvenido! Por favor, ingresa tu nombre:", () -> {
                playerName = nameInputDialog.getPlayerName();
                gameState = Gamestate.MENU;
            });
        }
        return;
    }
    
    updateBackgroundMusicState();

    if (input.esc) {
        if (gameState == Gamestate.PLAYING) {
            gameState = Gamestate.PAUSE;
        } else if (gameState == Gamestate.PAUSE) {
            gameState = Gamestate.PLAYING;
        }
        input.esc = false;
    }

    switch (gameState) {
        case NAME_JUGADOR: {
            break;
        }
    case VICTORIA: {
            break;
        }
        case MENU: {
            if (input.enter) {
                gameState = Gamestate.PLAYING;
                input.enter = false;
            }
            break;
        }
        case PLAYING: {
            if (!dialogoActivo && !waitingForMissionStart) {
                if (roomManager.getCurrentRoom() != null) {
                    player.actualizarConColisiones(roomManager.getCurrentRoom());
                } else {
                    player.actualizar();
                }
                
                if (roomManager.getCurrentRoom() != null) {
                    player.constrainToMapBounds(roomManager.getCurrentRoom().getMapWidth(), roomManager.getCurrentRoom().getMapHeight());
                }
                camera.centrarJ(player);

                if (shootingMission != null && shootingMission.isShootingMissionActive() && input.shoot && player.canShoot()) {
                    double dirX = 0;
                    double dirY = -1;

                    Bullet bullet = new Bullet(player.getCenterX(), player.getCenterY(), 10, 10, dirX, dirY);
                    addBullet(bullet);
                    player.registerShoot();
                    input.shoot = false;
                }

                if (protectMission != null && protectMission.isMissionActive() && input.shoot && player.canShoot()) {
                    double dirX = 0, dirY = 0;
                    switch (player.facingDirection) {
                        case UP: dirY = -1; break;
                        case DOWN: dirY = 1; break;
                        case LEFT: dirX = -1; break;
                        case RIGHT: dirX = 1; break;
                    }

                    Bullet bullet = new Bullet(player.getCenterX(), player.getCenterY(), 10, 10, dirX, dirY);
                    addBullet(bullet);
                    player.registerShoot();
                    input.shoot = false;
                }
            }

            boolean anyMissionActive = (shootingMission != null && shootingMission.isShootingMissionActive()) ||
                                      (dodgeMission != null && dodgeMission.isMissionActive()) ||
                                      (protectMission != null && protectMission.isMissionActive()) ||
                                      (danceMission != null && danceMission.isMissionActive());
            
            if (!dialogoActivo && !waitingForMissionStart && !anyMissionActive) {
                int targetRoomId = roomManager.checkTokenInteraction(player.posX, player.posY);
                long now = System.currentTimeMillis();
                if (targetRoomId != -1 && now - lastTokenChangeTime > 1000) {
                    if (!roomTransitionActive) {
                        roomTransitionActive = true;
                        pendingRoomId = targetRoomId;
                        roomTransitionStart = now;
                        if (roomManager.getCurrentRoom() != null) {
                            String destName = "";
                            try {
                                java.util.List<entities.RoomToken> tokens = roomManager.getCurrentRoom().getTokens();
                                for (entities.RoomToken t : tokens) {
                                    if (t.getTargetRoomId() == targetRoomId) { destName = t.getLabel(); break; }
                                }
                            } catch (Exception ex) { /* ignore */ }
                            temporaryMessage.show("Entrando a: " + (destName.isEmpty() ? "..." : destName), roomTransitionDuration);
                        }
                    }
                }
            }

            if (roomTransitionActive) {
                long now2 = System.currentTimeMillis();
                if (now2 - roomTransitionStart >= roomTransitionDuration) {
                    roomManager.changeRoom(pendingRoomId);
                    npcs = roomManager.getCurrentRoomNPCs();
                    System.out.println("NPCs cargados: " + npcs.size());
                    lastTokenChangeTime = now2;
                    
                    double[] spawnPoint = roomManager.getSpawnPoint();
                    player.posX = spawnPoint[0];
                    player.posY = spawnPoint[1];
                    Room currentRoom = roomManager.getCurrentRoom();
                    if (currentRoom != null) {
                        camera.setMapaD(currentRoom.getMapWidth(), currentRoom.getMapHeight());
                    }
                    roomTransitionActive = false;
                    pendingRoomId = -1;
                }
            }

            if (input.e) {
                if (!dialogoActivo) {
                    manejarDialogo();
                    input.e = false;
                } else {
                    manejarDialogo();
                    input.e = false;
                }
            }

            if (!waitingForMissionStart) {
                if (dodgeMission != null && dodgeMission.isMissionActive()) {
                    dodgeMission.update(player);
                }

                if (drinkMission != null && drinkMission.isMissionActive()) {
                    drinkMission.update(player);
                }

                if (protectMission != null && protectMission.isMissionActive()) {
                    protectMission.update(player);
                }

                if (danceMission != null && danceMission.isMissionActive()) {
                    danceMission.update();
                }
            }

            if (timerBar.isActive()) {
                timerBar.update();
                if (timerBar.isFinished() && !needsReset) {
                    player.resetPosition();
                    needsReset = true;
                }
                repaint();
            } else {
                needsReset = false;
            }

            if (shootingMission != null && shootingMission.isShootingMissionActive()) {
                Iterator<Bullet> it = bullets.iterator();
                boolean missionJustEnded = false;
                while (it.hasNext()) {
                    Bullet bullet = it.next();
                    bullet.move();
                    if (bullet.isActive() && bullet.hitsTarget(shootingMission.getHitboxX(), shootingMission.getHitboxY(), shootingMission.getHitboxWidth(), shootingMission.getHitboxHeight())) {
                        bullet.deactivate();
                        shootingMission.incrementHits();
                        if (shootingMission.getCurrentHits() >= shootingMission.getRequiredHits()) {
                            shootingMission.terminado(player);
                            missionJustEnded = true;
                            break;
                        }
                    }
                    if (!bullet.isActive()) {
                        it.remove();
                    }
                }
                if (missionJustEnded) {
                    return;
                }
            }

            if (protectMission != null && protectMission.isMissionActive()) {
                Iterator<Bullet> it = bullets.iterator();
                while (it.hasNext()) {
                    Bullet bullet = it.next();
                    bullet.move();
                    protectMission.handleBulletCollision(bullet);
                    if (!bullet.isActive() || 
                        bullet.posX < -10 || bullet.posX > VIRTUAL_WIDTH + 10 ||
                        bullet.posY < -10 || bullet.posY > VIRTUAL_HEIGHT + 10) {
                        it.remove();
                    }
                }
            }

            break;
        }
        case PAUSE: {
            if (input.e) {
                manejarDialogo();
                input.e = false;
            }
            break;
        }
        case RANKING: {
            if (input.esc) {
                gameState = Gamestate.MENU;
                input.esc = false;
            }
            break;
        }
        case GAME_OVER: {
            if (input.enter) {
                restartToMenu();
                input.enter = false;
            }
            break;
        }
    }
}
    
	private void manejarDialogo() {
	    if (!dialogoActivo) {
	        for (NPC npc : npcs) {
	            if (npc.Estacerca(player.posX, player.posY)) {
                    // Si el NPC ya completo su mision, no se puede hablar con el
	                if (npc.isMissionCompleted()) {
	                    System.out.println("Este NPC ya completó su misión.");
	                    temporaryMessage.show("¡Este personaje ya completó su misión!", 2000);
	                    return; // Salir del método sin activar diálogo
	                }
	                
                    // Si el NPC es opcional (solo lore), siempre se puede hablar con el
	                if (!npc.isOptional()) {
	                    // Para NPCs obligatorios, verificar si se puede interactuar
	                    if (!missionTracker.canInteractWithNPC(npc.getid())) {
	                        System.out.println("No puedes hablar con este NPC todavia. Completa la mision actual primero.");
	                        temporaryMessage.show("¡Completa la mision actual antes de hablar con este personaje!", 3000);
	                        return;
	                    }
	                }
	                
	                dialogoActivo = true;
	                npcDialogando = npc;
	                lineaDialogo = 0;
	                System.out.println("Dialogo iniciado con NPC " + npc.getid());
	                break;
	            }
	        }
	    } else {
	        if (npcDialogando != null) {
	            List<String> dialogos = npcDialogando.getdialogos();
	            if (lineaDialogo < dialogos.size() - 1) {
	                lineaDialogo++;
	            } else {
	                dialogoActivo = false;
	                System.out.println("Dialogo terminado con NPC " + npcDialogando.getid());
	                
                    // NPCs 1-4: Solo marcar como completados (preparacion)
	                if (npcDialogando.getid() >= 1 && npcDialogando.getid() <= 4) {
	                    missionTracker.completeMission(npcDialogando.getid(), npcs);
                        // No iniciar timer para NPCs de solo dialogo
	                }
	                // NPC 5: Mauro - Pulseada
	                else if (npcDialogando.getid() == 5) {
	                    // Iniciar pulseada con Mauro
	                    if (!missionTracker.isMissionCompleted(5)) {
	                        missionInstructions.show(new String[]{
	                            "[MAURO] ¡Mauro te desafia a una pulseada!",
	                            "Presiona las teclas que aparecen en pantalla lo más rapido posible",
	                            "Cada tecla correcta debilita su fuerza",
	                            "¡Gánale antes de que se acabe el tiempo!",
	                            "Presiona ESPACIO para comenzar"
	                        });
	                        
                            // Configurar la mision pero no iniciarla hasta que se presione espacio
	                        waitingForMissionStart = true;
	                        pendingMissionStart = () -> {
	                            danceMission = new levels.Mission5(this);
	                            danceMission.empezar(player);
	                            System.out.println("¡Pulseada con Mauro iniciada!");
	                        };
	                    } else {
                            // Mision ya completada
	                        String[] completedInfo = {
	                            "¡Ya le ganaste la pulseada a Mauro!",
	                            "Continua con las demas misiones"
	                        };
	                        missionInstructions.show(completedInfo);
	                    }
	                }
                    // NPC 6: Colo - Mision de disparo
	                else if (npcDialogando.getid() == 6) {
	                    player.posX = 400;
	                    player.posY = 300;
	                    
                        // Calcular hits requeridos segun dificultad
	                    int baseHits = 10;
	                    int requiredHits = baseHits;
                        DifficultyManager.Difficulty diff = DifficultyManager.getDificultad();
	                    switch (diff) {
	                        case FACIL:
	                            requiredHits = baseHits; // 10 hits
	                            break;
	                        case NORMAL:
	                            requiredHits = baseHits + 2; // 12 hits
	                            break;
	                        case DIFICIL:
	                            requiredHits = baseHits + 4; // 14 hits
	                            break;
	                        case EXTREMO:
	                            requiredHits = baseHits + 6; // 16 hits
	                            break;
	                    }
	                    
	                    // Mostrar instrucciones y esperar confirmación
	                    missionInstructions.show(new String[]{
	                        "[COLO] ¡Dispara al Colo mientras se mueve!",
	                        "Tu personaje se mueve automáticamente de lado a lado",
	                        "Usa ESPACIO para disparar",
	                        "¡Hazle " + requiredHits + " tiros para completar la mision!"
	                    });
	                    
	                    waitingForMissionStart = true;
	                    pendingMissionStart = () -> {
	                        timerBar.start();
	                        
	                        shootingMission = new levels.Mission1(this);
	                        shootingMission.empezar(player);
	                        new Thread(() -> {
	                            while (timerBar.isActive() && shootingMission != null && shootingMission.isShootingMissionActive()) {
	                                try {
	                                    Thread.sleep(100);
	                                } catch (InterruptedException e) {
	                                    e.printStackTrace();
	                                }
	                            }
	                            if (shootingMission != null && shootingMission.isShootingMissionActive()) {
	                                shootingMission.fallar(player);
	                            }
	                        }).start();
	                    };
	                }
	                else if (npcDialogando.getid() == 7) {
	                    missionInstructions.show(new String[]{
	                        "[RANDOM] ¡Esquiva a la gente que salta en el POGO!",
	                        "Usa W, A, S, D para moverte libremente",
	                        "¡El enemigo mas grande (Violeta) es el más peligroso!",
	                        "Tienes 3 vidas - ¡Sobrevive 45 segundos!"
	                    });
	                    
	                    waitingForMissionStart = true;
	                    pendingMissionStart = () -> {
	                        dodgeMission = new levels.Mission2(this);
	                        dodgeMission.empezar(player);
	                    };
	                }
	                else if (npcDialogando.getid() == 8) {
	                    missionInstructions.show(new String[]{
	                        "[JP] ¡JP esta furioso! Protege al Hacha de las botellas",
	                        "Usa W, A, S, D para moverte y dispara con ESPACIO",
	                        "Destruye las botellas antes de que golpeen al Hacha",
	                        "El Hacha tiene 5 vidas - ¡Sobrevive 90 segundos!"
	                    });
	                    
	                    waitingForMissionStart = true;
	                    pendingMissionStart = () -> {
	                        protectMission = new levels.Mission4(this);
	                        protectMission.empezar(player);
	                        System.out.println("¡Protege al Hacha de las botellas de JP!");
	                    };
	                }
	                else if (npcDialogando.getid() == 9) {
	                    if (!missionTracker.hasTomasMissionStarted()) {
	                        missionInstructions.show(new String[]{
	                            "[TOMAS] ¡Ayuda a Tomas a relajarse llevandole tragos!",
	                            "Ve a la BARRA (esquina superior derecha) y acércate para tomar un trago",
	                            "Lleva el trago a Tomas acercandote a el",
	                            "Necesitas llevarle " + missionTracker.getTragosRequeridos() + " tragos en total",
	                            "¡Puedes hacerlo mientras realizas otras misiones!"
	                        });
	                        
	                        waitingForMissionStart = true;
	                        pendingMissionStart = () -> {
	                            missionTracker.startTomasMission();
	                            drinkMission = new levels.Mission3(this);
	                            drinkMission.empezar(player);
	                            System.out.println("Misión de tragos iniciada. Progreso: " + missionTracker.getTragosProgress());
	                        };
	                    } else if (missionTracker.isTomasMissionActive()) {
	                        String[] progressInfo = {
	                            "Misión de tragos en progreso:",
	                            "Tragos entregados: " + missionTracker.getTragosProgress(),
	                            "Ve a la BARRA para tomar mas tragos",
	                            "¡Sigue llevando tragos mientras haces otras misiones!"
	                        };
	                        missionInstructions.show(progressInfo);
	                    } else {
	                        String[] completedInfo = {
	                            "¡Mision de tragos completada!",
	                            "Tomás está muy agradecido",
	                            "Continua con las demás misiones"
	                        };
	                        missionInstructions.show(completedInfo);
	                    }
	                }
	                npcDialogando = null;
	                lineaDialogo = 0;
	                repaint();
	            }
	        }
	    }
	}



    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D gOrig = (Graphics2D) g;

        if (nameInputDialog != null && nameInputDialog.isActive()) {
            nameInputDialog.draw(gOrig, getWidth(), getHeight());
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();

    double scaleX = getWidth() / (double) VIRTUAL_WIDTH;
    double scaleY = getHeight() / (double) VIRTUAL_HEIGHT;
        double scale;
        if (useContainScaling) {
            scale = Math.min(scaleX, scaleY);
        } else {
            scale = Math.max(scaleX, scaleY);
        }
        int scaledW = (int) Math.round(VIRTUAL_WIDTH * scale);
        int scaledH = (int) Math.round(VIRTUAL_HEIGHT * scale);
        int offsetX = (getWidth() - scaledW) / 2;
        int offsetY = (getHeight() - scaledH) / 2;

        g2d.translate(offsetX, offsetY);
        g2d.scale(scale, scale);

        if (gameState == Gamestate.MENU) {
            menu.dibujarMenuInicio(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            g2d.dispose();
            return;
        }
        if (gameState == Gamestate.RANKING) {
            rankingScreen.draw(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            g2d.dispose();
            return;
        }
        if (gameState == Gamestate.PAUSE) {
                        menu.dibujarPauseMenu(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            g2d.dispose();
            return;
        }
        if (gameState == Gamestate.GAME_OVER) {
            if (gameOverScreen != null && missionTracker != null) {
                gameOverScreen.setFailures(missionTracker.getFailureCount());
                gameOverScreen.draw(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            }
            g2d.dispose();
            return;
        }
    if (gameState == Gamestate.VICTORIA) {
            if (victoryScreen != null) {
                victoryScreen.draw(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            }
            g2d.dispose();
            return;
        }

    camera.centrarJ(player);

        java.awt.geom.AffineTransform originalTransform = g2d.getTransform();
        
        g2d.translate(-camera.getXOffset(), -camera.getYOffset());
        
        roomManager.getCurrentRoom().drawBackground(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        
        roomManager.getCurrentRoom().drawObstacles(g2d);
        
        boolean missionActive = (shootingMission != null && shootingMission.isShootingMissionActive()) ||
                                (dodgeMission != null && dodgeMission.isMissionActive()) ||
                                (protectMission != null && protectMission.isMissionActive());
        
        if (!missionActive || (drinkMission != null && drinkMission.isMissionActive())) {
            roomManager.getCurrentRoom().drawTokens(g2d, player.posX, player.posY);
        }
        
        java.util.List<NPC> npcsCopy = new java.util.ArrayList<>(npcs);
        int currentMissionNPC = missionTracker != null ? missionTracker.getCurrentMissionNPC() : -1;
        
        for (NPC npc : npcsCopy) {
            if (camera.esVisible((float) npc.getPosX(), (float) npc.getPosY(), 32, 32)) {
                npc.dibujarNPC(g2d);
                
                if (npc.getid() == currentMissionNPC && !npc.isMissionCompleted()) {
                    drawMissionIndicator(g2d, npc);
                }
                
                if (npc.Estacerca(player.posX, player.posY) && !dialogoActivo && !npc.isMissionCompleted()) {
                    Dialoguemanager.dibujarE(g2d, npc);
                }
            }
        }

        if (dodgeMission != null && dodgeMission.isMissionActive()) {
            g2d.setColor(new Color(100, 100, 100, 100));
            g2d.fillRect(dodgeMission.getAreaX(), dodgeMission.getAreaY(), 
                        dodgeMission.getAreaWidth(), dodgeMission.getAreaHeight());
            g2d.setColor(Color.WHITE);
            g2d.drawRect(dodgeMission.getAreaX(), dodgeMission.getAreaY(), 
                        dodgeMission.getAreaWidth(), dodgeMission.getAreaHeight());
        }
        
        if (protectMission != null && protectMission.isMissionActive()) {
            java.util.List<levels.Mission4.JPEnemy> jpsCopy = new java.util.ArrayList<>(protectMission.getJpEnemies());
            for (int i = 0; i < jpsCopy.size(); i++) {
                levels.Mission4.JPEnemy jp = jpsCopy.get(i);
                
                if (protectMission.getJpImage() != null) {
                    g2d.drawImage(protectMission.getJpImage(), 
                                 jp.x, 
                                 jp.y, 
                                 protectMission.getJpWidth(), 
                                 protectMission.getJpHeight(), 
                                 null);
                } else {
                    g2d.setColor(Color.RED);
                    g2d.fillRect(jp.x, jp.y, 
                                protectMission.getJpWidth(), protectMission.getJpHeight());
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.drawRect(jp.x, jp.y, 
                                protectMission.getJpWidth(), protectMission.getJpHeight());
                }
                
                int jpBarX = jp.x;
                int jpBarY = jp.y - 15;
                int jpBarWidth = protectMission.getJpWidth();
                int jpBarHeight = 8;
                g2d.setColor(Color.BLACK);
                g2d.fillRect(jpBarX, jpBarY, jpBarWidth, jpBarHeight);
                g2d.setColor(Color.RED);
                int jpHealthWidth = (int)((double)jp.vidas / jp.vidasMax * jpBarWidth);
                g2d.fillRect(jpBarX, jpBarY, jpHealthWidth, jpBarHeight);
                g2d.setColor(Color.WHITE);
                g2d.drawRect(jpBarX, jpBarY, jpBarWidth, jpBarHeight);
                g2d.drawString("JP" + (i+1), jpBarX + 10, jpBarY - 3);
            }
            
            // Dibujar el Hacha (el protegido)
            if (protectMission.getHachaImage() != null) {
                // Si la imagen está cargada, dibujarla
                g2d.drawImage(protectMission.getHachaImage(), 
                             protectMission.getHachaX(), 
                             protectMission.getHachaY(), 
                             protectMission.getHachaWidth(), 
                             protectMission.getHachaHeight(), 
                             null);
            } else {
                // Si no hay imagen, dibujar un rectangulo azul por defecto
                g2d.setColor(Color.BLUE);
                g2d.fillRect(protectMission.getHachaX(), protectMission.getHachaY(), 
                            protectMission.getHachaWidth(), protectMission.getHachaHeight());
                g2d.setColor(Color.CYAN);
                g2d.drawRect(protectMission.getHachaX(), protectMission.getHachaY(), 
                            protectMission.getHachaWidth(), protectMission.getHachaHeight());
            }
            
            // Barra de vida del Hacha
            int hachaBarX = protectMission.getHachaX() - 10;
            int hachaBarY = protectMission.getHachaY() - 15;
            int hachaBarWidth = protectMission.getHachaWidth() + 20;
            int hachaBarHeight = 8;
            g2d.setColor(Color.BLACK);
            g2d.fillRect(hachaBarX, hachaBarY, hachaBarWidth, hachaBarHeight);
            g2d.setColor(Color.GREEN);
            int hachaHealthWidth = (int)((double)protectMission.getHachaVidas() / protectMission.getHachaVidasMax() * hachaBarWidth);
            g2d.fillRect(hachaBarX, hachaBarY, hachaHealthWidth, hachaBarHeight);
            g2d.setColor(Color.WHITE);
            g2d.drawRect(hachaBarX, hachaBarY, hachaBarWidth, hachaBarHeight);
            g2d.drawString("HACHA", hachaBarX + 5, hachaBarY - 3);
            
            // Dibujar botellas
            java.util.List<levels.Mission4.Bottle> bottlesCopy = new java.util.ArrayList<>(protectMission.getBottles());
            for (levels.Mission4.Bottle bottle : bottlesCopy) {
                bottle.draw(g2d);
            }
        }
        
        // Verificar si hay otras misiones activas
        boolean otherMissionActive = (shootingMission != null && shootingMission.isShootingMissionActive()) ||
                                     (dodgeMission != null && dodgeMission.isMissionActive()) ||
                                     (protectMission != null && protectMission.isMissionActive());
        
        // Verificar habitaciones para la mision de tragos
    boolean inKitchen = (roomManager.getCurrentRoom().getRoomId() == 1); // Cocina
    boolean inBasement = (roomManager.getCurrentRoom().getRoomId() == 3); // Sotano
        
    // Dibujar BARRA en la COCINA (habitacion 1) - SOLO si no hay otras misiones activas
        if (drinkMission != null && drinkMission.isMissionActive() && !drinkMission.isCompleted() && !otherMissionActive && inKitchen) {
            // Dibujar la barra con imagen o color por defecto
            if (drinkMission.getBarImage() != null) {
                // Usar la imagen barra1.png
                g2d.drawImage(drinkMission.getBarImage(), 
                            drinkMission.getBarX(), drinkMission.getBarY(), 
                            drinkMission.getBarWidth(), drinkMission.getBarHeight(), null);
            } else {
                // por defecto: dibujar rectangulo marron si no hay imagen
                g2d.setColor(new Color(139, 69, 19)); // Color marron (barra)
                g2d.fillRect(drinkMission.getBarX(), drinkMission.getBarY(), 
                            drinkMission.getBarWidth(), drinkMission.getBarHeight());
            }
            
            // Borde amarillo
            g2d.setColor(Color.YELLOW);
            g2d.drawRect(drinkMission.getBarX(), drinkMission.getBarY(), 
                        drinkMission.getBarWidth(), drinkMission.getBarHeight());
            
            // Indicador si puede tomar trago
            if (drinkMission.canTakeDrink()) {
                g2d.setColor(Color.GREEN);
                g2d.drawString("BARRA", drinkMission.getBarX() + 5, drinkMission.getBarY() - 5);
            } else {
                long cooldown = drinkMission.getRemainingCooldown();
                if (cooldown > 0) {
                    g2d.setColor(Color.RED);
                    g2d.drawString("Espera: " + (cooldown / 1000 + 1) + "s", 
                                 drinkMission.getBarX() - 10, drinkMission.getBarY() - 5);
                }
            }
        }
        
    // Dibujar TOMAS en el SOTANO (habitacion 3) - SOLO si no hay otras misiones activas
        if (drinkMission != null && drinkMission.isMissionActive() && !drinkMission.isCompleted() && !otherMissionActive && inBasement) {
            // NO dibujar nada adicional, el NPC4 (Tomas) ya se dibuja normalmente
            // Solo dibujar un indicador de entrega encima del NPC si el jugador tiene un trago
            if (drinkMission.playerHasDrink()) {
                // Dibujar indicador de entrega sobre Tomas
                g2d.setColor(new Color(255, 215, 0, 200)); // Amarillo dorado
                int indicatorX = (int)drinkMission.getTomasX() - 10;
                int indicatorY = (int)drinkMission.getTomasY() - 50;
                g2d.fillOval(indicatorX, indicatorY, 20, 20);
                g2d.setColor(Color.WHITE);
                g2d.drawString("↓", indicatorX + 6, indicatorY + 15);
            }
            
            // Dibujar barra de progreso sobre Tomas (NPC 9)
            java.util.List<NPC> npcsForProgress = new java.util.ArrayList<>(npcs);
            for (NPC npc : npcsForProgress) {
                if (npc.getid() == 9) { // Cambiado de 4 a 9 para Tomas
                    int barX = (int)npc.getPosX() - 10;
                    int barY = (int)npc.getPosY() - 20;
                    int barWidth = drinkMission.getProgressBarWidth();
                    int barHeight = drinkMission.getProgressBarHeight();
                    
                    // Fondo de la barra
                    g2d.setColor(Color.DARK_GRAY);
                    g2d.fillRect(barX, barY, barWidth, barHeight);
                    
                    // Progreso
                    g2d.setColor(Color.ORANGE);
                    int progressWidth = (int)((double)drinkMission.getTragosEntregados() / 
                                             drinkMission.getTragosRequeridos() * barWidth);
                    g2d.fillRect(barX, barY, progressWidth, barHeight);
                    
                    // Borde
                    g2d.setColor(Color.WHITE);
                    g2d.drawRect(barX, barY, barWidth, barHeight);
                    
                    // Texto de tragos
                    g2d.drawString(drinkMission.getTragosEntregados() + "/" + 
                                 drinkMission.getTragosRequeridos(), barX + barWidth + 5, barY + 8);
                }
            }
        }

        // Dibujar jugador
        player.dibujarJ(g2d);
        
    // Indicador si el jugador tiene un trago (SOLO si no hay otras misiones activas Y estamos en cocina o sotano)
        if (drinkMission != null && drinkMission.playerHasDrink() && !otherMissionActive && (inKitchen || inBasement)) {
            g2d.setColor(Color.ORANGE);
            g2d.fillOval((int)player.posX + 10, (int)player.posY - 15, 15, 15);
            g2d.setColor(Color.YELLOW);
            g2d.drawOval((int)player.posX + 10, (int)player.posY - 15, 15, 15);
        }
        
        // Dibujar enemigos de Mission2
         if (dodgeMission != null && dodgeMission.isMissionActive()) {
            java.util.List<entities.Enemy> enemiesCopy = new java.util.ArrayList<>(dodgeMission.getEnemies());
            for (entities.Enemy enemy : enemiesCopy) {
                // Usar el metodo sobrecargado que acepta la imagen del jefe
                enemy.draw(g2d, dodgeMission.getVioletaImage());
            }
         }
         
         // Dibujar balas
        java.util.List<Bullet> bulletsCopy = new java.util.ArrayList<>(bullets);
        for (Bullet bullet : bulletsCopy) {
            bullet.draw(g2d);
        }
         
         // Dibujar zona de impacto e indicador si la mision de disparo esta activa
         if (shootingMission != null && shootingMission.isShootingMissionActive()) {
             // Dibujar imagen si esta disponible, sino rectangulo rojo
             if (shootingMission.getColoImage() != null) {
                 g2d.drawImage(shootingMission.getColoImage(), 
                              shootingMission.getHitboxX(), 
                              shootingMission.getHitboxY(), 
                              shootingMission.getHitboxWidth(), 
                              shootingMission.getHitboxHeight(), 
                              null);
             } else {
                 g2d.setColor(Color.RED);
                 g2d.fillRect(shootingMission.getHitboxX(), shootingMission.getHitboxY(), shootingMission.getHitboxWidth(), shootingMission.getHitboxHeight());
             }
             // Indicador de golpes centrado arriba de la imagen
             g2d.setColor(Color.WHITE);
             g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 16));
             String hitsText = "Hits: " + shootingMission.getCurrentHits() + " / " + shootingMission.getRequiredHits();
             java.awt.FontMetrics fm = g2d.getFontMetrics();
             int textWidth = fm.stringWidth(hitsText);
             int centerX = shootingMission.getHitboxX() + (shootingMission.getHitboxWidth() / 2) - (textWidth / 2);
             int textY = shootingMission.getHitboxY() - 20;
             g2d.drawString(hitsText, centerX, textY);
         }

        if (!useContainScaling) {
            g2d.translate(camera.getXOffset(), camera.getYOffset());
            // Aplicar un ligero escalado a todas las UI 
            double uiScale = 0.90; // reducir al 90%
            // Guardar la transform actual (con la traslacion de la camara)
            java.awt.geom.AffineTransform uiBase = g2d.getTransform();
            // Escalar alrededor del centro del area visible para mantener centrados los elementos
            int pivotX = VIRTUAL_WIDTH / 2;
            int pivotY = VIRTUAL_HEIGHT / 2;
            g2d.translate(pivotX, pivotY);
            g2d.scale(uiScale, uiScale);
            g2d.translate(-pivotX, -pivotY);

            // Area visible en coordenadas virtuales
            double minVisibleY = -offsetY / scale;
            double maxVisibleY = (-offsetY + getHeight()) / scale;
            int margin = 12; // margen seguro dentro del area visible

            // TimerBar: posicionarla en el centro superior del area visible, pero si
            // la parte superior esta recortada, bajarla. Evitar solapamiento con
            // el MissionTracker que tambien puede estar en la parte superior.
            if (timerBar != null && timerBar.isActive()) {
                int defaultTimerY = 50;
                int timerY = defaultTimerY;
                int minYAllowed = (int) Math.ceil(minVisibleY + margin);
                if (timerY < minYAllowed) timerY = minYAllowed;

                // Si el missionTracker esta activo, calcular su rect y evitar overlap
                if (missionTracker != null) {
                    int mtX = 10;
                    int mtY = 40;
                    int mtW = 300;
                    int mtH = 110;
                    int tbW = 150;
                    int tbH = 30;
                    int tbX = VIRTUAL_WIDTH - 180;
                    int tbY = timerY;
                    // Si se solapan, mover la barra por debajo del tracker
                    if (!(tbX + tbW < mtX || tbX > mtX + mtW || tbY + tbH < mtY || tbY > mtY + mtH)) {
                        timerY = mtY + mtH + 8; // pequeño margen
                    }
                }

                timerBar.setPosition(VIRTUAL_WIDTH - 180, timerY);
                timerBar.draw(g2d);
            }

            // Instrucciones de mision (centradas en el area visible) - ajustar si se recortan
            if (missionInstructions != null && missionInstructions.isActive()) {
                int minYAllowed = (int) Math.ceil(minVisibleY + margin);
                int centerY = VIRTUAL_HEIGHT / 2;
                int shiftDown = 0;
                if (centerY < minYAllowed) {
                    shiftDown = minYAllowed - centerY;
                }
                if (shiftDown != 0) g2d.translate(0, shiftDown);
                missionInstructions.draw(g2d);
                if (shiftDown != 0) g2d.translate(0, -shiftDown);
            }

            // Dialogo NPC (parte inferior del area visible). Si en fill, subirlo si
            // quedaria cortado.
            if (dialogoActivo && npcDialogando != null && npcDialogando.getdialogos() != null && 
                !npcDialogando.getdialogos().isEmpty() && lineaDialogo < npcDialogando.getdialogos().size()) {
                int defaultDialogBottomY = VIRTUAL_HEIGHT - 40; // dialog bottom
                int shiftUp = 0;
                int maxBottomAllowed = (int) Math.floor(maxVisibleY - margin);
                if (defaultDialogBottomY > maxBottomAllowed) {
                    shiftUp = defaultDialogBottomY - maxBottomAllowed;
                }
                int virtualHeightForDialog = VIRTUAL_HEIGHT - shiftUp; // pasar menor para subir
                Dialoguemanager.dibujarCartel(g2d, npcDialogando.getdialogos().get(lineaDialogo), VIRTUAL_WIDTH, virtualHeightForDialog);
            }

            // MissionTracker: esquina superior izquierda del area visible. Si en fill,
            // desplazar hacia abajo si la parte superior esta recortada.
            if (missionTracker != null) {
                int minYAllowed = (int) Math.ceil(minVisibleY + margin);
                int shiftDown = Math.max(0, minYAllowed - 10); // tracker dibuja en y=10
                if (shiftDown != 0) g2d.translate(0, shiftDown);
                // En modo fill, mover ligeramente el MissionTracker hacia la izquierda
                // para quedar casi pegado al borde 
                int shiftLeft = 14; // desplazar mas a la izquierda en modo fill
                if (shiftLeft != 0) g2d.translate(-shiftLeft, 0);
                missionTracker.draw((java.awt.Graphics2D) g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT, drinkMission);
                if (shiftLeft != 0) g2d.translate(shiftLeft, 0);
                if (shiftDown != 0) g2d.translate(0, -shiftDown);
            }

            // Restaurar la transform (antes del scale aplicado a UI)
            g2d.setTransform(uiBase);
            // Deshacer la traducción que cancelaba la camara
            g2d.translate(-camera.getXOffset(), -camera.getYOffset());
        }

        // Restaurar la transformación original
        g2d.setTransform(originalTransform);
        
        // Dibujar UI de Mission2
        if (dodgeMission != null && dodgeMission.isMissionActive()) {
            // Si esta en cuenta regresiva, mostrar contador grande
            if (dodgeMission.isCountdownActive()) {
                int countdown = dodgeMission.getRemainingCountdown();
                g2d.setColor(Color.WHITE);
                g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 80));
                String countText = countdown > 0 ? String.valueOf(countdown) : "¡YA!";
                int textWidth = g2d.getFontMetrics().stringWidth(countText);
                g2d.drawString(countText, VIRTUAL_WIDTH / 2 - textWidth / 2, VIRTUAL_HEIGHT / 2);
                g2d.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12)); // Restaurar fuente normal
            } else {
                // Dibujar timebar para Mission2
                long remainingTime = dodgeMission.getRemainingTime();
                long timeLimit = dodgeMission.getTimeLimit();
                double progress = (double) remainingTime / timeLimit;
                
                int barWidth = 200;
                int barHeight = 20;
                int barX = VIRTUAL_WIDTH / 2 - barWidth / 2;
                int barY = 10;
                
                // Dibujar borde
                g2d.setColor(Color.WHITE);
                g2d.drawRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2);
                
                // Dibujar barra de progreso
                int fillWidth = (int) (barWidth * progress);
                if (progress > 0.5) {
                    g2d.setColor(Color.GREEN);
                } else if (progress > 0.25) {
                    g2d.setColor(Color.YELLOW);
                } else {
                    g2d.setColor(Color.RED);
                }
                g2d.fillRect(barX, barY, fillWidth, barHeight);
                
                // Dibujar tiempo restante
                g2d.setColor(Color.WHITE);
                int seconds = (int) (remainingTime / 1000);
                String timeText = String.format("%02d:%02d", seconds / 60, seconds % 60);
                int textWidth = g2d.getFontMetrics().stringWidth(timeText);
                g2d.drawString(timeText, VIRTUAL_WIDTH / 2 - textWidth / 2, barY + barHeight + 15);
                
                // Informacion de mision
                g2d.drawString("¡ESQUIVA EL POGO!", VIRTUAL_WIDTH / 2 - 80, barY + barHeight + 30);
                g2d.drawString("Vidas: " + dodgeMission.getPlayerLives(), 20, 50);
                g2d.drawString("Enemigos: " + dodgeMission.getActiveEnemiesCount(), 20, 70);
            }
        }
        
        // Dibujar UI de Mission4 (proteger al Hacha)
        if (protectMission != null && protectMission.isMissionActive()) {
            // Si esta en cuenta regresiva, mostrar contador grande
            if (protectMission.isCountdownActive()) {
                int countdown = protectMission.getRemainingCountdown();
                g2d.setColor(Color.WHITE);
                g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 80));
                String countText = countdown > 0 ? String.valueOf(countdown) : "¡PELEA!";
                int textWidth = g2d.getFontMetrics().stringWidth(countText);
                g2d.drawString(countText, VIRTUAL_WIDTH / 2 - textWidth / 2, VIRTUAL_HEIGHT / 2);
                g2d.setFont(new java.awt.Font("Arial", java.awt.Font.PLAIN, 12)); // Restaurar fuente normal
            } else {
                // Dibujar timebar para Mission4
                long remainingTime = protectMission.getRemainingTime();
                long timeLimit = protectMission.getTimeLimit();
                double progress = (double) remainingTime / timeLimit;
                
                int barWidth = 200;
                int barHeight = 20;
                int barX = VIRTUAL_WIDTH / 2 - barWidth / 2;
                int barY = 10;
                
                // Dibujar borde
                g2d.setColor(Color.WHITE);
                g2d.drawRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2);
                
                // Dibujar barra de progreso
                int fillWidth = (int) (barWidth * progress);
                if (progress > 0.5) {
                    g2d.setColor(Color.GREEN);
                } else if (progress > 0.25) {
                    g2d.setColor(Color.YELLOW);
                } else {
                    g2d.setColor(Color.RED);
                }
                g2d.fillRect(barX, barY, fillWidth, barHeight);
                
                // Dibujar tiempo restante
                g2d.setColor(Color.WHITE);
                int seconds = (int) (remainingTime / 1000);
                String timeText = String.format("%02d:%02d", seconds / 60, seconds % 60);
                int textWidth = g2d.getFontMetrics().stringWidth(timeText);
                g2d.drawString(timeText, VIRTUAL_WIDTH / 2 - textWidth / 2, barY + barHeight + 15);
                
                // Informacion de mision
                g2d.drawString("¡PROTEGE AL HACHA!", VIRTUAL_WIDTH / 2 - 80, barY + barHeight + 30);
                g2d.drawString("JP restantes: " + protectMission.getJpEnemies().size(), 20, 50);
                g2d.drawString("Hacha: " + protectMission.getHachaVidas() + "/" + protectMission.getHachaVidasMax(), 20, 70);
                g2d.setColor(Color.YELLOW);
                g2d.drawString("¡Dispara a todos los JP para detenerlos!", VIRTUAL_WIDTH / 2 - 120, barY + barHeight + 45);
            }
        }
        
        // Dibujar UI de Mission5 (batalla de baile)
        if (danceMission != null && danceMission.isMissionActive()) {
            danceMission.drawUI(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        }
        
        if (useContainScaling) {
            // TimerBar as HUD (parte superior derecha con margen de seguridad)
            if (timerBar != null && timerBar.isActive()) {
                timerBar.setPosition(VIRTUAL_WIDTH - 180, 50);
                timerBar.draw(g2d);
            }

            // NPC dialog as HUD (bottom)
            if (dialogoActivo && npcDialogando != null) {
                Dialoguemanager.dibujarCartel(g2d, npcDialogando.getdialogos().get(lineaDialogo), VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
            }

            // Dibujar tracker de misiones (esquina superior izquierda)
            // OCULTAR durante las misiones del Colo y Mauro
            boolean shootingActive = (shootingMission != null && shootingMission.isShootingMissionActive());
            boolean dodgeActive = (dodgeMission != null && dodgeMission.isMissionActive());
            boolean hideTracker = shootingActive || dodgeActive;
            
            // Debug: imprimir estado
            if (hideTracker) {
                System.out.println("[DEBUG] Ocultando tracker - Shooting: " + shootingActive + ", Dodge: " + dodgeActive);
            }
            
            if (missionTracker != null && !hideTracker) {
                int shiftLeftContain = 14; // desplazar tambien en letterbox
                if (shiftLeftContain != 0) g2d.translate(-shiftLeftContain, 0);
                missionTracker.draw(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT, drinkMission);
                if (shiftLeftContain != 0) g2d.translate(shiftLeftContain, 0);
            }
        }
        
        // Dibujar mensaje temporal si esta activo
        if (temporaryMessage != null && temporaryMessage.isActive()) {
            temporaryMessage.draw(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        }
        
        // Dibujar indicador de dificultad en esquina superior derecha
        drawDifficultyIndicator(g2d);
        
        // MissionInstructions SIEMPRE al final para que aparezcan en primer plano
        if (missionInstructions != null && missionInstructions.isActive()) {
            missionInstructions.draw(g2d);
        }
        
    // Dialogo de nombre si esta activo (siempre encima de todo)
        if (nameInputDialog != null && nameInputDialog.isActive()) {
            nameInputDialog.draw(g2d, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        }
        
    // Dibujar superposicion de transicion de habitacion 
    // Restaurar la transformacion a la original sin la camara
        if (roomTransitionActive) {
            g2d.setTransform(originalTransform);
            
            long now = System.currentTimeMillis();
            float p = Math.min(1.0f, (now - roomTransitionStart) / (float) roomTransitionDuration);
            int alpha = (int) (180 * p);
            g2d.setColor(new Color(0, 0, 0, alpha));
            g2d.fillRect(0, 0, VIRTUAL_WIDTH, VIRTUAL_HEIGHT);

            String destName = "";
            try {
                java.util.List<entities.RoomToken> tokens = roomManager.getCurrentRoom().getTokens();
                for (entities.RoomToken t : tokens) {
                    if (t.getTargetRoomId() == pendingRoomId) { destName = t.getLabel(); break; }
                }
            } catch (Exception ex) { /* ignore */ }

            String text = "Entrando a " + (destName.isEmpty() ? "otra habitación" : destName);
            UIStyle.drawCenteredText(g2d, text, VIRTUAL_WIDTH / 2, VIRTUAL_HEIGHT / 2, UIStyle.FONT_TITLE_LARGE.deriveFont(20f), UIStyle.COLOR_TEXT_WHITE);
        }
        
        g2d.dispose();
    }
    
    public int obtaltura() {
    	return getHeight();
    }
    
    public int obtancho() {
    	return getWidth();
    }
    


    public void cambiarhab(String string) {
        if(string.equals("Mision 1")) {
            // Mueve al jugador al inicio de la mision
            player.posX = 400;
            player.posY = 150;
        } else if(string.equals("Inicio")) {
            player.posX = 400;
            player.posY = 300;
        }
    }

    public void reemplazarNPC(String string) {
        if(string.equals("Mision 1")) {
            // En lugar de limpiar y recrear los NPCs, los ocultamos/mostramos según sea necesario
            for (NPC npc : npcs) {
                // Solo mostramos el NPC 2 y 3 (si existe) en la Mision 1
                if (npc.getid() == 2 || npc.getid() == 3) {
                    npc.setVisible(true);
                } else {
                    npc.setVisible(false);
                }
            }
            
            // Si no existe el NPC 2 o 3, los creamos
            boolean hasNPC2 = false;
            boolean hasNPC3 = false;
            
            for (NPC npc : npcs) {
                if (npc.getid() == 2) hasNPC2 = true;
                if (npc.getid() == 3) hasNPC3 = true;
            }
            
            if (!hasNPC2 && npcDialogos.size() > 1) {
                npcs.add(new NPC(300, 300, 2, npcDialogos.get(1)));
            }
            
            if (!hasNPC3 && npcDialogos.size() > 2) {
                npcs.add(new NPC(500, 200, 3, npcDialogos.get(2)));
            }
        } else if (string.equals("Inicio")) {
            // En el inicio, mostramos todos los NPCs
            for (NPC npc : npcs) {
                npc.setVisible(true);
            }
        }
    }

    // Reinicia los NPCs (implementar lógica según sea necesario)
    public void reiniciarNPCs() {
        // Por ahora, solo reiniciamos la lista
        if (npcs != null) {
            npcs.clear();
        }
    }

    public Player getPlayer() {
        return player;
    }

    public Camera getCamera() {
        return camera;
    }
    
    public ui.MissionTracker getMissionTracker() {
        return missionTracker;
    }
    
    public utils.ScoreCalculator getScoreCalculator() {
        return scoreCalculator;
    }

    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    // TimerBar control helper
    // Getters and setters for mission fields
    public boolean isMisionActiva() { return false; }
    public void setMisionActiva(boolean activa) { }

    public boolean isMisionCompletada() { return false; }
    public void setMisionCompletada(boolean completada) { }

    public int getTirosEnObjetivo() { return 0; }
    public void setTirosEnObjetivo(int tiros) { }

    // Metodo para reiniciar el juego
    public void ocultarTodosNPCs() {
        // Ocultar todos los NPCs
        for (NPC npc : npcs) {
            npc.setVisible(false);
        }
    }

    public void resetGame() {
        player.resetPosition();
        bullets.clear();
        try {
            npcDialogos = Dialoguemanager.cargarDialogos();
            
            // En lugar de limpiar y recrear los NPCs, actualizamos los existentes
            if (npcs.isEmpty()) {
                // Solo creamos nuevos NPCs si no existen
                npcs.add(new NPC(200, 200, 1, npcDialogos.size() > 0 ? npcDialogos.get(0) : new ArrayList<>()));
                npcs.add(new NPC(600, 400, 2, npcDialogos.size() > 1 ? npcDialogos.get(1) : new ArrayList<>()));
                npcs.add(new NPC(300, 150, 3, npcDialogos.size() > 2 ? npcDialogos.get(2) : new ArrayList<>()));
                npcs.add(new NPC(100, 100, 4, npcDialogos.size() > 3 ? npcDialogos.get(3) : new ArrayList<>()));
                npcs.add(new NPC(580, 180, 5, npcDialogos.size() > 4 ? npcDialogos.get(4) : new ArrayList<>()));
            } else {
                // Actualizamos los dialogos de los NPCs existentes: asignar desde npcDialogos al NPC
                for (NPC npc : npcs) {
                    int idx = npc.getid() - 1;
                    if (idx >= 0 && idx < npcDialogos.size()) {
                        npc.setDialogos(npcDialogos.get(idx));
                    } else {
                        // Si no hay dialogo definido para este NPC, asignar lista vacia
                        npc.setDialogos(new ArrayList<>());
                    }
                }
            }
            
            // Mostrar todos los NPCs
            for (NPC npc : npcs) {
                npc.setVisible(true);
            }
            
        } catch (java.io.IOException e) {
            e.printStackTrace();
            npcDialogos = new ArrayList<>();
        }
        
        // Reset missions
        shootingMission = null;
        dodgeMission = null;
        protectMission = null;
        // NO resetear drinkMission
        // Reset TimerBar con tiempo ajustado por dificultad (20 segundos base)
        int baseTimerSeconds = 20;
    int adjustedTimerSeconds = (int) (baseTimerSeconds * DifficultyManager.getDificultad().getMultiplicadorTiempo());
        timerBar = new ui.TimerBar(VIRTUAL_WIDTH / 2 - 100, 20, 200, 30, adjustedTimerSeconds);

        dialogoActivo = false;
        npcDialogando = null;
        lineaDialogo = 0;
        needsReset = false;
        
        gameState = Gamestate.PLAYING;
        repaint();
    }
    
    /**
     * Obtiene la lista de NPCs actuales
     */
    public List<NPC> getNPCs() {
        return npcs;
    }
    
    /**
     * Obtiene el RoomManager
     */
    public RoomManager getRoomManager() {
        return roomManager;
    }

    private void updateBackgroundMusicState() {
        boolean anyMissionActive = (shootingMission != null && shootingMission.isShootingMissionActive())
                || (dodgeMission != null && dodgeMission.isMissionActive())
                || (protectMission != null && protectMission.isMissionActive());

        if (gameState == Gamestate.PLAYING) {
            if (!anyMissionActive) {
                BackgroundMusic.resume();
            } else {
                BackgroundMusic.pause();
            }
        } else {
            BackgroundMusic.pause();
        }
    }

    private void handleStateChange(Gamestate from, Gamestate to) {
        System.out.println("Cambio de estado: " + from + " -> " + to);
        
        // Si entra a GAME_OVER, mostrar dialogo de nombre
        if (to == Gamestate.GAME_OVER) {
            System.out.println("Iniciando proceso de Game Over");
            showNameInputForGameOver();
        }
        
        if (to == Gamestate.PAUSE) {
            if (shootingMission != null && shootingMission.isShootingMissionActive()) {
                shootingMission.pauseMusic();
                shootingMission.onPause();
            }
            if (dodgeMission != null && dodgeMission.isMissionActive()) {
                dodgeMission.pauseMusic();
                dodgeMission.onPause();
            }
            if (protectMission != null && protectMission.isMissionActive()) {
                protectMission.pauseMusic();
                protectMission.onPause();
            }
            if (drinkMission != null && drinkMission.isMissionActive()) {
                drinkMission.onPause();
            }
        }

        if (from == Gamestate.PAUSE && to == Gamestate.PLAYING) {
            if (shootingMission != null && shootingMission.isShootingMissionActive()) {
                shootingMission.resumeMusic();
                shootingMission.onResume();
            }
            if (dodgeMission != null && dodgeMission.isMissionActive()) {
                dodgeMission.resumeMusic();
                dodgeMission.onResume();
            }
            if (protectMission != null && protectMission.isMissionActive()) {
                protectMission.resumeMusic();
                protectMission.onResume();
            }
            if (drinkMission != null && drinkMission.isMissionActive()) {
                drinkMission.onResume();
            }
        }
    }
    
    // Metodo para mostrar dialogo de nombre cuando completa el juego
    public void showNameInputForCompletion() {
        scoreCalculator.finalizeGame();
        nameInputDialog.show(
            "¡FELICIDADES! Completaste todas las misiones",
            () -> {
                saveScoreAndShowRanking();
            }
        );
    }
    
    // Metodo para mostrar dialogo de nombre en Game Over
    public void showNameInputForGameOver() {
        System.out.println("Mostrando diálogo de nombre para Game Over");
        scoreCalculator.finalizeGame();
        nameInputDialog.show(
            "Game Over - " + scoreCalculator.getFailures() + " fallos",
            () -> {
                System.out.println("Nombre ingresado, procediendo a guardar puntuación");
                saveScoreAndShowRanking();
            }
        );
    }
    
    // Metodo para mostrar pantalla de victoria
    public void showVictoryScreen() {
        System.out.println("¡Victoria! Mostrando pantalla de victoria");
        scoreCalculator.finalizeGame();
        
        // Pedir nombre del jugador
        nameInputDialog.show(
            "¡FELICIDADES! Completaste todas las misiones",
            () -> {
                // Una vez ingresado el nombre, configurar y mostrar la pantalla de victoria
                String playerName = nameInputDialog.getPlayerName().trim();
                if (playerName.isEmpty()) {
                    playerName = "Anónimo";
                }
                
                int finalScore = scoreCalculator.calculateScore();
                long completionTime = scoreCalculator.getTotalGameTime();
                int missionsCompleted = scoreCalculator.getMissionsCompleted();
                
                // Guardar en el ranking
                utils.RankingManager.addScore(playerName, finalScore, missionsCompleted);
                
                // Configurar la pantalla de victoria con los datos
                victoryScreen.setGameData(finalScore, playerName, completionTime, missionsCompleted);
                
                // Cambiar al estado de victoria
                gameState = Gamestate.VICTORIA;
                repaint();
            }
        );
    }
    
    // Guardar puntuacion y mostrar ranking
    private void saveScoreAndShowRanking() {
        String playerName = nameInputDialog.getPlayerName().trim();
        if (playerName.isEmpty()) {
            playerName = "Anónimo";
        }
        
        int finalScore = scoreCalculator.calculateScore();
        int missionsCompleted = scoreCalculator.getMissionsCompleted();
        
        // Guardar en el ranking
        boolean inTop5 = utils.RankingManager.addScore(playerName, finalScore, missionsCompleted);
        
        // Mostrar el desglose en pantalla
        String scoreBreakdown = scoreCalculator.getScoreBreakdown();
        
        if (gameState == Gamestate.GAME_OVER) {
            gameOverScreen.show(scoreBreakdown);
            if (inTop5) {
                temporaryMessage.show("¡Estás en el TOP 5!", 3000); // mostrar por 3 segundos
            }
        } else {
            // Si no es game over, mostrar pantalla de ranking directamente
            gameState = Gamestate.RANKING;
        }
    }

    /**
     * Cambia la resolucion de la ventana del juego
     */
    public void changeResolution(int width, int height) {
    javax.swing.JFrame window = core.Game.getVentana();
        if (window != null) {
            // Usar SwingUtilities para ejecutar en el hilo de eventos de Swing
            javax.swing.SwingUtilities.invokeLater(() -> {
                try {
                    // Salir del modo pantalla completa si este activo
                    java.awt.GraphicsEnvironment ge = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment();
                    java.awt.GraphicsDevice gd = ge.getDefaultScreenDevice();
                    if (gd.getFullScreenWindow() == window) {
                        gd.setFullScreenWindow(null);
                    }
                    
                    // Hacer la ventana invisible temporalmente
                    window.setVisible(false);
                    
                    // Eliminar decoracion (sin borde)
                    window.dispose();
                    window.setUndecorated(false); // Con decoraciones para poder mover la ventana
                    
                    // Cambiar el tamaño de la ventana
                    window.setSize(width, height);
                    window.setPreferredSize(new java.awt.Dimension(width, height));
                    
                    // Centrar ventana
                    window.setLocationRelativeTo(null);
                    
                    // Hacer la ventana visible nuevamente
                    window.setVisible(true);
                    window.pack();
                    
                    // Asegurar que el panel tenga el foco
                    requestFocusInWindow();
                    
                    System.out.println("Resolución cambiada a: " + width + "x" + height);
                } catch (Exception e) {
                    System.err.println("Error al cambiar resolución: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }
    
    public void restartToMenu() {
    // Primero detener TODA la musica (misiones y fondo)
        try {
            music.BackgroundMusic.stop();
        } catch (Exception ignored) {}
        
    // Detener musica de misiones sin reanudar musica de fondo
        try {
            if (shootingMission != null) shootingMission.stopMusicOnly();
        } catch (Exception ignored) {}
        try {
            if (dodgeMission != null) dodgeMission.stopMusicOnly();
        } catch (Exception ignored) {}
        try {
            if (protectMission != null) protectMission.stopMusicOnly();
        } catch (Exception ignored) {}
        try {
            if (danceMission != null) danceMission.stopMusicOnly();
        } catch (Exception ignored) {}
        
        // Limpiar misiones
        shootingMission = null;
        dodgeMission = null;
        drinkMission = null;
        protectMission = null;
        danceMission = null;
        
        resetGame();
        
        // Reiniciar el sistema de habitaciones
        try {
            if (roomManager != null) {
                roomManager = new RoomManager(npcDialogos);
                npcs = roomManager.getCurrentRoomNPCs();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Reiniciar el tracker de misiones
        if (missionTracker != null) {
            missionTracker = new ui.MissionTracker();
        }
        
        // Reiniciar mensajes temporales
        if (temporaryMessage != null) {
            temporaryMessage = new ui.TemporaryMessage();
        }
        
        // Reiniciar instrucciones de mision
        if (missionInstructions != null) {
            missionInstructions = new ui.MissionInstructions(VIRTUAL_WIDTH, VIRTUAL_HEIGHT);
        }
        waitingForMissionStart = false;
        pendingMissionStart = null;
        
        // Reiniciar calculadora de puntuacion
        if (scoreCalculator != null) {
            scoreCalculator.reset();
        }

        try {
            int vol = music.BackgroundMusic.getCurrentVolume();
            music.BackgroundMusic.stop();
            music.BackgroundMusic.init();
            music.BackgroundMusic.setVolumeLevel(vol);
            music.BackgroundMusic.playLoop();
        } catch (Exception ignored) {}

        gameState = Gamestate.MENU;
        prevGameState = Gamestate.MENU;
        repaint();
    }
    
    /**
     * Dibuja el indicador de dificultad en la esquina superior derecha
     */
    private void drawDifficultyIndicator(Graphics2D g2d) {
    DifficultyManager.Difficulty diff = DifficultyManager.getDificultad();
        String diffText = "MODO: " + diff.getNombre();
        
        // Configurar fuente y obtener métricas
        g2d.setFont(UIStyle.FONT_SMALL);
        java.awt.FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(diffText);
        int textHeight = fm.getHeight();
        
        // Posicion en esquina superior derecha
        int padding = 8;
        int boxWidth = textWidth + padding * 2;
        int boxHeight = textHeight + padding;
        int boxX = VIRTUAL_WIDTH - boxWidth - 10;
        int boxY = 10;
        
        // Color segun dificultad
        Color diffColor;
        switch (diff) {
            case FACIL:
                diffColor = new Color(100, 200, 100); // Verde
                break;
            case NORMAL:
                diffColor = new Color(100, 150, 255); // Azul
                break;
            case DIFICIL:
                diffColor = new Color(255, 150, 50); // Naranja
                break;
            case EXTREMO:
                diffColor = new Color(255, 50, 50); // Rojo
                break;
            default:
                diffColor = Color.WHITE;
        }
        
        // Dibujar fondo semi-transparente
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 8, 8);
        
        // Dibujar borde con color de dificultad
        g2d.setColor(diffColor);
        g2d.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 8, 8);
        g2d.drawRoundRect(boxX + 1, boxY + 1, boxWidth - 2, boxHeight - 2, 7, 7);
        
        // Dibujar texto
        g2d.setColor(Color.WHITE);
        g2d.drawString(diffText, boxX + padding, boxY + padding + fm.getAscent());
        
        // Mostrar multiplicador de puntos
        String bonusText = "x" + String.format("%.1f", diff.getBonusPuntos());
        g2d.setFont(UIStyle.FONT_TEXT2);
        fm = g2d.getFontMetrics();
        int bonusWidth = fm.stringWidth(bonusText);
        g2d.setColor(diffColor);
        g2d.drawString(bonusText, boxX + boxWidth - bonusWidth - padding, boxY + boxHeight + fm.getHeight() + 2);
    }
    
    /**
     * Dibuja un distintivo visual sobre el NPC que tiene la mision actual
     */
    private void drawMissionIndicator(Graphics2D g2d, NPC npc) {
        // Obtener la posición del NPC
        int npcX = (int) npc.getPosX();
        int npcY = (int) npc.getPosY();
        
        // Configurar antialiasing para suavizar las líneas
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Calcular posicion del indicador (encima del NPC)
        int indicatorSize = 24;
        int centerX = npcX + 16; // Centro del NPC (asumiendo que el NPC es de 32x32)
        int centerY = npcY - 30; // Encima del NPC
        
        // Crear efecto de parpadeo suave y mas visible
        long time = System.currentTimeMillis();
        float pulse = (float) (0.8 + 0.2 * Math.sin(time / 200.0)); // Parpadeo mas sutil entre 0.8 y 1.0
        
        // Dibujar sombra del circulo para mayor visibilidad
        Color shadowColor = new Color(0, 0, 0, (int)(100 * pulse));
        g2d.setColor(shadowColor);
        g2d.fillOval(centerX - indicatorSize/2 + 2, centerY - indicatorSize/2 + 2, indicatorSize, indicatorSize);
        
        // Dibujar circulo de fondo dorado brillante
        Color goldColor = new Color(255, 215, 0, (int)(220 * pulse));
        g2d.setColor(goldColor);
        g2d.fillOval(centerX - indicatorSize/2, centerY - indicatorSize/2, indicatorSize, indicatorSize);
        
        // Dibujar borde mas brillante y grueso
        Color brightGold = new Color(255, 255, 150, (int)(255 * pulse));
        g2d.setColor(brightGold);
        g2d.setStroke(new java.awt.BasicStroke(3.0f));
        g2d.drawOval(centerX - indicatorSize/2, centerY - indicatorSize/2, indicatorSize, indicatorSize);
        
        // Dibujar estrella dentro del circulo (mas grande)
        drawStar(g2d, centerX, centerY, 8, brightGold);
        
        // Dibujar texto "MISION" debajo del círculo con sombra
        g2d.setFont(new Font("Arial", Font.BOLD, 11));
        
        // Sombra del texto
        g2d.setColor(new Color(0, 0, 0, (int)(150 * pulse)));
        String text = "MISION";
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        g2d.drawString(text, centerX - textWidth/2 + 1, centerY + indicatorSize/2 + 16);
        
        // Texto principal
        g2d.setColor(new Color(255, 255, 255, (int)(255 * pulse)));
        g2d.drawString(text, centerX - textWidth/2, centerY + indicatorSize/2 + 15);
        
        // Restaurar stroke original
        g2d.setStroke(new java.awt.BasicStroke(1.0f));
    }
    
    /**
     * Dibuja una estrella de 5 puntas
     */
    private void drawStar(Graphics2D g2d, int centerX, int centerY, int radius, Color color) {
        g2d.setColor(color);
        
        // Coordenadas para una estrella de 5 puntas
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];
        
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI * i / 5.0;
            int r = (i % 2 == 0) ? radius : radius / 2; // Alternar entre radio exterior e interior
            xPoints[i] = centerX + (int)(r * Math.cos(angle - Math.PI/2));
            yPoints[i] = centerY + (int)(r * Math.sin(angle - Math.PI/2));
        }
        
        g2d.fillPolygon(xPoints, yPoints, 10);
    }
}