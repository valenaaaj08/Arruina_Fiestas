package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Enemy {
    public double posX, posY;
    public int width, height;
    public double speedX, speedY;
    private boolean active = true;
    private int vidas;
    private int maxVidas;
    private Color color;
    private boolean isBoss;
    private BufferedImage enemyImage;

    public Enemy(double x, double y, int width, int height, double speed, int vidas, boolean isBoss) {
        this.posX = x;
        this.posY = y;
        this.width = width;
        this.height = height;
        this.speedX = 0;
        this.speedY = speed;
        this.vidas = vidas;
        this.maxVidas = vidas;
        this.isBoss = isBoss;
        this.color = isBoss ? Color.MAGENTA : Color.RED;
        this.enemyImage = null;
    }
    
    public Enemy(double x, double y, int width, int height, double speedX, double speedY, int vidas, boolean isBoss) {
        this.posX = x;
        this.posY = y;
        this.width = width;
        this.height = height;
        this.speedX = speedX;
        this.speedY = speedY;
        this.vidas = vidas;
        this.maxVidas = vidas;
        this.isBoss = isBoss;
        this.color = isBoss ? Color.MAGENTA : Color.ORANGE;
        this.enemyImage = null;
    }
    
    public void setImage(BufferedImage image) {
        this.enemyImage = image;
    }

    public void move() {
        posX += speedX;
        posY += speedY;
    }
    
    public void bounceX() {
        speedX = -speedX;
    }
    
    public void bounceY() {
        speedY = -speedY;
    }

    public void draw(Graphics g) {
        if (!active) return;
        g.setColor(color);
        g.fillRect((int)posX, (int)posY, width, height);
        
        if (vidas < maxVidas) {
            g.setColor(Color.BLACK);
            g.drawRect((int)posX, (int)posY - 10, width, 5);
            g.setColor(Color.GREEN);
            int healthWidth = (int)(width * ((double)vidas / maxVidas));
            g.fillRect((int)posX, (int)posY - 10, healthWidth, 5);
        }
    }
    
    public void draw(Graphics g, java.awt.image.BufferedImage bossImage) {
        if (!active) return;
        
        if (enemyImage != null) {
            g.drawImage(enemyImage, (int)posX, (int)posY, width, height, null);
        }
        else if (isBoss && bossImage != null) {
            g.drawImage(bossImage, (int)posX, (int)posY, width, height, null);
        } 
        else {
            g.setColor(color);
            g.fillRect((int)posX, (int)posY, width, height);
        }
        
        if (vidas < maxVidas) {
            g.setColor(Color.BLACK);
            g.drawRect((int)posX, (int)posY - 10, width, 5);
            g.setColor(Color.GREEN);
            int healthWidth = (int)(width * ((double)vidas / maxVidas));
            g.fillRect((int)posX, (int)posY - 10, healthWidth, 5);
        }
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    public boolean collidesWith(Player player) {
        return posX < player.posX + player.width &&
               posX + width > player.posX &&
               posY < player.posY + player.height &&
               posY + height > player.posY;
    }
    
    public boolean collidesWithEnemy(Enemy other) {
        if (other == this || !other.isActive()) return false;
        return posX < other.posX + other.width &&
               posX + width > other.posX &&
               posY < other.posY + other.height &&
               posY + height > other.posY;
    }

    public boolean isOutOfBounds(int screenHeight) {
        return posY > screenHeight;
    }

    public int getVidas() {
        return vidas;
    }

    public void takeDamage(int damage) {
        vidas -= damage;
        if (vidas <= 0) {
            deactivate();
        }
    }

    public boolean isBoss() {
        return isBoss;
    }

    public double getCenterX() {
        return posX + width / 2;
    }

    public double getCenterY() {
        return posY + height / 2;
    }
}
