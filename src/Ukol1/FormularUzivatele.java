package Ukol1;

import javafx.geometry.Insets;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

import java.util.Optional;

public final class FormularUzivatele {
    private FormularUzivatele() {
    }

    public static Optional<Vstup> zobraz(Window vlastnik) {
        Dialog<Vstup> dialog = new Dialog<>();
        dialog.setTitle("Přidat uživatele");
        dialog.setHeaderText("Zadejte údaje nového uživatele");
        dialog.initOwner(vlastnik);

        TextField jmeno = new TextField();
        jmeno.setPromptText("Jméno uživatele");
        PasswordField heslo = new PasswordField();
        heslo.setPromptText("Alespoň 12 znaků");
        PasswordField potvrzeni = new PasswordField();
        potvrzeni.setPromptText("Zopakujte heslo");

        GridPane formular = new GridPane();
        formular.setHgap(12);
        formular.setVgap(12);
        formular.setPadding(new Insets(12, 0, 0, 0));
        formular.addRow(0, new Label("Jméno"), jmeno);
        formular.addRow(1, new Label("Heslo"), heslo);
        formular.addRow(2, new Label("Potvrzení"), potvrzeni);
        dialog.getDialogPane().setContent(formular);

        ButtonType ulozit = new ButtonType("Přidat", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ulozit, ButtonType.CANCEL);
        dialog.getDialogPane().lookupButton(ulozit).disableProperty()
                .bind(jmeno.textProperty().isEmpty()
                        .or(heslo.textProperty().isEmpty())
                        .or(potvrzeni.textProperty().isEmpty()));
        dialog.getDialogPane().lookupButton(ulozit).addEventFilter(ActionEvent.ACTION, event -> {
            if (!heslo.getText().equals(potvrzeni.getText())) {
                Dialogy.zobrazChybu("Hesla se neshodují", "Zadejte stejné heslo do obou polí.");
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button != ulozit) {
                return null;
            }
            return new Vstup(jmeno.getText(), heslo.getText().toCharArray());
        });
        dialog.setOnHidden(event -> {
            heslo.clear();
            potvrzeni.clear();
        });
        return dialog.showAndWait();
    }

    public record Vstup(String jmeno, char[] heslo) {
        public Vstup {
            if (heslo == null) {
                throw new IllegalArgumentException("Heslo nesmí být null.");
            }
        }
    }
}
