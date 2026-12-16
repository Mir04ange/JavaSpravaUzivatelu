package Ukol1;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Aplikace extends Application {
    private final ExecutorService executor = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "uzivatele-worker");
        thread.setDaemon(true);
        return thread;
    });

    @Override
    public void start(Stage stage) {
        stage.setTitle("Správa uživatelů");
        stage.setMinWidth(680);
        stage.setMinHeight(480);
        VBox nacitani = new VBox(14, new ProgressIndicator(), new Label("Načítám uživatele…"));
        nacitani.setStyle("-fx-alignment: center;");
        stage.setScene(new Scene(new StackPane(nacitani), 820, 560));
        stage.show();

        Task<UzivatelSluzba> nacteni = new Task<>() {
            @Override
            protected UzivatelSluzba call() throws IOException {
                return new UzivatelSluzba(new UzivatelRepository());
            }
        };
        nacteni.setOnSucceeded(event -> stage.setScene(
                new Scene(new UzivateleObrazovka(nacteni.getValue(), executor), 900, 620)));
        nacteni.setOnFailed(event -> {
            Throwable chyba = nacteni.getException();
            Dialogy.zobrazChybu("Data se nepodařilo načíst",
                    chyba == null ? "Neznámá chyba." : chyba.getMessage());
            stage.close();
        });
        executor.execute(nacteni);
    }

    @Override
    public void stop() {
        executor.shutdownNow();
    }
}
