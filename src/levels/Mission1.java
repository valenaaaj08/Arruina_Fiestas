package levels;

import entities.Player;
import core.Gamepanel;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class Mission1 extends Mission {
    private Gamepanel game;
    private int hitboxX = 610; 
    private int hitboxY = 80;  
    private int hitboxWidth = 200; 
    private int hitboxHeight = 150;
    private int hitboxSize = 200; 
    private int baseRequiredHits = 10;
    private int requiredHits = 10; 
    private int currentHits = 0;
    private boolean shootingMissionActive = false;
    
    private BufferedImage coloImage;

    public Mission1(Gamepanel game) {
        this.game = game;
        
    core.DifficultyManager.Difficulty diff = core.DifficultyManager.getDificultad();
        switch (diff) {
            case FACIL:
                requiredHits = baseRequiredHits;
                break;
            case NORMAL:
                requiredHits = baseRequiredHits + 2;
                break;
            case DIFICIL:
                requiredHits = baseRequiredHits + 4;
                break;
            case EXTREMO:
                requiredHits = baseRequiredHits + 6;
                break;
        }
        
        try {
            coloImage = ImageIO.read(new File("imagenes/colo.png"));
            System.out.println("[Mission1] Imagen de colo cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission1] Error al cargar la imagen de colo: " + e.getMessage());
            coloImage = null;
        }
    }

    @Override
    public void empezar(Player player) {
        System.out.println("[Mission1] Empezar Mission 1.");
        super.empezar(player);

        hitboxX = (Gamepanel.VIRTUAL_WIDTH - hitboxWidth) / 2;
        hitboxY = 120;

        player.posX = 0;
        player.posY = Gamepanel.VIRTUAL_HEIGHT - 150;
        player.setModoMision(true);

        game.getCamera().setFixed(true);
        game.getCamera().setPosition(0, 0);

        game.setMisionActiva(true);
        game.setMisionCompletada(false);
        game.setTirosEnObjetivo(0);
        
        game.ocultarTodosNPCs();
        
        completed = false;
        currentHits = 0;
        shootingMissionActive = true;
    }

    @Override
    public void terminado(Player player) {
        completed = true;
        game.setMisionActiva(false);
        game.setMisionCompletada(true);
        shootingMissionActive = false;
        
        player.setModoMision(false);
        
        game.getCamera().setFixed(false);
        
        
        game.getMissionTracker().completeMission(6, game.getNPCs());
        game.getScoreCalculator().missionCompleted();
        
        
        game.resetGame();
        super.terminado(player);
    }
    
    @Override
    public void fallar(Player player) {
        shootingMissionActive = false;
        game.setMisionActiva(false);
        
        player.setModoMision(false);
        
        game.getCamera().setFixed(false);
        
        
        game.getMissionTracker().failMission(2);
        game.getScoreCalculator().missionFailed();
        
        
        if (game.getMissionTracker().isGameOver()) {
            game.gameState = core.Gamestate.GAME_OVER;
        } else {
            
            game.resetGame();
        }
        
        super.fallar(player);
    }
    
    public boolean isShootingMissionActive() { return shootingMissionActive; }
    public int getHitboxX() { return hitboxX; }
    public int getHitboxY() { return hitboxY; }
    public int getHitboxSize() { return hitboxSize; }
    public int getHitboxWidth() { return hitboxWidth; }
    public int getHitboxHeight() { return hitboxHeight; }
    public int getRequiredHits() { return requiredHits; }
    public int getCurrentHits() { return currentHits; }
    public void incrementHits() { currentHits++; }
    public BufferedImage getColoImage() { return coloImage; }
}