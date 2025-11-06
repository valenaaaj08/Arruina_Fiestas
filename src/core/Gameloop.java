package core;



public class Gameloop extends Thread{
	private Gamepanel panel;
	private boolean running = true;
	
	public Gameloop(Gamepanel panel) {
		this.panel = panel;
	}
	
	@Override 
	public void run() {
		while(running) {
			panel.update();
			panel.repaint();
			try {
				Thread.sleep(16);
			}catch(InterruptedException e) {
				e.printStackTrace();
			}
		}
	}

}
