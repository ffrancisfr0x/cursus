package com.cursus;
import com.cursus.ui.CursusApp;
import javafx.application.Application;
public class Main {
    public static void main(String[] args) {

        System.setProperty("net.bytebuddy.experimental", "true");
        Application.launch(CursusApp.class, args);
    }
}
