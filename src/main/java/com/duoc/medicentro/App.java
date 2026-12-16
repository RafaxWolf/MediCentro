package com.duoc.medicentro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override public void start(Stage stage) throws Exception {
        FXMLLoader loader=new FXMLLoader(App.class.getResource("main-view.fxml"));
        Scene scene=new Scene(loader.load(),1180,720);
        stage.setTitle("MediCentro | Gestión de despachos"); stage.setMinWidth(980); stage.setMinHeight(620); stage.setScene(scene); stage.show();
    }
}
