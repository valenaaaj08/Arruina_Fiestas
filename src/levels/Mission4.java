package levels;

import entities.Player;
import entities.Bullet;
import core.Gamepanel;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class Mission4 extends Mission {
    private Gamepanel game;
    private boolean missionActive = false;
    
    private List<JPEnemy> jpEnemies;
    private int jpWidth = 60;
    private int jpHeight = 130;
    
    private int hachaX = 400;
    private int hachaY = 300;
    private int hachaWidth = 60;
    private int hachaHeight = 130;
    
    private BufferedImage hachaImage;
    
    private static BufferedImage jpImage;
    
    private static BufferedImage whiskyImage;
    
    private int hachaVidas = 5;
    private int hachaVidasMax = 5;
    
    private List<Bottle> bottles;
    private Random random;
    
    private boolean countdownActive = true;
    private long countdownStartTime = 0;
    private int countdownSeconds = 3;
    
    private long startTime = 0;
    private long baseTimeLimit = 150000;
    private long timeLimit = 150000;
    private boolean timeUp = false;
    
    public Mission4(Gamepanel game) {
        this.game = game;
        this.bottles = new ArrayList<>();
        this.jpEnemies = new ArrayList<>();
        this.random = new Random();
        
        this.timeLimit = core.DifficultyManager.calcularTiempo(baseTimeLimit);
        
        try {
            hachaImage = ImageIO.read(new File("imagenes/hacha.png"));
            System.out.println("[Mission4] Imagen del hacha cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission4] Error al cargar la imagen del hacha: " + e.getMessage());
            hachaImage = null;
        }
        
        try {
            jpImage = ImageIO.read(new File("imagenes/JP.png"));
            System.out.println("[Mission4] Imagen de JP cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission4] Error al cargar la imagen de JP: " + e.getMessage());
            jpImage = null;
        }
        
        if (whiskyImage == null) {
            try {
                whiskyImage = ImageIO.read(new File("imagenes/whisky.png"));
                System.out.println("[Mission4] Imagen del whisky cargada exitosamente.");
            } catch (IOException e) {
                System.err.println("[Mission4] Error al cargar la imagen del whisky: " + e.getMessage());
                whiskyImage = null;
            }
        }
    }

    @Override
    public void empezar(Player player) {
    	System.out.println("[Mission4] Empezar Mission 4.");
        super.empezar(player);
        player.posX = hachaX - 60;
        player.posY = hachaY;
        player.setModoMision(false);
        
        game.getCamera().setFixed(true);
        game.getCamera().setPosition(0, 0);
        
        missionActive = true;
        completed = false;
        hachaVidas = hachaVidasMax;
        bottles.clear();
        jpEnemies.clear();
        timeUp = false;
        
        double baseSpeed1X = 3.5;
        double baseSpeed1Y = 3.0;
        double baseSpeed2X = 4.0;
        double baseSpeed2Y = 2.5;
        
        jpEnemies.add(new JPEnemy(100, 100, 
            core.DifficultyManager.calcularVelocidad(baseSpeed1X), 
            core.DifficultyManager.calcularVelocidad(baseSpeed1Y), 
            10, hachaX, hachaY, hachaWidth, hachaHeight));
        jpEnemies.add(new JPEnemy(650, 150, 
            core.DifficultyManager.calcularVelocidad(baseSpeed2X), 
            core.DifficultyManager.calcularVelocidad(baseSpeed2Y), 
            10, hachaX, hachaY, hachaWidth, hachaHeight));
        
        countdownActive = true;
        countdownStartTime = System.currentTimeMillis();
        
        game.ocultarTodosNPCs();
        game.setMisionActiva(true);
        game.setMisionCompletada(false);
    }

    @Override
    public void terminado(Player player) {
        completed = true;
        missionActive = false;
        bottles.clear();
        
        game.getCamera().setFixed(false);
        
        player.setModoMision(false);
        
        game.setMisionActiva(false);
        game.setMisionCompletada(true);
        
        game.getMissionTracker().completeMission(8, game.getNPCs());
        game.getScoreCalculator().missionCompleted();
        
        if (game.getMissionTracker().getCompletedCount() >= 9) {
            game.showVictoryScreen();
        } else {
            game.resetGame();
        }
       
        super.terminado(player);
    }
    
    @Override
    public void fallar(Player player) {
        completed = false;
        missionActive = false;
        bottles.clear();
        
        game.getCamera().setFixed(false);
        
        player.setModoMision(false);
        
        game.setMisionActiva(false);
        
        game.getMissionTracker().failMission(5);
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
            System.out.println("[Mission4] ¡Tiempo agotado! Misión completada.");
            terminado(player);
            return;
        }

        for (JPEnemy jp : jpEnemies) {
            jp.update(currentTime);
            if (jp.shouldThrow(currentTime)) {
                throwBottleFrom(jp);
            }
        }

        for (int i = bottles.size() - 1; i >= 0; i--) {
            Bottle bottle = bottles.get(i);
            bottle.move();

            if (bottle.isActive() && bottle.collidesWith(hachaX, hachaY, hachaWidth, hachaHeight)) {
                bottle.deactivate();
                hachaVidas--;
                System.out.println("¡El Hacha fue golpeado! Vida: " + hachaVidas);
                
                if (hachaVidas <= 0) {
                    System.out.println("¡El Hacha fue derrotado! Mision fallida.");
                    fallar(player);
                    return;
                }
            }

            if (bottle.isActive() && bottle.collidesWithPlayer(player)) {
                bottle.deactivate();
                System.out.println("¡Botella interceptada!");
            }

            if (bottle.isOutOfBounds(Gamepanel.VIRTUAL_WIDTH, Gamepanel.VIRTUAL_HEIGHT) || !bottle.isActive()) {
                bottles.remove(i);
            }
        }
    }
    
    private void throwBottleFrom(JPEnemy jp) {
        double startX = jp.x + jpWidth / 2;
        double startY = jp.y + jpHeight / 2;
        
        double targetX = hachaX + hachaWidth / 2 + (random.nextDouble() * 40 - 20);
        double targetY = hachaY + hachaHeight / 2 + (random.nextDouble() * 40 - 20);
        
        double dirX = targetX - startX;
        double dirY = targetY - startY;
        double length = Math.sqrt(dirX * dirX + dirY * dirY);
        
        if (length > 0) {
            dirX /= length;
            dirY /= length;
        }
        
        Bottle bottle = new Bottle(startX, startY, 30, 4, dirX, dirY);
        bottles.add(bottle);
    }
    
    public void handleBulletCollision(Bullet bullet) {
        for (int i = jpEnemies.size() - 1; i >= 0; i--) {
            JPEnemy jp = jpEnemies.get(i);
            if (bullet.posX < jp.x + jpWidth &&
                bullet.posX + bullet.size > jp.x &&
                bullet.posY < jp.y + jpHeight &&
                bullet.posY + bullet.size > jp.y) {
                
                bullet.deactivate();
                jp.vidas--;
                System.out.println("¡JP " + (i+1) + " fue golpeado! Vida: " + jp.vidas);
                
                if (jp.vidas <= 0) {
                    System.out.println("¡JP " + (i+1) + " fue derrotado!");
                    jpEnemies.remove(i);
                    
                    if (jpEnemies.isEmpty()) {
                        System.out.println("¡Todos los JP fueron derrotados! ¡El Hacha esta a salvo!");
                        new Thread(() -> {
                            try {
                                Thread.sleep(1500);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                            terminado(game.getPlayer());
                        }).start();
                        missionActive = false;
                    }
                }
                break;
            }
        }
    }

    public boolean isMissionActive() {
        return missionActive;
    }

    public List<Bottle> getBottles() {
        return bottles;
    }
    
    public List<JPEnemy> getJpEnemies() {
        return jpEnemies;
    }

    public int getJpWidth() {
        return jpWidth;
    }
    
    public int getJpHeight() {
        return jpHeight;
    }

    public int getHachaX() {
        return hachaX;
    }

    public int getHachaY() {
        return hachaY;
    }

    public int getHachaWidth() {
        return hachaWidth;
    }

    public int getHachaHeight() {
        return hachaHeight;
    }

    public int getHachaVidas() {
        return hachaVidas;
    }

    public int getHachaVidasMax() {
        return hachaVidasMax;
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
    
    public BufferedImage getHachaImage() {
        return hachaImage;
    }
    
    public BufferedImage getJpImage() {
        return jpImage;
    }
    
    public long getRemainingTime() {
        if (countdownActive || timeUp) return 0;
        long elapsed = System.currentTimeMillis() - startTime;
        return Math.max(0, timeLimit - elapsed);
    }
    
    public long getTimeLimit() {
        return timeLimit;
    }
    

    public static class Bottle {
        public double posX, posY;
        public int size;
        public double speed;
        private double dirX, dirY;
        private boolean active = true;

        public Bottle(double x, double y, int size, double speed, double dirX, double dirY) {
            this.posX = x;
            this.posY = y;
            this.size = size;
            this.speed = speed;
            this.dirX = dirX;
            this.dirY = dirY;
        }

        public void move() {
            posX += dirX * speed;
            posY += dirY * speed;
        }

        public boolean isActive() {
            return active;
        }

        public void deactivate() {
            active = false;
        }

        public boolean collidesWith(int targetX, int targetY, int targetWidth, int targetHeight) {
            return posX < targetX + targetWidth && posX + size > targetX &&
                   posY < targetY + targetHeight && posY + size > targetY;
        }

        public boolean collidesWithPlayer(Player player) {
            return posX < player.posX + player.width && posX + size > player.posX &&
                   posY < player.posY + player.height && posY + size > player.posY;
        }

        public boolean isOutOfBounds(int screenWidth, int screenHeight) {
            return posX < -size || posX > screenWidth || posY < -size || posY > screenHeight;
        }

        public void draw(java.awt.Graphics g) {
            if (!active) return;
            
            if (whiskyImage != null) {
                g.drawImage(whiskyImage, (int)posX, (int)posY, size, size, null);
            } else {
                g.setColor(new java.awt.Color(139, 69, 19));
                g.fillOval((int)posX, (int)posY, size, size);
                g.setColor(java.awt.Color.DARK_GRAY);
                g.drawOval((int)posX, (int)posY, size, size);
            }
        }
    }
    
    public static class JPEnemy {
        public int x, y;
        public double velocityX, velocityY;
        public int vidas;
        public int vidasMax;
        private long lastThrowTime = 0;
        private long throwInterval;
        private Random random = new Random();
        private int minX = 0, maxX = 800;
        private int minY = 0, maxY = 600;
        private int width = 60, height = 130;
        
        private int hachaX, hachaY, hachaWidth, hachaHeight;
        private int perimetroMargen = 150;
        
        public JPEnemy(int startX, int startY, double velX, double velY, int vidas, int hachaX, int hachaY, int hachaWidth, int hachaHeight) {
            this.x = startX;
            this.y = startY;
            this.velocityX = velX;
            this.velocityY = velY;
            this.vidas = vidas;
            this.vidasMax = vidas;
            this.hachaX = hachaX;
            this.hachaY = hachaY;
            this.hachaWidth = hachaWidth;
            this.hachaHeight = hachaHeight;
            
            this.throwInterval = 1000 + random.nextInt(1001);
            this.lastThrowTime = System.currentTimeMillis() - random.nextInt(1000);
        }
        
        public void update(long currentTime) {
            int oldX = x;
            int oldY = y;
            
            x += (int)velocityX;
            y += (int)velocityY;
            
            if (isInHachaPerimeter(x, y)) {
                x = oldX;
                y = oldY;
                
                int centerHachaX = hachaX + hachaWidth / 2;
                int centerHachaY = hachaY + hachaHeight / 2;
                int centerJpX = x + width / 2;
                int centerJpY = y + height / 2;
                
                int distX = Math.abs(centerJpX - centerHachaX);
                int distY = Math.abs(centerJpY - centerHachaY);
                
                if (distX > distY) {
                    velocityX = -velocityX;
                } else {
                    velocityY = -velocityY;
                }
                
                x += (int)(velocityX * 2);
                y += (int)(velocityY * 2);
            }
            
            if (x <= minX || x + width >= maxX) {
                velocityX = -velocityX;
                x = Math.max(minX, Math.min(x, maxX - width));
            }
            if (y <= minY || y + height >= maxY) {
                velocityY = -velocityY;
                y = Math.max(minY, Math.min(y, maxY - height));
            }
            
            x = Math.max(minX, Math.min(x, maxX - width));
            y = Math.max(minY, Math.min(y, maxY - height));
        }
        
        private boolean isInHachaPerimeter(int jpX, int jpY) {
            int perimetroLeft = hachaX - perimetroMargen;
            int perimetroRight = hachaX + hachaWidth + perimetroMargen;
            int perimetroTop = hachaY - perimetroMargen;
            int perimetroBottom = hachaY + hachaHeight + perimetroMargen;
            return jpX + width > perimetroLeft && jpX < perimetroRight &&
                   jpY + height > perimetroTop && jpY < perimetroBottom;
        }
        
        public boolean shouldThrow(long currentTime) {
            if (currentTime - lastThrowTime >= throwInterval) {
                lastThrowTime = currentTime;
                this.throwInterval = 1000 + random.nextInt(1001);
                return true;
            }
            return false;
        }
    }
}
