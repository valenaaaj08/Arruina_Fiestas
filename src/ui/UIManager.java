package ui;

import java.awt.Graphics2D;
import core.Camera;

public class UIManager {
    private TimerBar timerBar;
    private MissionInstructions missionInstructions;
    private Camera camera;
    
    public UIManager(Camera camera) {
        this.camera = camera;
    }
    
    public void setTimerBar(TimerBar timerBar) {
        this.timerBar = timerBar;
    }
    
    public void setMissionInstructions(MissionInstructions missionInstructions) {
        this.missionInstructions = missionInstructions;
    }
    

    
    public void draw(Graphics2D g2d) {
        if (timerBar != null && timerBar.isActive()) {
            
            int screenX = camera.mundoPantallaX(0);
            int screenY = camera.mundoPantallaY(0);
            g2d.translate(screenX, screenY);
            
            timerBar.draw((java.awt.Graphics)g2d);
            g2d.translate(-screenX, -screenY);
        }
        
        if (missionInstructions != null && missionInstructions.isActive()) {
            
            int screenX = camera.mundoPantallaX(0);
            int screenY = camera.mundoPantallaY(0);
            g2d.translate(screenX, screenY);
            missionInstructions.draw((java.awt.Graphics)g2d);
            g2d.translate(-screenX, -screenY);
        }
        
        
    }
    
    public void update() {
        if (timerBar != null) {
            timerBar.update();
        }
        if (missionInstructions != null) {
            missionInstructions.update();
        }
        
    }
}