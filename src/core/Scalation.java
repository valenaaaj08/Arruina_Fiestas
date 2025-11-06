package core;

import java.awt.Graphics;
import java.awt.Graphics2D;

public class Scalation {

	

    public static Graphics2D escalado(Graphics g, Gamepanel panel, int Virtualwidth, int Virtualheight) {
        int Screenwidth = panel.obtancho();
        int Screenheight = panel.obtaltura();
        
        double targetAspectRatio = (double)Virtualwidth / Virtualheight;
        double screenAspectRatio = (double)Screenwidth / Screenheight;
        
        double ScaleX, ScaleY;
        if (screenAspectRatio > targetAspectRatio) {
            ScaleY = (double)Screenheight / Virtualheight;
            ScaleX = ScaleY;
        } else {
            ScaleX = (double)Screenwidth / Virtualwidth;
            ScaleY = ScaleX;
        }
        
        Graphics2D g2d = (Graphics2D) g.create();
        
        int xOffset = (int)((Screenwidth - (Virtualwidth * ScaleX)) / 2);
        int yOffset = (int)((Screenheight - (Virtualheight * ScaleY)) / 2);
        
        int visibleOffset = (int)(30 / ScaleY);
        g2d.translate(xOffset, yOffset);
        
        g2d.translate(0, visibleOffset);
        
        g2d.scale(ScaleX, ScaleY);
        
        return g2d;
    	
    }

}
