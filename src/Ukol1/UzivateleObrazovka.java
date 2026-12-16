package Ukol1;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;

public class UzivateleObrazovka extends BorderPane {
    private final UzivatelSluzba sluzba;
    private final Executor executor;
    private final ObservableList<Uzivatel> uzivatele = FXCollections.observableArrayList();
    private final FilteredList<Uzivatel> filtrovani = new FilteredList<>(uzivatele, uzivatel -> true);
    private final TableView<Uzivatel> tabulka = new TableView<>();
    private final TextField hledani = new TextField();
    private final Label stav = new Label();
    private final Button pridat = new Button("Přidat uživatele");
    private final Button odebrat = new Button("Odebrat");
    private final List<Node> priPraciZakazat = new ArrayList<>();

    public UzivateleObrazovka(UzivatelSluzba sluzba, Executor executor) {
        this.sluzba = sluzba;
        this.executor = executor;
        uzivatele.setAll(sluzba.vsichni());

        vytvorHlavu();
        vytvorTabulku();
        vytvorPaticku();
        nastavAkce();
        nastavStyl();
        obnovStav();
    }

    private void vytvorHlavu() {
        Label nadpis = new Label("Správa uživatelů");
        nadpis.getStyleClass().add("page-title");
        Label popis = new Label("Přehled a správa uživatelských účtů");
        popis.getStyleClass().add("muted");

        hledani.setPromptText("Hledat podle jména nebo ID…");
        hledani.textProperty().addListener((observable, stare, nove) -> {
            String dotaz = nove == null ? "" : nove.strip().toLowerCase(Locale.ROOT);
            filtrovani.setPredicate(uzivatel -> dotaz.isEmpty()
                    || uzivatel.name().toLowerCase(Locale.ROOT).contains(dotaz)
                    || Integer.toString(uzivatel.id()).contains(dotaz));
            obnovStav();
        });

        HBox radek = new HBox(12, hledani, pridat);
        radek.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(hledani, Priority.ALWAYS);
        pridat.getStyleClass().add("primary-button");
        VBox hlavicka = new VBox(8, nadpis, popis, radek);
        hlavicka.setPadding(new Insets(24, 28, 18, 28));
        setTop(hlavicka);
        priPraciZakazat.addAll(List.of(hledani, pridat));
    }

    private void vytvorTabulku() {
        TableColumn<Uzivatel, Number> id = new TableColumn<>("ID");
        id.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyIntegerWrapper(data.getValue().id()));
        id.setMaxWidth(110);
        id.setPrefWidth(90);

        TableColumn<Uzivatel, String> jmeno = new TableColumn<>("Jméno");
        jmeno.setCellValueFactory(data ->
                new javafx.beans.property.ReadOnlyStringWrapper(data.getValue().name()));
        jmeno.setPrefWidth(500);
        jmeno.setSortable(true);

        tabulka.getColumns().setAll(id, jmeno);
        tabulka.setPlaceholder(new Label("Zatím tu nejsou žádní uživatelé."));
        tabulka.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        SortedList<Uzivatel> serazeni = new SortedList<>(filtrovani);
        serazeni.comparatorProperty().bind(tabulka.comparatorProperty());
        tabulka.setItems(serazeni);
        tabulka.getSelectionModel().selectedItemProperty().addListener(
                (observable, predchozi, vybrany) -> odebrat.setDisable(vybrany == null));

        VBox obal = new VBox(tabulka);
        obal.setPadding(new Insets(0, 28, 0, 28));
        VBox.setVgrow(tabulka, Priority.ALWAYS);
        setCenter(obal);
        priPraciZakazat.add(tabulka);
    }

    private void vytvorPaticku() {
        odebrat.setDisable(true);
        odebrat.getStyleClass().add("danger-button");
        stav.getStyleClass().add("muted");
        HBox paticka = new HBox(12, stav, odebrat);
        paticka.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(stav, Priority.ALWAYS);
        paticka.setPadding(new Insets(18, 28, 24, 28));
        setBottom(paticka);
        priPraciZakazat.add(odebrat);
    }

    private void nastavAkce() {
        pridat.setOnAction(event -> FormularUzivatele.zobraz(getScene().getWindow())
                .ifPresent(vstup -> spustOperaci(() -> {
                    try {
                        return sluzba.pridej(vstup.jmeno(), vstup.heslo());
                    } finally {
                        java.util.Arrays.fill(vstup.heslo(), '\0');
                    }
                }, novy -> {
                    uzivatele.add(novy);
                    tabulka.getSelectionModel().select(novy);
                    tabulka.scrollTo(novy);
                    stav.setText("Uživatel byl přidán.");
                })));

        odebrat.setOnAction(event -> {
            Uzivatel vybrany = tabulka.getSelectionModel().getSelectedItem();
            if (vybrany == null || !Dialogy.potvrdOdebrani(vybrany)) {
                return;
            }
            spustOperaci(() -> {
                if (!sluzba.odeber(vybrany.id())) {
                    throw new IllegalStateException("Uživatel již neexistuje.");
                }
                return vybrany;
            }, odebrany -> {
                uzivatele.remove(odebrany);
                stav.setText("Uživatel byl odebrán.");
            });
        });
    }

    private <T> void spustOperaci(Operace<T> operace,
                                  java.util.function.Consumer<T> poUspechu) {
        nastavZaneprAnost(true);
        stav.setText("Ukládám změny…");
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return operace.spust();
            }
        };
        task.setOnSucceeded(event -> {
            nastavZaneprAnost(false);
            poUspechu.accept(task.getValue());
            obnovStav();
        });
        task.setOnFailed(event -> {
            nastavZaneprAnost(false);
            stav.setText("Operaci se nepodařilo dokončit.");
            Throwable chyba = task.getException();
            Dialogy.zobrazChybu("Operaci se nepodařilo dokončit",
                    chyba == null ? "Neznámá chyba." : chyba.getMessage());
        });
        executor.execute(task);
    }

    private void nastavZaneprAnost(boolean zaneprAnost) {
        priPraciZakazat.forEach(node -> node.setDisable(zaneprAnost));
        if (!zaneprAnost) {
            odebrat.setDisable(tabulka.getSelectionModel().getSelectedItem() == null);
        }
    }

    private void obnovStav() {
        int nalezeno = filtrovani.size();
        stav.setText(nalezeno + (nalezeno == 1 ? " uživatel" : " uživatelů"));
    }

    private void nastavStyl() {
        getStyleClass().add("app-root");
        var stylesheet = getClass().getResource("styles.css");
        if (stylesheet != null) {
            getStylesheets().add(stylesheet.toExternalForm());
        }
    }

    @FunctionalInterface
    private interface Operace<T> {
        T spust() throws Exception;
    }
}
