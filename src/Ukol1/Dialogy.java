package Ukol1;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public final class Dialogy {
    private Dialogy() {
    }

    public static void zobrazChybu(String nadpis, String zprava) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Správa uživatelů");
        alert.setHeaderText(nadpis);
        alert.setContentText(zprava == null || zprava.isBlank() ? "Nedošlo k žádné další informaci." : zprava);
        alert.showAndWait();
    }

    public static boolean potvrdOdebrani(Uzivatel uzivatel) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Odebrat uživatele");
        alert.setHeaderText("Opravdu chcete uživatele odebrat?");
        alert.setContentText(uzivatel.name() + " (ID " + uzivatel.id() + ")");
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }
}
