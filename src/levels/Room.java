package levels;

import entities.NPC;
import entities.RoomToken;
import entities.Obstacle;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;


public class Room {
    private int roomId;
    private String roomName;
    private List<NPC> npcs;
    private List<RoomToken> tokens;
    private List<Obstacle> obstacles;
    private BufferedImage mapImage;
    private String mapPath;
    private Color backgroundColor;
    private double spawnX = 640;
    private double spawnY = 360;
    
    public Room(int roomId, String roomName, String mapPath) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.mapPath = mapPath;
        this.npcs = new ArrayList<>();
        this.tokens = new ArrayList<>();
        this.obstacles = new ArrayList<>();
        this.backgroundColor = new Color(50, 50, 50);
        
        loadMap();
    }
    

    private void loadMap() {
        if (mapPath != null && !mapPath.isEmpty()) {
            try {
                mapImage = ImageIO.read(new File(mapPath));
                System.out.println("Mapa cargado para habitacion " + roomId + ": " + mapPath);
            } catch (IOException e) {
                System.out.println("No se pudo cargar el mapa: " + mapPath);
                System.out.println("Se usara color de fondo.");
            }
        }
    }
    

    public void addNPC(NPC npc) {
        npcs.add(npc);
    }
    

    public void addToken(RoomToken token) {
        tokens.add(token);
    }
    

    public void addObstacle(Obstacle obstacle) {
        obstacles.add(obstacle);
    }
    

    public void drawBackground(Graphics2D g2d, int width, int height) {
        if (mapImage != null) {
            g2d.drawImage(mapImage, 0, 0, null);
        } else {
            g2d.setColor(backgroundColor);
            g2d.fillRect(0, 0, width, height);
            g2d.setColor(Color.WHITE);
            g2d.drawString(roomName, 20, 30);
        }
    }
    

    public void drawTokens(Graphics2D g2d, double playerX, double playerY) {
        for (RoomToken token : tokens) {
            token.draw(g2d);
            
            if (token.isPlayerNear(playerX, playerY)) {
            }
        }
    }
    

    public void drawObstacles(Graphics2D g2d) {
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g2d);
        }
    }
    

    public int checkTokenInteraction(double playerX, double playerY) {
        for (RoomToken token : tokens) {
            if (token.isPlayerNear(playerX, playerY)) {
                return token.getTargetRoomId();
            }
        }
        return -1;
    }
    

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
    }
    

    public boolean hasObstacleCollision(double x, double y, double w, double h) {
        for (Obstacle obstacle : obstacles) {
            if (obstacle.collidesWithBounds(x, y, w, h)) {
                return true;
            }
        }
        return false;
    }
    

    public int getRoomId() {
        return roomId;
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public List<NPC> getNPCs() {
        return npcs;
    }
    
    public List<RoomToken> getTokens() {
        return tokens;
    }
    
    public List<Obstacle> getObstacles() {
        return obstacles;
    }
    

    public int getMapWidth() {
        if (mapImage != null) {
            return mapImage.getWidth();
        }
        return 800;
    }
    

    public int getMapHeight() {
        if (mapImage != null) {
            return mapImage.getHeight();
        }
        return 600;
    }
    
    public void setSpawnPoint(double x, double y) {
        this.spawnX = x;
        this.spawnY = y;
    }
    
    public double getSpawnX() {
        return spawnX;
    }
    
    public double getSpawnY() {
        return spawnY;
    }
}
