package core;

public class DifficultyManager {
    
    public enum Difficulty {
        FACIL("FACIL", 0.8, 1.8, 0.9, 1.0),
        NORMAL("NORMAL", 1.0, 1.5, 1.0, 1.5),
        DIFICIL("DIFICIL", 1.2, 1.2, 1.15, 2.0),
        EXTREMO("EXTREMO", 1.4, 1.0, 1.3, 3.0);
        
        private final String nombre;
        private final double multiplicadorDanio;
        private final double multiplicadorTiempo;
        private final double multiplicadorVelocidad;
        private final double bonusPuntos;
        
        Difficulty(String nombre, double danio, double tiempo, double velocidad, double puntos) {
            this.nombre = nombre;
            this.multiplicadorDanio = danio;
            this.multiplicadorTiempo = tiempo;
            this.multiplicadorVelocidad = velocidad;
            this.bonusPuntos = puntos;
        }
        
        public String getNombre() { return nombre; }
        public double getMultiplicadorDanio() { return multiplicadorDanio; }
        public double getMultiplicadorTiempo() { return multiplicadorTiempo; }
        public double getMultiplicadorVelocidad() { return multiplicadorVelocidad; }
        public double getBonusPuntos() { return bonusPuntos; }
    }
    
    private static Difficulty dificultadActual = Difficulty.NORMAL;
    
    public static void setDificultad(Difficulty Dificultad) {
        dificultadActual = Dificultad;
        System.out.println("[DifficultyManager] Dificultad establecida a: " + Dificultad.getNombre());
    }
    

    public static Difficulty getDificultad() {
        return dificultadActual;
    }
    public static double getMultiplicadorPuntos() {
        return dificultadActual.getBonusPuntos();
    }

    public static Difficulty getSiguienteDificultad() {
        Difficulty[] values = Difficulty.values();
        int currentIndex = dificultadActual.ordinal();
        int nextIndex = (currentIndex + 1) % values.length;
        return values[nextIndex];
    }
    
    public static void siguienteDificultad() {
        dificultadActual = getSiguienteDificultad();
        System.out.println("[DifficultyManager] Dificultad cambiada a: " + dificultadActual.getNombre());
    }
    
    public static int calcularDanio(int danioBase) {
        return (int) Math.ceil(danioBase * dificultadActual.getMultiplicadorDanio());
    }
    
    public static long calcularTiempo(long tiempoBase) {
        return (long) (tiempoBase * dificultadActual.getMultiplicadorTiempo());
    }
    
    public static double calcularVelocidad(double velocidadBase) {
        return velocidadBase * dificultadActual.getMultiplicadorVelocidad();
    }
    
    public static int calcularPuntos(int puntosBase) {
        return (int) Math.round(puntosBase * dificultadActual.getBonusPuntos());
    }
    
}
