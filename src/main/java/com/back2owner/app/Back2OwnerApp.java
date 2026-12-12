package com.back2owner.app;
import com.back2owner.controller.Bridge;import com.back2owner.database.Database;import com.back2owner.service.AppService;import javafx.application.Application;import javafx.scene.Scene;import javafx.scene.web.WebView;import javafx.stage.Stage;
public class Back2OwnerApp extends Application {
 @Override public void start(Stage stage){Database.initialize();AppService service=new AppService();WebView web=new WebView();web.setContextMenuEnabled(false);web.getEngine().setJavaScriptEnabled(true);new Bridge(web,service).load(stage);stage.setTitle("Back2Owner · Campus Lost & Found");stage.setMinWidth(820);stage.setMinHeight(650);stage.setWidth(1250);stage.setHeight(850);stage.setScene(new Scene(web,1250,850));stage.show();}
 public static void main(String[] args){launch(args);}
}
