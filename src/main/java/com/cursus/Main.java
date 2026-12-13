package com.cursus;
import com.cursus.ui.CursusApp;
import javafx.application.Application;


/**
 * Punto de entrada de la aplicación Cursus.
 * <p>
 * Es una clase independiente de {@link CursusApp} para poder ejecutar la aplicación
 * desde el jar empaquetado.
 *
 * @author Antonio Tienda Díaz
 * @version 3.0
 */
public class Main {

    /**
     * Activa el modo experimental de Byte Buddy (necesario para que Hibernate funcione
     * con Java 27) y arranca la interfaz JavaFX.
     *
     * @param args argumentos de la línea de órdenes, que se pasan a JavaFX
     */


    public static void main(String[] args) {

        System.setProperty("net.bytebuddy.experimental", "true");
        Application.launch(CursusApp.class, args);
    }
}
