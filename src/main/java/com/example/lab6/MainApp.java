package com.example.lab6;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class MainApp extends Application {

    private final LottoGenerator generator = new LottoGenerator();
    private final AtomicInteger runGroupCounter = new AtomicInteger(1);

    private TextArea logArea;
    private Label finalResultLabel;

    @Override
    public void start(Stage stage) {
        LottoDao.initialize();

        Spinner<Integer> minSpinner = new Spinner<>(0, 100, 0);
        Spinner<Integer> maxSpinner = new Spinner<>(0, 100, 100);
        Spinner<Integer> qtySpinner = new Spinner<>(1, 20, 6);
        Spinner<Integer> runsSpinner = new Spinner<>(1, 5, 1);

        minSpinner.setEditable(true);
        maxSpinner.setEditable(true);
        qtySpinner.setEditable(true);
        runsSpinner.setEditable(true);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Minimum number (0-100):"), 0, 0);
        form.add(minSpinner, 1, 0);

        form.add(new Label("Maximum number (0-100):"), 0, 1);
        form.add(maxSpinner, 1, 1);

        form.add(new Label("Quantity of balls:"), 0, 2);
        form.add(qtySpinner, 1, 2);

        form.add(new Label("Runs (1-5):"), 0, 3);
        form.add(runsSpinner, 1, 3);

        Button generateBtn = new Button("Generate Lotto Numbers");

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(10);

        finalResultLabel = new Label("Your lotto numbers are: ");
        finalResultLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        generateBtn.setOnAction(e -> {
            int min = minSpinner.getValue();
            int max = maxSpinner.getValue();
            int qty = qtySpinner.getValue();
            int runs = runsSpinner.getValue();

            String error = validateInputs(min, max, qty);
            if (error != null) {
                showAlert(error);
                return;
            }

            generateBtn.setDisable(true);
            logArea.clear();
            finalResultLabel.setText("Your lotto numbers are: ");

            int runGroup = runGroupCounter.getAndIncrement();
            runLottoWithThreads(runGroup, min, max, qty, runs, generateBtn);
        });

        Label title = new Label("Quick Pick Lotto");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        VBox root = new VBox(15,
                title,
                form,
                generateBtn,
                new Label("Run log:"),
                logArea,
                finalResultLabel
        );
        root.setPadding(new Insets(20));

        stage.setTitle("Lab 6 - Lotto Generator");
        stage.setScene(new Scene(root, 520, 500));
        stage.show();
    }

    private void runLottoWithThreads(int runGroup, int min, int max, int qty, int runs, Button generateBtn) {
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(runs, 5));
        List<Future<LottoResult>> futures = new ArrayList<>();

        for (int i = 1; i <= runs; i++) {
            final int runIndex = i;

            Callable<LottoResult> task = () -> {
                List<Integer> nums = generator.generateUnique(min, max, qty);
                return new LottoResult(runIndex, nums, LocalDateTime.now());
            };

            futures.add(executor.submit(task));
        }

        Thread collector = new Thread(() -> {
            LottoResult last = null;

            try {
                for (Future<LottoResult> f : futures) {
                    LottoResult result = f.get();

                    LottoDao.insertResult(runGroup, min, max, qty, result);

                    last = result;

                    Platform.runLater(() ->
                            logArea.appendText("Run " + result.getRunIndex() + ": " + result.numbersAsString() + "\n")
                    );
                }

                LottoResult finalLast = last;
                if (finalLast != null) {
                    Platform.runLater(() ->
                            finalResultLabel.setText("Your lotto numbers are: " + finalLast.numbersAsString())
                    );
                }
            } catch (Exception ex) {
                Platform.runLater(() -> showAlert("Thread/DB error: " + ex.getMessage()));
            } finally {
                executor.shutdown();
                Platform.runLater(() -> generateBtn.setDisable(false));
            }
        });

        collector.setDaemon(true);
        collector.start();
    }

    private String validateInputs(int min, int max, int qty) {
        if (min < 0 || min > 100 || max < 0 || max > 100) {
            return "Min and Max must be between 0 and 100.";
        }
        if (min > max) {
            return "Minimum cannot be greater than maximum.";
        }
        int rangeSize = max - min + 1;
        if (qty > rangeSize) {
            return "Quantity cannot be larger than the size of the range.";
        }
        return null;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Input Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
