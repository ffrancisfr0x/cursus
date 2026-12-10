package com.cursus;

import com.cursus.ui.CursusApp;
import javafx.application.Application;

/**
 * Punto de entrada de Cursus. Arranca la aplicación JavaFX.
 * <p>
 * Es una clase aparte de {@link CursusApp} para que el {@code .jar} empaquetado
 * se pueda ejecutar con {@code java -jar} sin configurar módulos de JavaFX.
 */
public class Main {

    /**
     * Arranca la aplicación.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        // Hibernate usa Byte Buddy, que aún no reconoce Java 27 como versión estable.
        // Hay que activarlo antes de que se cargue ninguna clase de Hibernate.
        System.setProperty("net.bytebuddy.experimental", "true");
        Application.launch(CursusApp.class, args);
    }
}
