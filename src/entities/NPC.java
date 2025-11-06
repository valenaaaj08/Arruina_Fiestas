package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import java.util.List;

public class NPC {
	private int id;
	private double posX, posY;
	private List<String> dialogo;
	private boolean visible;
	private BufferedImage npcImage;
	private boolean isOptional;
	private boolean missionCompleted;
	
	public NPC(double posX, double posY, int id, List<String> dialogo){
		this.posX = posX;
		this.posY = posY;
		this.id = id;
		this.dialogo = dialogo;
		this.visible = true;
		this.npcImage = null;
		this.isOptional = false;
		this.missionCompleted = false;
	}
	
	public NPC(double posX, double posY, int id, List<String> dialogo, boolean isOptional){
		this.posX = posX;
		this.posY = posY;
		this.id = id;
		this.dialogo = dialogo;
		this.visible = true;
		this.npcImage = null;
		this.isOptional = isOptional;
		this.missionCompleted = false;
	}
	
	public void dibujarNPC(Graphics g) {
        if (!visible) return;
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (npcImage != null) {
            g.drawImage(npcImage, (int)posX, (int)posY, 60, 80, null);
        } else {
            if (id == 2) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.BLUE);
            }
            g.fillRect((int)posX, (int)posY, 40, 40);
        }
        
        if (missionCompleted) {
            drawCompletionBadge(g2d);
        }
    }
    
    private void drawCompletionBadge(Graphics2D g2d) {
        int badgeX = (int)posX + (npcImage != null ? 45 : 25);
        int badgeY = (int)posY - 10;
        int badgeSize = 20;
        
        g2d.setColor(new Color(50, 200, 50, 220));
        g2d.fillOval(badgeX, badgeY, badgeSize, badgeSize);
        
        g2d.setColor(new Color(255, 215, 0));
        g2d.setStroke(new java.awt.BasicStroke(2));
        g2d.drawOval(badgeX, badgeY, badgeSize, badgeSize);
    }
	
	public void setImage(BufferedImage image) {
		this.npcImage = image;
	}
	
	public BufferedImage getImage() {
		return npcImage;
	}
	
	public boolean Estacerca(double posXp, double posYp) {
		if (!visible) return false;
		
		double dx = posX - posXp;
		double dy = posY - posYp;
		double dist = Math.sqrt(dx*dx + dy*dy);
		return dist<80;
	}
	
	public void setVisible(boolean visible) {
		this.visible = visible;
	}
	
	public boolean isVisible() {
		return visible;
	}
	
	public List<String> getdialogos() {
		return dialogo;
	}

	public void setDialogos(List<String> dialogos) {
		this.dialogo = dialogos;
	}
	
	public int getid() {
		return id;
	}
	public double getPosX() {
		return posX;
	}
	public double getPosY() {
		return posY;
	}

	public void setPosX(double posX) {
		this.posX = posX;
	}

	public void setPosY(double posY) {
		this.posY = posY;
	}

	public void setPosition(double x, double y) {
		this.posX = x;
		this.posY = y;
	}
	
	public boolean isOptional() {
		return isOptional;
	}
	
	public void setOptional(boolean optional) {
		this.isOptional = optional;
	}
	
	public boolean isMissionCompleted() {
		return missionCompleted;
	}
	
	public void setMissionCompleted(boolean completed) {
		this.missionCompleted = completed;
	}

}