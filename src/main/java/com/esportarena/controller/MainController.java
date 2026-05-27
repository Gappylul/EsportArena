package com.esportarena.controller;

import com.esportarena.model.Csapat;
import com.esportarena.model.Meccs;
import com.esportarena.util.AdatBetolto;
import com.esportarena.util.JelentesIro;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * A fő képernyő kontrollerje.
 * Összeköti a GUI elemeket az üzleti logikával.
 */
public class MainController implements Initializable {

    @FXML private ComboBox<String> orszagSzuro;
    @FXML private CheckBox csakGyoztesek;
    @FXML private Slider minMeccsSlider;
    @FXML private Label minMeccsLabel;
    @FXML private ListView<Csapat> csapatLista;

    @FXML private Label csapatNevLabel;
    @FXML private Label orszagLabel;
    @FXML private Label meccsekSzamaLabel;
    @FXML private Label nyertLabel;
    @FXML private Label veszitettLabel;
    @FXML private Label atlagLabel;
    @FXML private Label gyozelemLabel;
    @FXML private Label veresegLabel;

    @FXML private TableView<Meccs> meccsTabla;
    @FXML private TableColumn<Meccs, Integer> colMeccsId;
    @FXML private TableColumn<Meccs, String>  colEllenfél;
    @FXML private TableColumn<Meccs, String>  colEredmeny;
    @FXML private TableColumn<Meccs, String>  colStatusz;

    @FXML private Label osszCsapatLabel;
    @FXML private Label osszMeccsLabel;
    @FXML private Label osszNyertLabel;
    @FXML private Label legjobb1Label;

    private List<Csapat> osszesCsapat = new ArrayList<>();
    private ObservableList<Csapat> szurtCsapatok = FXCollections.observableArrayList();
    private ObservableList<Meccs> aktualismeccsek = FXCollections.observableArrayList();

    private static final String CSAPATOK_FAJL = "data/csapatok.txt";
    private static final String MECCSEK_FAJL  = "data/meccsek.txt";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        adatokBetoltese();
        tableViewBeallitasa();
        szurokBeallitasa();
        csapatListaBeallitasa();
        szures();
        osszesitettStatHisszeallitasa();
    }

    private void adatokBetoltese() {
        osszesCsapat = AdatBetolto.csapatokBeolvasasa(CSAPATOK_FAJL);
        AdatBetolto.meccsekBeolvasasa(MECCSEK_FAJL, osszesCsapat);
    }

    private void tableViewBeallitasa() {
        // MeccsID oszlop
        colMeccsId.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getMeccsId()).asObject());

        // Ellenfél oszlop
        colEllenfél.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEllenfelNeve()));

        // Eredmény oszlop (pl. "16 - 9")
        colEredmeny.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEredmeny()));

        // Státusz oszlop – color coding cellgyárral
        colStatusz.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatusz()));

        // forrás: https://docs.oracle.com/javase/8/javafx/api/javafx/scene/control/TableCell.html
        colStatusz.setCellFactory(col -> new TableCell<Meccs, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("cell-gyozelem", "cell-vereseg", "cell-dontetlet");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    if (item.equals("Győzelem"))   getStyleClass().add("cell-gyozelem");
                    else if (item.equals("Vereség")) getStyleClass().add("cell-vereseg");
                    else                             getStyleClass().add("cell-dontetlet");
                }
            }
        });

        meccsTabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        meccsTabla.setItems(aktualismeccsek);
        meccsTabla.setPlaceholder(new Label("Válasszon csapatot a listából!"));
    }

    private void szurokBeallitasa() {
        List<String> orszagok = osszesCsapat.stream()
                .map(Csapat::getOrszag)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        orszagok.add(0, "Összes ország");
        orszagSzuro.setItems(FXCollections.observableArrayList(orszagok));
        orszagSzuro.getSelectionModel().selectFirst();
        orszagSzuro.setOnAction(e -> szures());

        csakGyoztesek.setOnAction(e -> szures());

        int maxMeccs = osszesCsapat.stream()
                .mapToInt(c -> c.getMeccsek().size())
                .max()
                .orElse(5);
        minMeccsSlider.setMin(0);
        minMeccsSlider.setMax(maxMeccs);
        minMeccsSlider.setValue(0);
        minMeccsSlider.setMajorTickUnit(1);
        minMeccsSlider.setMinorTickCount(0);
        minMeccsSlider.setSnapToTicks(true);
        minMeccsSlider.setShowTickLabels(true);
        minMeccsLabel.setText("Min. meccsek: 0");
        minMeccsSlider.valueProperty().addListener((obs, oldV, newV) -> {
            int val = newV.intValue();
            minMeccsLabel.setText("Min. meccsek: " + val);
            szures();
        });
    }

    private void csapatListaBeallitasa() {
        csapatLista.setItems(szurtCsapatok);
        csapatLista.setCellFactory(lv -> new ListCell<Csapat>() {
            @Override
            protected void updateItem(Csapat item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item.getCsapatNev() + "\n     " + item.getOrszag());
                    setStyle("-fx-padding: 6 10 6 10;");
                }
            }
        });

        csapatLista.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldV, newV) -> csapatKijelolve(newV));
    }

    @FXML
    private void szures() {
        String valasztottOrszag = orszagSzuro.getValue();
        boolean csakNyero = csakGyoztesek.isSelected();
        int minMeccs = (int) minMeccsSlider.getValue();

        List<Csapat> eredmeny = osszesCsapat.stream()
                .filter(cs -> valasztottOrszag == null
                        || valasztottOrszag.equals("Összes ország")
                        || cs.getOrszag().equals(valasztottOrszag))
                .filter(cs -> !csakNyero || cs.getNyertMeccsek() > cs.getVeszitettMeccsek())
                .filter(cs -> cs.getMeccsek().size() >= minMeccs)
                .collect(Collectors.toList());

        szurtCsapatok.setAll(eredmeny);
        osszesitettStatHisszeallitasa();

        csapatNevLabel.setText("—");
        orszagLabel.setText("—");
        meccsekSzamaLabel.setText("—");
        nyertLabel.setText("—");
        veszitettLabel.setText("—");
        atlagLabel.setText("—");
        gyozelemLabel.setText("—");
        veresegLabel.setText("—");
        aktualismeccsek.clear();
    }

    private void csapatKijelolve(Csapat csapat) {
        if (csapat == null) return;

        csapatNevLabel.setText(csapat.getCsapatNev());
        orszagLabel.setText("  " + csapat.getOrszag());
        meccsekSzamaLabel.setText(String.valueOf(csapat.getMeccsek().size()));
        nyertLabel.setText(csapat.getNyertMeccsek() + " meccs");
        veszitettLabel.setText(csapat.getVeszitettMeccsek() + " meccs");
        atlagLabel.setText(String.format("%.2f pont/meccs", csapat.getAtlagosPontszerzes()));

        Meccs gyozelem = csapat.getLegnagyobbGyozelem();
        gyozelemLabel.setText(gyozelem != null
                ? "vs " + gyozelem.getEllenfelNeve() + "  [" + gyozelem.getEredmeny() + "] +" + gyozelem.getPontkülonbseg()
                : "Nincs győzelem");

        Meccs vereseg = csapat.getLegnagyobbVereseg();
        veresegLabel.setText(vereseg != null
                ? "vs " + vereseg.getEllenfelNeve() + "  [" + vereseg.getEredmeny() + "] " + vereseg.getPontkülonbseg()
                : "Nincs vereség");

        aktualismeccsek.setAll(csapat.getMeccsek());
    }

    private void osszesitettStatHisszeallitasa() {
        int csapatDb = szurtCsapatok.size();
        int osszMeccs = szurtCsapatok.stream().mapToInt(c -> c.getMeccsek().size()).sum();
        int osszNyert = szurtCsapatok.stream().mapToInt(Csapat::getNyertMeccsek).sum();
        Csapat legjobb = szurtCsapatok.stream()
                .max((a, b) -> a.getNyertMeccsek() - b.getNyertMeccsek())
                .orElse(null);

        osszCsapatLabel.setText(String.valueOf(csapatDb));
        osszMeccsLabel.setText(String.valueOf(osszMeccs));
        osszNyertLabel.setText(String.valueOf(osszNyert));
        legjobb1Label.setText(legjobb != null ? legjobb.getCsapatNev() + " (" + legjobb.getNyertMeccsek() + " gy.)" : "—");
    }

    @FXML
    private void napiJelentesGeneralas() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Napi Jelentés mentése");
        fc.setInitialFileName("napi_jelentes.txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Szövegfájl (*.txt)", "*.txt"));
        Stage stage = (Stage) csapatLista.getScene().getWindow();
        File fajl = fc.showSaveDialog(stage);
        if (fajl != null) {
            JelentesIro.nApiJelentesIras(szurtCsapatok, fajl.getAbsolutePath());
            mutatAlert("Siker", "A napi jelentés sikeresen mentve:\n" + fajl.getAbsolutePath(), Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void csapatExport() {
        Csapat kivalasztott = csapatLista.getSelectionModel().getSelectedItem();
        if (kivalasztott == null) {
            mutatAlert("Figyelem", "Kérem válasszon ki egy csapatot az exportáláshoz!", Alert.AlertType.WARNING);
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Csapat Export mentése");
        fc.setInitialFileName(kivalasztott.getCsapatNev().replace(" ", "_") + "_export.txt");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Szövegfájl (*.txt)", "*.txt"));
        Stage stage = (Stage) csapatLista.getScene().getWindow();
        File fajl = fc.showSaveDialog(stage);
        if (fajl != null) {
            JelentesIro.csapatExportIras(kivalasztott, fajl.getAbsolutePath());
            mutatAlert("Siker", "Az export sikeresen mentve:\n" + fajl.getAbsolutePath(), Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void szurokVisszaallitasa() {
        orszagSzuro.getSelectionModel().selectFirst();
        csakGyoztesek.setSelected(false);
        minMeccsSlider.setValue(0);
        szures();
    }

    private void mutatAlert(String cim, String uzenet, Alert.AlertType tipus) {
        Alert alert = new Alert(tipus);
        alert.setTitle(cim);
        alert.setHeaderText(null);
        alert.setContentText(uzenet);
        alert.showAndWait();
    }
}