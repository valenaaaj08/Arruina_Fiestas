package levels;

import entities.Player;
import core.Gamepanel;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class Mission3 extends Mission {
    private Gamepanel game;
    private boolean missionActive = false;
    
    
    private double tomasX = 100;
    private double tomasY = 100;
    private int tomasWidth = 40;
    private int tomasHeight = 40;
    
    
    private BufferedImage tomasImage;
    
    
    private BufferedImage barImage;
    
    
    private int barX = 600;
    private int barY = 200;
    private int barWidth = 150;
    private int barHeight = 150;
    
    private int tragosEntregados = 0;
    private boolean playerHasDrink = false;
    
    private long lastDrinkTime = 0;
    private long drinkCooldown = 25000;
    
    private int progressBarWidth = 100;
    private int progressBarHeight = 10;

    public Mission3(Gamepanel game) {
        this.game = game;
        
        try {
            tomasImage = ImageIO.read(new File("imagenes/tomas.png"));
            System.out.println("[Mission3] Imagen de Tomas cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission3] Error al cargar la imagen de Tomas: " + e.getMessage());
            tomasImage = null;
        }
        
        try {
            barImage = ImageIO.read(new File("imagenes/barra1.png"));
            System.out.println("[Mission3] Imagen de barra cargada exitosamente.");
        } catch (IOException e) {
            System.err.println("[Mission3] Error al cargar la imagen de barra: " + e.getMessage());
            barImage = null;
        }
    }

    @Override
    public void empezar(Player player) {
    	System.out.println("[Mission3] Empezar Mission 3.");
        missionActive = true;
        completed = false;
        tragosEntregados = 0;
        playerHasDrink = false;
        lastDrinkTime = System.currentTimeMillis();
        
        ensureNPC9Visible();
        positionTomasInBasement();
        

    }
    

    private void ensureNPC9Visible() {
        for (entities.NPC npc : game.getNPCs()) {
            if (npc.getid() == 9) {
                npc.setVisible(true);
                System.out.println("[Mission3] NPC 9 (Tomas) asegurado como visible");
                break;
            }
        }
    }
    

    private void positionTomasInBasement() {
        System.out.println("[Mission3] Tomas se sincronizara con la posicion del NPC 9");
    }

    @Override
    public void terminado(Player player) {
        completed = true;
        missionActive = false;
        

        game.getScoreCalculator().missionCompleted();
        
        System.out.println("¡Tomas dejo de programar y se unio a la fiesta!");
    }

    public void update(Player player) {
        if (!missionActive || completed) return;
        
        updateTomasPosition();
        
        long currentTime = System.currentTimeMillis();
        
        int currentRoomId = game.getRoomManager().getCurrentRoom().getRoomId();
        boolean inKitchen = (currentRoomId == 1);
        boolean inBasement = (currentRoomId == 3);
        
        if (!playerHasDrink && inKitchen && isPlayerNearBar(player)) {
            if (currentTime - lastDrinkTime >= drinkCooldown) {
                playerHasDrink = true;
                lastDrinkTime = currentTime;
                System.out.println("¡Trago recogido! Llevalo a Tomas en el sotano");
            }
        }
        
        if (playerHasDrink && inBasement && isPlayerNearTomas(player)) {
            playerHasDrink = false;
            boolean missionCompleted = game.getMissionTracker().deliverTrago(game.getNPCs());
            
            if (missionCompleted) {
                System.out.println("¡Misión de tragos completada!");
                terminado(player);
            } else {
                System.out.println("Trago entregado. Progreso: " + game.getMissionTracker().getTragosProgress());
            }
        }
    }
    

    private void updateTomasPosition() {
        for (entities.NPC npc : game.getNPCs()) {
            if (npc.getid() == 9) {
                tomasX = npc.getPosX();
                tomasY = npc.getPosY();
                break;
            }
        }
    }
    
    private boolean isPlayerNearBar(Player player) {
        double distance = Math.sqrt(
            Math.pow(player.posX + player.width/2 - (barX + barWidth/2), 2) +
            Math.pow(player.posY + player.height/2 - (barY + barHeight/2), 2)
        );
        return distance < 60;
    }
    
    private boolean isPlayerNearTomas(Player player) {
        double distance = Math.sqrt(
            Math.pow(player.posX + player.width/2 - (tomasX + tomasWidth/2), 2) +
            Math.pow(player.posY + player.height/2 - (tomasY + tomasHeight/2), 2)
        );
        return distance < 70;
    }

    public boolean isMissionActive() {
        return missionActive;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean playerHasDrink() {
        return playerHasDrink;
    }

    public int getTragosEntregados() {
        return game.getMissionTracker().getTragosEntregados();
    }

    public int getTragosRequeridos() {
        return game.getMissionTracker().getTragosRequeridos();
    }

    public double getTomasX() {
        return tomasX;
    }

    public double getTomasY() {
        return tomasY;
    }
    
    public int getTomasWidth() {
        return tomasWidth;
    }
    
    public int getTomasHeight() {
        return tomasHeight;
    }

    public int getBarX() {
        return barX;
    }

    public int getBarY() {
        return barY;
    }

    public int getBarWidth() {
        return barWidth;
    }

    public int getBarHeight() {
        return barHeight;
    }
    
    public int getProgressBarWidth() {
        return progressBarWidth;
    }
    
    public int getProgressBarHeight() {
        return progressBarHeight;
    }
    
    public long getRemainingCooldown() {
        if (playerHasDrink) return 0;
        long elapsed = System.currentTimeMillis() - lastDrinkTime;
        long remaining = drinkCooldown - elapsed;
        return Math.max(0, remaining);
    }
    
    public boolean canTakeDrink() {
        return !playerHasDrink && getRemainingCooldown() == 0;
    }
    
    public BufferedImage getTomasImage() {
        return tomasImage;
    }
    
    public BufferedImage getBarImage() {
        return barImage;
    }
}
