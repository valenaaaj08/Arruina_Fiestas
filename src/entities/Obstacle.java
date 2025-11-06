package entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Obstacle {
    private double posX, posY;
    private int width, height;
    private Rectangle hitbox;
    private BufferedImage image;
    private String imagePath;
    private boolean hasImage = false;
    private int hitboxOffsetX = 0;
    private int hitboxOffsetY = 0;
    private int hitboxW;
    private int hitboxH;
    
    public Obstacle(double posX, double posY, int width, int height, String imagePath) {
        this.posX = posX;
        this.posY = posY;
        this.width = width;
        this.height = height;
        this.imagePath = imagePath;
        this.hitboxW = width;
        this.hitboxH = height;
        this.hitbox = new Rectangle((int)posX, (int)posY, hitboxW, hitboxH);
        
        loadImage();
    }
    
    public Obstacle(double posX, double posY, int width, int height) {
        this(posX, posY, width, height, null);
    }
    
    private void loadImage() {
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                image = ImageIO.read(new File(imagePath));
                hasImage = true;
                System.out.println("Imagen de obstaculo cargada: " + imagePath);
            } catch (IOException e) {
                System.out.println("No se pudo cargar la imagen del obstaculo: " + imagePath);
                hasImage = false;
            }
        }
    }
    
    public void draw(Graphics2D g2d) {
        if (hasImage && image != null) {
            g2d.drawImage(image, (int)posX, (int)posY, width, height, null);
        }
    }
    
    public boolean collidesWith(Player player) {
        Rectangle playerRect = new Rectangle(
            (int)player.getCollisionX(), 
            (int)player.getCollisionY(), 
            (int)player.getCollisionWidth(), 
            (int)player.getCollisionHeight()
        );
        return hitbox.intersects(playerRect);
    }
    
    public boolean collidesWithBounds(double x, double y, double w, double h) {
        Rectangle testRect = new Rectangle((int)x, (int)y, (int)w, (int)h);
        return hitbox.intersects(testRect);
    }
    
    private void updateHitbox() {
        hitbox.setBounds((int)(posX + hitboxOffsetX), (int)(posY + hitboxOffsetY), hitboxW, hitboxH);
    }
    
    public double getPosX() { return posX; }
    public double getPosY() { return posY; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Rectangle getHitbox() { return hitbox; }
    public boolean hasImage() { return hasImage; }
    
    public void setPosX(double posX) { 
        this.posX = posX; 
        updateHitbox();
    }
    
    public void setPosY(double posY) { 
        this.posY = posY; 
        updateHitbox();
    }
    
    public void setPosition(double posX, double posY) {
        this.posX = posX;
        this.posY = posY;
        updateHitbox();
    }

    public void setHitbox(int offsetX, int offsetY, int hitW, int hitH) {
        this.hitboxOffsetX = offsetX;
        this.hitboxOffsetY = offsetY;
        this.hitboxW = hitW;
        this.hitboxH = hitH;
        updateHitbox();
    }

    public void setHitboxInsets(double insetLeft, double insetTop, double insetRight, double insetBottom) {
        int newW = (int) Math.round(width * (1.0 - insetLeft - insetRight));
        int newH = (int) Math.round(height * (1.0 - insetTop - insetBottom));
        int offsetX = (int) Math.round(width * insetLeft);
        int offsetY = (int) Math.round(height * insetTop);
        setHitbox(offsetX, offsetY, Math.max(1, newW), Math.max(1, newH));
    }
}