package ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class TimerBar {
    private int x, y, width, height;
    private float progress;
    private boolean active;
    private BufferedImage backgroundImage;
    private long startTime;
    private int duration; 

    public TimerBar(int x, int y, int width, int height, int durationInSeconds) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.duration = durationInSeconds * 1000; 
        
        this.active = false;
        this.progress = 1.0f;
        
        
    }

    public void start() {
        this.active = true;
        this.progress = 1.0f;
        this.startTime = System.currentTimeMillis();
    }

    public void update() {
        if (!active) return;

        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - startTime;

        progress = 1.0f - ((float) elapsedTime / duration);

        if (progress <= 0) {
            progress = 0;
            active = false;
        }
    }

    public void draw(Graphics g) {
        if (!active) return;

        Graphics2D g2d = (Graphics2D) g;
        
        
        if (backgroundImage != null) {
            g2d.drawImage(backgroundImage, x, y, width, height, null);
        } else {
            
            g2d.setColor(UIStyle.DIALOG_BACKGROUND);
            g2d.fillRoundRect(x, y, width, height, 8, 8);
        }


        g2d.setColor(UIStyle.COLOR_BORDER_GOLD);
        g2d.setStroke(new java.awt.BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 8, 8);


        int progressWidth = (int) (width * Math.max(0f, progress));
        g2d.setColor(UIStyle.COLOR_BORDER_GOLD);
        g2d.fillRoundRect(x, y, progressWidth, height, 8, 8);
    }

    public boolean isActive() {
        return active;
    }

    public boolean isFinished() {
        return !active && progress <= 0;
    }

    public float getProgress() {
        return progress;
    }


    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}