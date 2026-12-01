package com.surviveai.ui;

import javafx.application.Application;

/** Plain main class (does not extend Application) so the app also starts from a classpath/fat-jar launch. */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
