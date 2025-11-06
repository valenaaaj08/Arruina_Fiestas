package levels;

import entities.Player;
import entities.Enemy;
import core.Gamepanel;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class Mission2 extends Mission {
    private Gamepanel game;
    private List<Enemy> enemies;
    private int playerLives = 3;
    private boolean missionActive = false;
    private Random random;
    
    private BufferedImage violetaImage;
    
    private BufferedImage npc1Image;
    private BufferedImage npc2Image;
    private BufferedImage npc3Image;
    private BufferedImage npc4Image;
    
    private int areaX = 150;
    private int areaY = 50; 
    private int areaWidth = 500;
    private int areaHeight = 400;
    
    private boolean countdownActive = true;
    private long countdownStartTime = 0;
    private int countdownSeconds = 3;
    
    private long startTime = 0;
    private long timeLimit = 10000; 
    private boolean timeUp = false;

    public Mission2(Gamepanel game) {
        this.game = game;
        this.enemies = new ArrayList<>();
        this.random = new Random();
        
    core.DifficultyManager.Difficulty diff = core.DifficultyManager.getDificultad();
        switch (diff) {
            case FACIL:
                this.timeLimit = 5000;
                break;
            case NORMAL:
                this.timeLimit = 10000;
                break;
            case DIFICIL:
                this.timeLimit = 15000;
                break;
            case EXTREMO:
                this.timeLimit = 20000;
                break;
        }
        
        try {
            violetaImage = ImageIO.read(new File("imagenes/pogoBoss.png"));
            System.out.println("[Mission2] Imagen de Violeta cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission2] Error al cargar la imagen de Violeta: " + e.getMessage());
            violetaImage = null;
        }
        
        
        try {
            npc1Image = ImageIO.read(new File("imagenes/npc1.png"));
            System.out.println("[Mission2] Imagen de NPC1 cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission2] Error al cargar la imagen de NPC1: " + e.getMessage());
            npc1Image = null;
        }
        
        try {
            npc2Image = ImageIO.read(new File("imagenes/npc2.png"));
            System.out.println("[Mission2] Imagen de NPC2 cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission2] Error al cargar la imagen de NPC2: " + e.getMessage());
            npc2Image = null;
        }
        
        try {
            npc3Image = ImageIO.read(new File("imagenes/npc3.png"));
            System.out.println("[Mission2] Imagen de NPC3 cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission2] Error al cargar la imagen de NPC3: " + e.getMessage());
            npc3Image = null;
        }
        
        try {
            npc4Image = ImageIO.read(new File("imagenes/npc4.png"));
            System.out.println("[Mission2] Imagen de NPC4 cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission2] Error al cargar la imagen de NPC4: " + e.getMessage());
            npc4Image = null;
        }
    }

    @Override
    public void empezar(Player player) {
    	
    	System.out.println("[Mission2] Empezar Mission 2."); 
        super.empezar(player);

        player.posX = areaX + areaWidth / 2 - 20;
        player.posY = areaY + areaHeight / 2 - 20;
        player.setModoMision(false);
        
        game.getCamera().setFixed(true);
        game.getCamera().setPosition(0, 0);
        
        missionActive = true;
        completed = false;
        playerLives = 3;
        enemies.clear();
        timeUp = false;
        
        countdownActive = true;
        countdownStartTime = System.currentTimeMillis();
        
        spawnEnemies();
        
        game.ocultarTodosNPCs();
        game.setMisionActiva(true);
        game.setMisionCompletada(false);
    }
    
    private void spawnEnemies() {
        BufferedImage[] npcImages = {npc1Image, npc2Image, npc3Image, npc4Image};
        
        for (int i = 0; i < 4; i++) {
            int x = areaX + random.nextInt(areaWidth - 40);
            int y = areaY + random.nextInt(areaHeight - 40);
            int size = 35;
            
            double baseSpeedX = (random.nextDouble() * 8) - 4;
            double baseSpeedY = (random.nextDouble() * 8) - 4;
            
            if (Math.abs(baseSpeedX) < 2) baseSpeedX = baseSpeedX > 0 ? 2 : -2;
            if (Math.abs(baseSpeedY) < 2) baseSpeedY = baseSpeedY > 0 ? 2 : -2;
            
            double speedX = core.DifficultyManager.calcularVelocidad(baseSpeedX);
            double speedY = core.DifficultyManager.calcularVelocidad(baseSpeedY);
            
            Enemy enemy = new Enemy(x, y, size, size, speedX, speedY, 10, false);
            
            if (npcImages[i] != null) {
                enemy.setImage(npcImages[i]);
            }
            
            enemies.add(enemy);
        }
        
        int bigX = areaX + random.nextInt(areaWidth - 60);
        int bigY = areaY + random.nextInt(areaHeight - 60);
        int bigSize = 60;
        double baseSpeedX = (random.nextDouble() * 8) - 4;
        double baseSpeedY = (random.nextDouble() * 8) - 4;
        
        if (Math.abs(baseSpeedX) < 2.5) baseSpeedX = baseSpeedX > 0 ? 2.5 : -2.5;
        if (Math.abs(baseSpeedY) < 2.5) baseSpeedY = baseSpeedY > 0 ? 2.5 : -2.5;
        
        double speedX = core.DifficultyManager.calcularVelocidad(baseSpeedX);
        double speedY = core.DifficultyManager.calcularVelocidad(baseSpeedY);
        
        Enemy bigEnemy = new Enemy(bigX, bigY, bigSize, bigSize, speedX, speedY, 10, true);
        enemies.add(bigEnemy);
    }

    @Override
    public void terminado(Player player) {
        completed = true;
        missionActive = false;
        enemies.clear();
        
        game.getCamera().setFixed(false);
        
        player.setModoMision(false);
        
        game.setMisionActiva(false);
        game.setMisionCompletada(true);
        
        game.getMissionTracker().completeMission(7, game.getNPCs());
        game.getScoreCalculator().missionCompleted();
        
        game.resetGame();
        super.terminado(player);
    }
    
    @Override
    public void fallar(Player player) {
        completed = false;
        missionActive = false;
        enemies.clear();
        
        game.getCamera().setFixed(false);
        
        player.setModoMision(false);
        
        game.setMisionActiva(false);
        
        game.getMissionTracker().failMission(3);
        game.getScoreCalculator().missionFailed();
        
        if (game.getMissionTracker().isGameOver()) {
            game.gameState = core.Gamestate.GAME_OVER;
        } else {
            game.resetGame();
        }
        
        super.fallar(player);
    }

    public void update(Player player) {
        if (!missionActive) return;

        long currentTime = System.currentTimeMillis();
        
        if (player.posX < areaX) player.posX = areaX;
        if (player.posX + player.width > areaX + areaWidth) player.posX = areaX + areaWidth - player.width;
        if (player.posY < areaY) player.posY = areaY;
        if (player.posY + player.height > areaY + areaHeight) player.posY = areaY + areaHeight - player.height;
        
        if (countdownActive) {
            long elapsed = currentTime - countdownStartTime;
            if (elapsed >= countdownSeconds * 1000) {
                countdownActive = false;
                startTime = currentTime;
            } else {
                return;
            }
        }
        
        if (!timeUp && currentTime - startTime >= timeLimit) {
            timeUp = true;
            System.out.println("[Mission2] ¡Tiempo agotado! Mision completada.");
            terminado(player);
            return;
        }


        for (int i = enemies.size() - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            if (!enemy.isActive()) continue;
            
            enemy.move();

            boolean reboteX = false;
            boolean reboteY = false;
            
            if (enemy.posX < areaX || enemy.posX + enemy.width > areaX + areaWidth) {
                enemy.bounceX();
                reboteX = true;
                
                if (enemy.posX < areaX) enemy.posX = areaX;
                if (enemy.posX + enemy.width > areaX + areaWidth) enemy.posX = areaX + areaWidth - enemy.width;
                
                enemy.speedX += (random.nextDouble() * 2) - 1;
            }
            if (enemy.posY < areaY || enemy.posY + enemy.height > areaY + areaHeight) {
                enemy.bounceY();
                reboteY = true;
                
                if (enemy.posY < areaY) enemy.posY = areaY;
                if (enemy.posY + enemy.height > areaY + areaHeight) enemy.posY = areaY + areaHeight - enemy.height;
                
                enemy.speedY += (random.nextDouble() * 2) - 1;
            }
            
            if (reboteX && reboteY) {
                enemy.speedX = (random.nextDouble() * 14) - 7;
                enemy.speedY = (random.nextDouble() * 14) - 7;

                if (Math.abs(enemy.speedX) < 3) enemy.speedX = enemy.speedX > 0 ? 3 : -3;
                if (Math.abs(enemy.speedY) < 3) enemy.speedY = enemy.speedY > 0 ? 3 : -3;
            }

            if (enemy.collidesWith(player)) {
                int damage = enemy.isBoss() ? 2 : 1;
                playerLives -= damage;
                
                double pushX = (player.posX + player.width / 2) - (enemy.posX + enemy.width / 2);
                double pushY = (player.posY + player.height / 2) - (enemy.posY + enemy.height / 2);
                double length = Math.sqrt(pushX * pushX + pushY * pushY);
                if (length > 0) {
                    player.posX += (pushX / length) * 10;
                    player.posY += (pushY / length) * 10;
                }
                
                if (playerLives <= 0) {
                    fallar(player);
                    return;
                }
            }
        }
        
        checkEnemyCollisions();

        int activeEnemies = 0;
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) activeEnemies++;
        }
        
        if (activeEnemies <= 1 && activeEnemies > 0) {
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                terminado(player);
            }).start();
            missionActive = false;
        } else if (activeEnemies == 0) {
            terminado(player);
        }
    }

    private void checkEnemyCollisions() {
        for (int i = 0; i < enemies.size(); i++) {
            Enemy enemy1 = enemies.get(i);
            if (!enemy1.isActive()) continue;
            
            for (int j = i + 1; j < enemies.size(); j++) {
                Enemy enemy2 = enemies.get(j);
                if (!enemy2.isActive()) continue;
                
                if (enemy1.collidesWithEnemy(enemy2)) {
                    double tempX = enemy1.speedX;
                    double tempY = enemy1.speedY;
                    enemy1.speedX = enemy2.speedX;
                    enemy1.speedY = enemy2.speedY;
                    enemy2.speedX = tempX;
                    enemy2.speedY = tempY;
                    
                    double dx = (enemy2.posX + enemy2.width / 2) - (enemy1.posX + enemy1.width / 2);
                    double dy = (enemy2.posY + enemy2.height / 2) - (enemy1.posY + enemy1.height / 2);
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    if (distance > 0) {
                        dx /= distance;
                        dy /= distance;
                        
                        double pushDistance = 5;
                        enemy1.posX -= dx * pushDistance;
                        enemy1.posY -= dy * pushDistance;
                        enemy2.posX += dx * pushDistance;
                        enemy2.posY += dy * pushDistance;
                    }
                }
            }
        }
    }

    public boolean isMissionActive() {
        return missionActive;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public int getPlayerLives() {
        return playerLives;
    }

    public int getAreaX() {
        return areaX;
    }

    public int getAreaY() {
        return areaY;
    }

    public int getAreaWidth() {
        return areaWidth;
    }

    public int getAreaHeight() {
        return areaHeight;
    }
    
    public int getActiveEnemiesCount() {
        int count = 0;
        for (Enemy enemy : enemies) {
            if (enemy.isActive()) count++;
        }
        return count;
    }
    
    public boolean isCountdownActive() {
        return countdownActive;
    }
    
    public int getRemainingCountdown() {
        if (!countdownActive) return 0;
        long elapsed = System.currentTimeMillis() - countdownStartTime;
        int remaining = countdownSeconds - (int)(elapsed / 1000);
        return Math.max(0, remaining);
    }
    
    public long getRemainingTime() {
        if (countdownActive || timeUp) return 0;
        long elapsed = System.currentTimeMillis() - startTime;
        return Math.max(0, timeLimit - elapsed);
    }
    
    public long getTimeLimit() {
        return timeLimit;
    }
    
    public BufferedImage getVioletaImage() {
        return violetaImage;
    }
}
