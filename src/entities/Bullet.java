package entities;

import java.awt.Color;
import java.awt.Graphics;

public class Bullet {
    public double posX, posY;
    public int size;
    public double speed;
    private double dirX, dirY;
    private boolean active = true;

    public Bullet(double x, double y, int size, double speed, double dirX, double dirY) {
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

    public void draw(Graphics g) {
        if (!active) return;
        g.setColor(Color.YELLOW);
        g.fillOval((int)posX, (int)posY, size, size);
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    public boolean hitsTarget(int targetX, int targetY, int targetSize) {
        return posX < targetX + targetSize && posX + size > targetX &&
               posY < targetY + targetSize && posY + size > targetY;
    }
    
    public boolean hitsTarget(int targetX, int targetY, int targetWidth, int targetHeight) {
        return posX < targetX + targetWidth && posX + size > targetX &&
               posY < targetY + targetHeight && posY + size > targetY;
    }
}
