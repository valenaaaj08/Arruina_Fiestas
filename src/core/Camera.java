package core;

import entities.Player;

public class Camera {
    private float xOffset;
    private float yOffset;
    private final int VIRTUAL_WIDTH;
    private final int VIRTUAL_HEIGHT;
    private int mapWidth;
    private int mapHeight;
    private boolean isFixed = false;
    private int visibleWidth;
    private int visibleHeight;
    private int viewportOffsetX = 0;
    private int viewportOffsetY = 0;
    
    private static final float LERP_FACTOR = 0.1f;
    
    public Camera(int virtualWidth, int virtualHeight) {
        this.VIRTUAL_WIDTH = virtualWidth;
        this.VIRTUAL_HEIGHT = virtualHeight;
        this.visibleWidth = virtualWidth;
        this.visibleHeight = virtualHeight;
        this.xOffset = 0;
        this.yOffset = 0;

        this.mapWidth = 2000;
        this.mapHeight = 1500;
    }
    
    public void setMapaD(int mapWidth, int mapHeight) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }
    
    public void setAreaV(int width, int height) {
        this.visibleWidth = width;
        this.visibleHeight = height;
    }
    
    public void setViewportOffset(int offsetX, int offsetY) {
        this.viewportOffsetX = offsetX;
        this.viewportOffsetY = offsetY;
    }
    
    private float lerp(float start, float end, float alpha) {
        return start + alpha * (end - start);
    }
    
    public void centrarJ(Player player) {
        if (isFixed) {
            return;
        }
        
        float targetX = (float)(player.posX - (VIRTUAL_WIDTH / 2.0));
        float targetY = (float)(player.posY - (VIRTUAL_HEIGHT / 2.0));
        
        xOffset = lerp(xOffset, targetX, LERP_FACTOR);
        yOffset = lerp(yOffset, targetY, LERP_FACTOR);
        
        if (mapWidth <= VIRTUAL_WIDTH) {
            xOffset = (mapWidth - VIRTUAL_WIDTH) / 2.0f;
        } else {
            xOffset = Math.max(0, Math.min(xOffset, mapWidth - VIRTUAL_WIDTH));
        }
        
        if (mapHeight <= VIRTUAL_HEIGHT) {
            yOffset = (mapHeight - VIRTUAL_HEIGHT) / 2.0f;
        } else {
            yOffset = Math.max(0, Math.min(yOffset, mapHeight - VIRTUAL_HEIGHT));
        }
    }
    

    public void setFixed(boolean fixed) {
        this.isFixed = fixed;
    }
    
    public void setPosition(float x, float y) {
        this.xOffset = x;
        this.yOffset = y;
    }
    

    public float getXOffset() {
        return xOffset;
    }
    
    public float getYOffset() {
        return yOffset;
    }
    
    public int mundoPantallaX(float mundoX) {
        return (int)(mundoX - xOffset);
    }

    public int mundoPantallaY(float mundoY) {
        return (int)(mundoY - yOffset);
    }
    
    public boolean esVisible(float x, float y, int width, int height) {
        return (x + width >= xOffset && 
                x <= xOffset + VIRTUAL_WIDTH &&
                y + height >= yOffset && 
                y <= yOffset + VIRTUAL_HEIGHT);
    }
}