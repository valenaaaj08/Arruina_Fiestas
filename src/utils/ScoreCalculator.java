package utils;

public class ScoreCalculator {
    private static final int MISSION_BASE_POINTS = 1000;
    
    private static final int TIME_BONUS_MULTIPLIER = 10;
    
    private static final int FAILURE_PENALTY = 500;
    
    private static final int COMPLETION_BONUS = 2000;
    
    private int missionsCompleted = 0;
    private int failures = 0;
    private long gameStartTime = 0;
    private long totalGameTime = 0;
    
    public ScoreCalculator() {
        this.gameStartTime = System.currentTimeMillis();
    }
    
    public void missionCompleted() {
        missionsCompleted++;
    }
    
    public void missionFailed() {
        failures++;
    }
    
    public int getMissionsCompleted() {
        return missionsCompleted;
    }
    
    public int getFailures() {
        return failures;
    }
    
    public long getTotalGameTime() {
        return totalGameTime;
    }
    
    public void finalizeGame() {
        totalGameTime = System.currentTimeMillis() - gameStartTime;
    }
    
    public int calculateScore() {
        long timeInSeconds = totalGameTime / 1000;
        
        int missionPoints = missionsCompleted * MISSION_BASE_POINTS;
        
        long expectedTime = missionsCompleted * 300;
        int timeBonus = 0;
        if (timeInSeconds < expectedTime) {
            timeBonus = (int)((expectedTime - timeInSeconds) * TIME_BONUS_MULTIPLIER);
        }
        
        int failurePenalty = failures * FAILURE_PENALTY;
        
        int completionBonus = (missionsCompleted >= 5) ? COMPLETION_BONUS : 0;
        
        int baseScore = missionPoints + timeBonus + completionBonus - failurePenalty;
        
        int totalScore = core.DifficultyManager.calcularPuntos(baseScore);
        
        return Math.max(0, totalScore);
    }
    
    public String getScoreBreakdown() {
        finalizeGame();
        long timeInSeconds = totalGameTime / 1000;
        long expectedTime = missionsCompleted * 300;
        
        StringBuilder sb = new StringBuilder();
        sb.append("=== DESGLOSE DE PUNTUACIÓN ===\n\n");
        sb.append(String.format("Misiones completadas: %d x %d = %d puntos\n", 
            missionsCompleted, MISSION_BASE_POINTS, missionsCompleted * MISSION_BASE_POINTS));
        
        if (timeInSeconds < expectedTime) {
            int timeBonus = (int)((expectedTime - timeInSeconds) * TIME_BONUS_MULTIPLIER);
            sb.append(String.format("Bonificación por tiempo: +%d puntos\n", timeBonus));
        }
        
        if (missionsCompleted >= 5) {
            sb.append(String.format("Completaste el juego: +%d puntos\n", COMPLETION_BONUS));
        }
        
        if (failures > 0) {
            sb.append(String.format("Fallos: %d x -%d = -%d puntos\n", 
                failures, FAILURE_PENALTY, failures * FAILURE_PENALTY));
        }
        
        // Mostrar dificultad y multiplicador
    core.DifficultyManager.Difficulty diff = core.DifficultyManager.getDificultad();
        sb.append(String.format("\nDificultad: %s (x%.1f)\n", diff.getNombre(), diff.getBonusPuntos()));
        
        sb.append(String.format("Tiempo total: %d segundos\n", timeInSeconds));
        sb.append(String.format("\n>>> PUNTUACION FINAL: %d <<<", calculateScore()));
        
        return sb.toString();
    }
    
    public void reset() {
        missionsCompleted = 0;
        failures = 0;
        gameStartTime = System.currentTimeMillis();
        totalGameTime = 0;
    }
}
