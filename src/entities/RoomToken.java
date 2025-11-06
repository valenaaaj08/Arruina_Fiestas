package entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class RoomToken {
    private double posX, posY;
    private double width, height;
    private int targetRoomId;
    private Color color;
    private String label;
    
    public RoomToken(double posX, double posY, int targetRoomId, String label) {
        this.posX = posX;
        this.posY = posY;
        this.width = 50;
        this.height = 50;
        this.targetRoomId = targetRoomId;
        this.label = label;
        this.color = new Color(255, 215, 0, 200);
    }
    
    public boolean isPlayerNear(double playerX, double playerY) {
        double distance = Math.sqrt(Math.pow(posX - playerX, 2) + Math.pow(posY - playerY, 2));
        return distance < 60;
    }
    
    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.fillOval((int)posX - (int)width/2, (int)posY - (int)height/2, (int)width, (int)height);
        
        g2d.setColor(new Color(218, 165, 32));
        g2d.drawOval((int)posX - (int)width/2, (int)posY - (int)height/2, (int)width, (int)height);
        
        g2d.setColor(Color.BLACK);
        g2d.drawString(label, (int)posX - 20, (int)posY + 5);
    }
    
    public void drawInteractionPrompt(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.fillRect((int)posX - 15, (int)posY - 40, 30, 20);
        g2d.setColor(Color.BLACK);
        g2d.drawRect((int)posX - 15, (int)posY - 40, 30, 20);
        g2d.drawString("E", (int)posX - 5, (int)posY - 25);
    }
    
    public int getTargetRoomId() {
        return targetRoomId;
    }
    
    public double getPosX() {
        return posX;
    }
    
    public double getPosY() {
        return posY;
    }

    public String getLabel() {
        return label;
    }
}
