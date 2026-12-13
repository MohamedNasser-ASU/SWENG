package GUI.CODE;

/**
 * Starts the app without needing the JavaFX VM options.
 * Java refuses to start a class that extends Application directly when JavaFX is only on the
 * classpath, so run this class instead of MainFX if you see "JavaFX runtime components are missing".
 */
public class Launcher {
    public static void main(String[] args) {
        MainFX.main(args);
    }
}
