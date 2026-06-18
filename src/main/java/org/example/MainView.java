package org.example;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainView {

    private final List<Equation> equations = MathLogic.getEquations();
    private final ComboBox<String> eqComboBox = new ComboBox<>();
    private final TextField x0Field = new TextField("0.0");
    private final TextField y0Field = new TextField("1.0");
    private final TextField xnField = new TextField("1.0");
    private final TextField hField = new TextField("0.1");
    private final TextField epsField = new TextField("0.1");

    private final ObservableList<ResultRow> resultsList = FXCollections.observableArrayList();
    private final ObservableList<ErrorInfo> errorList = FXCollections.observableArrayList();

    private List<Point> currentExactPts = new ArrayList<>();
    private List<Point> currentEulerPts = new ArrayList<>();
    private List<Point> currentRk4Pts = new ArrayList<>();
    private List<Point> currentMilnePts = new ArrayList<>();

    private final LineChart<Number, Number> lineChart;
    private final BorderPane root;

    // Чекбоксы для управления видимостью графиков
    private final CheckBox exactCheckBox = new CheckBox("Точное решение");
    private final CheckBox eulerCheckBox = new CheckBox("Модиф. Эйлер");
    private final CheckBox rk4CheckBox = new CheckBox("Рунге-Кутта 4");
    private final CheckBox milneCheckBox = new CheckBox("Метод Милна");

    // Цвета для графиков
    private static final String COLOR_EXACT = "#000000";
    private static final String COLOR_EULER = "#E53935";
    private static final String COLOR_RK4 = "#1E88E5";
    private static final String COLOR_MILNE = "#4CAF50";

    private static final String BG_MAIN = "#FFF0E0";
    private static final String BG_PANEL = "#FFE8D0";
    private static final String BG_WHITE = "#FFFFFF";
    private static final String PEACH = "#FFB07C";
    private static final String PEACH_DARK = "#E8925A";
    private static final String PEACH_LIGHT = "#FFD4B8";
    private static final String TEXT_DARK = "#5D4037";
    private static final String TEXT_MEDIUM = "#8D6E63";
    private static final String TEXT_LIGHT = "#A1887F";

    public MainView() {
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();

        xAxis.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-tick-label-fill: " + TEXT_DARK + ";");
        yAxis.setStyle("-fx-text-fill: " + TEXT_DARK + "; -fx-tick-label-fill: " + TEXT_DARK + ";");

        lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setAnimated(false);
        lineChart.setCreateSymbols(true);
        lineChart.setStyle(
                "-fx-background-color: " + BG_WHITE + ";" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;"
        );
        VBox.setVgrow(lineChart, Priority.ALWAYS);

        initCheckboxes();
        root = createRoot();
    }

    private void initCheckboxes() {
        exactCheckBox.setSelected(true);
        eulerCheckBox.setSelected(true);
        rk4CheckBox.setSelected(true);
        milneCheckBox.setSelected(true);

        String cbStyle = "-fx-text-fill: " + TEXT_DARK + "; -fx-font-size: 13; -fx-cursor: hand;";

        // Устанавливаем стиль с цветным индикатором для каждого чекбокса
        exactCheckBox.setStyle(cbStyle + " -fx-mark-color: " + COLOR_EXACT + ";");
        eulerCheckBox.setStyle(cbStyle + " -fx-mark-color: " + COLOR_EULER + ";");
        rk4CheckBox.setStyle(cbStyle + " -fx-mark-color: " + COLOR_RK4 + ";");
        milneCheckBox.setStyle(cbStyle + " -fx-mark-color: " + COLOR_MILNE + ";");

        // Добавляем обработчики для обновления видимости
        exactCheckBox.setOnAction(e -> updateSeriesVisibility());
        eulerCheckBox.setOnAction(e -> updateSeriesVisibility());
        rk4CheckBox.setOnAction(e -> updateSeriesVisibility());
        milneCheckBox.setOnAction(e -> updateSeriesVisibility());
    }

    private BorderPane createRoot() {
        BorderPane root = new BorderPane();
        root.setPrefWidth(1300.0);
        root.setPrefHeight(750.0);
        root.setPadding(new javafx.geometry.Insets(15));
        root.setStyle("-fx-background-color: " + BG_MAIN + ";");

        root.setLeft(createLeftPanel());
        root.setCenter(createCenterPanel());

        return root;
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(12.0);
        leftPanel.setPrefWidth(320.0);
        leftPanel.setPadding(new javafx.geometry.Insets(20));
        leftPanel.setStyle(
                "-fx-background-color: " + BG_WHITE + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255, 176, 124, 0.15), 10, 0, 0, 2);"
        );

        Label titleLabel = new Label("Параметры ОДУ");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(javafx.scene.paint.Color.web(TEXT_DARK));
        leftPanel.getChildren().add(titleLabel);

        Separator separator1 = new Separator();
        separator1.setStyle("-fx-background-color: " + PEACH + "; -fx-pref-height: 1.5;");
        leftPanel.getChildren().add(separator1);

        Label label2 = new Label("Уравнение");
        label2.setFont(Font.font("System", FontWeight.MEDIUM, 13));
        label2.setTextFill(javafx.scene.paint.Color.web(TEXT_MEDIUM));
        leftPanel.getChildren().add(label2);

        eqComboBox.setStyle(
                "-fx-background-color: " + BG_MAIN + ";" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8;" +
                        "-fx-font-size: 13;" +
                        "-fx-text-fill: " + TEXT_DARK + ";"
        );
        eqComboBox.setItems(FXCollections.observableArrayList(
                equations.stream().map(Equation::getName).toList()
        ));
        eqComboBox.setValue(equations.get(0).getName());
        leftPanel.getChildren().add(eqComboBox);

        GridPane grid = new GridPane();
        grid.setHgap(10.0);
        grid.setVgap(8.0);
        grid.setPadding(new javafx.geometry.Insets(5, 0, 5, 0));

        String labelStyle = "-fx-text-fill: " + TEXT_DARK + "; -fx-font-weight: bold; -fx-font-size: 13;";
        String fieldStyle =
                "-fx-background-color: " + BG_MAIN + ";" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8;" +
                        "-fx-font-size: 13;" +
                        "-fx-pref-height: 32;" +
                        "-fx-text-fill: " + TEXT_DARK + ";";

        Label x0Label = new Label("x0");
        x0Label.setStyle(labelStyle);
        x0Field.setStyle(fieldStyle);

        Label y0Label = new Label("y0");
        y0Label.setStyle(labelStyle);
        y0Field.setStyle(fieldStyle);

        Label xnLabel = new Label("xn");
        xnLabel.setStyle(labelStyle);
        xnField.setStyle(fieldStyle);

        Label hLabel = new Label("Шаг h");
        hLabel.setStyle(labelStyle);
        hField.setStyle(fieldStyle);

        Label epsLabel = new Label("Точность ε");
        epsLabel.setStyle(labelStyle);
        epsField.setStyle(fieldStyle);

        grid.addRow(0, x0Label, x0Field);
        grid.addRow(1, y0Label, y0Field);
        grid.addRow(2, xnLabel, xnField);
        grid.addRow(3, hLabel, hField);
        grid.addRow(4, epsLabel, epsField);

        leftPanel.getChildren().add(grid);

        Separator separator2 = new Separator();
        separator2.setStyle("-fx-background-color: " + PEACH + "; -fx-pref-height: 1.5;");
        leftPanel.getChildren().add(separator2);

        Button calcButton = new Button("Рассчитать");
        calcButton.setMaxWidth(Double.MAX_VALUE);
        calcButton.setPrefHeight(40);
        calcButton.setStyle(
                "-fx-font-size: 15; -fx-font-weight: bold; " +
                        "-fx-background-color: " + PEACH + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-border-radius: 8; -fx-background-radius: 8; " +
                        "-fx-cursor: hand;"
        );
        calcButton.setOnMouseEntered(e ->
                calcButton.setStyle(
                        "-fx-font-size: 15; -fx-font-weight: bold; " +
                                "-fx-background-color: " + PEACH_DARK + "; " +
                                "-fx-text-fill: white; " +
                                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                                "-fx-cursor: hand;"
                )
        );
        calcButton.setOnMouseExited(e ->
                calcButton.setStyle(
                        "-fx-font-size: 15; -fx-font-weight: bold; " +
                                "-fx-background-color: " + PEACH + "; " +
                                "-fx-text-fill: white; " +
                                "-fx-border-radius: 8; -fx-background-radius: 8; " +
                                "-fx-cursor: hand;"
                )
        );
        calcButton.setOnAction(e -> calculate());
        leftPanel.getChildren().add(calcButton);

        return leftPanel;
    }

    private SplitPane createCenterPanel() {
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.VERTICAL);
        splitPane.setStyle("-fx-background-color: transparent;");
        splitPane.setDividerPositions(0.7);

        // Основная область с графиком и чекбоксами
        HBox chartAndChecks = new HBox(12.0);
        chartAndChecks.setPadding(new javafx.geometry.Insets(5));
        HBox.setHgrow(chartAndChecks, Priority.ALWAYS);

        VBox chartContainer = new VBox();
        chartContainer.setPadding(new javafx.geometry.Insets(5));
        chartContainer.setStyle("-fx-background-color: transparent;");
        HBox.setHgrow(chartContainer, Priority.ALWAYS);
        VBox.setVgrow(lineChart, Priority.ALWAYS);
        chartContainer.getChildren().add(lineChart);

        // Панель с чекбоксами для управления графиками
        VBox checksBox = createChartChecksPanel();
        checksBox.setPrefWidth(200);

        chartAndChecks.getChildren().addAll(chartContainer, checksBox);

        // Нижняя панель с таблицами
        VBox tableContainer = new VBox();
        tableContainer.setPadding(new javafx.geometry.Insets(5));
        tableContainer.setPrefHeight(250.0);
        tableContainer.setStyle("-fx-background-color: transparent;");

        HBox tablesBox = new HBox(15.0);
        tablesBox.setPadding(new javafx.geometry.Insets(5));

        VBox resultsBox = createResultsTable();
        HBox.setHgrow(resultsBox, Priority.ALWAYS);

        VBox errorsBox = createErrorsTable();
        errorsBox.setPrefWidth(350.0);

        tablesBox.getChildren().addAll(resultsBox, errorsBox);
        tableContainer.getChildren().add(tablesBox);

        splitPane.getItems().addAll(chartAndChecks, tableContainer);
        return splitPane;
    }

    private VBox createChartChecksPanel() {
        VBox box = new VBox(12.0);
        box.setPadding(new javafx.geometry.Insets(15));
        box.setStyle(
                "-fx-background-color: " + BG_WHITE + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255, 176, 124, 0.15), 10, 0, 0, 2);"
        );

        Label label = new Label("Отображение графиков");
        label.setFont(Font.font("System", FontWeight.BOLD, 15));
        label.setTextFill(javafx.scene.paint.Color.web(TEXT_DARK));
        box.getChildren().add(label);

        // Создаем панель для каждого чекбокса с цветным индикатором
        VBox checkBoxesContainer = new VBox(8.0);
        checkBoxesContainer.setPadding(new javafx.geometry.Insets(5, 0, 0, 0));

        checkBoxesContainer.getChildren().addAll(
                createColoredCheckBox(exactCheckBox, COLOR_EXACT),
                createColoredCheckBox(eulerCheckBox, COLOR_EULER),
                createColoredCheckBox(rk4CheckBox, COLOR_RK4),
                createColoredCheckBox(milneCheckBox, COLOR_MILNE)
        );

        box.getChildren().add(checkBoxesContainer);

        // Кнопка для переключения всех графиков
        Button toggleAllButton = new Button("Показать все");
        toggleAllButton.setMaxWidth(Double.MAX_VALUE);
        toggleAllButton.setStyle(
                "-fx-background-color: " + PEACH + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 6;" +
                        "-fx-cursor: hand;"
        );
        toggleAllButton.setOnMouseEntered(e ->
                toggleAllButton.setStyle(
                        "-fx-background-color: " + PEACH_DARK + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-border-radius: 6;" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 6;" +
                                "-fx-cursor: hand;"
                )
        );
        toggleAllButton.setOnMouseExited(e ->
                toggleAllButton.setStyle(
                        "-fx-background-color: " + PEACH + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-border-radius: 6;" +
                                "-fx-background-radius: 6;" +
                                "-fx-padding: 6;" +
                                "-fx-cursor: hand;"
                )
        );
        toggleAllButton.setOnAction(e -> {
            boolean allSelected = exactCheckBox.isSelected() && eulerCheckBox.isSelected() &&
                    rk4CheckBox.isSelected() && milneCheckBox.isSelected();

            boolean newState = !allSelected;
            exactCheckBox.setSelected(newState);
            eulerCheckBox.setSelected(newState);
            rk4CheckBox.setSelected(newState);
            milneCheckBox.setSelected(newState);

            updateSeriesVisibility();

            toggleAllButton.setText(newState ? "Скрыть все" : "Показать все");
        });

        box.getChildren().add(toggleAllButton);

        return box;
    }

    private HBox createColoredCheckBox(CheckBox checkBox, String color) {
        HBox container = new HBox(8.0);
        container.setAlignment(Pos.CENTER_LEFT);

        // Цветной индикатор
        Region colorIndicator = new Region();
        colorIndicator.setPrefSize(16, 16);
        colorIndicator.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-border-radius: 3;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border-color: " + TEXT_LIGHT + ";" +
                        "-fx-border-width: 1;"
        );

        container.getChildren().addAll(colorIndicator, checkBox);
        return container;
    }

    private VBox createResultsTable() {
        VBox box = new VBox(8.0);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setPadding(new javafx.geometry.Insets(15));
        box.setStyle(
                "-fx-background-color: " + BG_WHITE + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255, 176, 124, 0.15), 10, 0, 0, 2);"
        );

        Label label = new Label("Таблица значений");
        label.setFont(Font.font("System", FontWeight.BOLD, 15));
        label.setTextFill(javafx.scene.paint.Color.web(TEXT_DARK));
        box.getChildren().add(label);

        TableView<ResultRow> tableView = new TableView<>(resultsList);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        tableView.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        TableColumn<ResultRow, Double> xCol = new TableColumn<>("x");
        xCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getX()).asObject());
        xCol.setCellFactory(col -> createDoubleCell("%.4f"));

        TableColumn<ResultRow, Double> exactCol = new TableColumn<>("Точное");
        exactCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getExact()).asObject());
        exactCol.setCellFactory(col -> createDoubleCell("%.6f"));

        TableColumn<ResultRow, Double> eulerCol = new TableColumn<>("Эйлер");
        eulerCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getEuler()).asObject());
        eulerCol.setCellFactory(col -> createDoubleCell("%.6f"));

        TableColumn<ResultRow, Double> rk4Col = new TableColumn<>("Рунге-Кутта");
        rk4Col.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getRk4()).asObject());
        rk4Col.setCellFactory(col -> createDoubleCell("%.6f"));

        TableColumn<ResultRow, Double> milneCol = new TableColumn<>("Милн");
        milneCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getMilne()).asObject());
        milneCol.setCellFactory(col -> new TableCell<ResultRow, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else if (Double.isNaN(item)) {
                    setText("-");
                } else {
                    setText(String.format("%.6f", item));
                }
            }
        });

        tableView.getColumns().addAll(xCol, exactCol, eulerCol, rk4Col, milneCol);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        box.getChildren().add(tableView);
        return box;
    }

    private VBox createErrorsTable() {
        VBox box = new VBox(8.0);
        box.setPrefWidth(350.0);
        box.setPadding(new javafx.geometry.Insets(15));
        box.setStyle(
                "-fx-background-color: " + BG_WHITE + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255, 176, 124, 0.15), 10, 0, 0, 2);"
        );

        Label label = new Label("Оценка погрешности");
        label.setFont(Font.font("System", FontWeight.BOLD, 15));
        label.setTextFill(javafx.scene.paint.Color.web(TEXT_DARK));
        box.getChildren().add(label);

        TableView<ErrorInfo> tableView = new TableView<>(errorList);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        tableView.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        TableColumn<ErrorInfo, String> methodCol = new TableColumn<>("Метод");
        methodCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getMethod()));
        methodCol.setPrefWidth(100);

        TableColumn<ErrorInfo, String> errorCol = new TableColumn<>("Погрешность");
        errorCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getErrorStr()));
        errorCol.setPrefWidth(100);

        TableColumn<ErrorInfo, String> criteriaCol = new TableColumn<>("Критерий");
        criteriaCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCriteria()));
        criteriaCol.setPrefWidth(130);

        tableView.getColumns().addAll(methodCol, errorCol, criteriaCol);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        box.getChildren().add(tableView);
        return box;
    }

    private TableCell<ResultRow, Double> createDoubleCell(String format) {
        return new TableCell<ResultRow, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format(format, item));
                }
            }
        };
    }

    private void calculate() {
        double x0 = parseDouble(x0Field.getText(), 0.0);
        double y0 = parseDouble(y0Field.getText(), 1.0);
        double xn = parseDouble(xnField.getText(), 1.0);
        double eps = parseDouble(epsField.getText(), 0.001);
        double hInput = parseDouble(hField.getText(), 0.1);

        Equation eq = equations.stream()
                .filter(e -> e.getName().equals(eqComboBox.getValue()))
                .findFirst()
                .orElse(equations.get(0));

        double h = hInput;
        int refinements = 0;
        final int maxRefinements = 20;

        List<Point> eulerPts = new ArrayList<>();
        List<Point> rk4Pts = new ArrayList<>();
        List<Point> milnePts = new ArrayList<>();

        double eulerError = 0.0;
        double rk4Error = 0.0;
        double milneError = 0.0;

        while (refinements <= maxRefinements) {
            eulerPts = MathLogic.eulerImproved(eq.getF(), x0, y0, xn, h);
            rk4Pts = MathLogic.rungeKutta4(eq.getF(), x0, y0, xn, h);
            milnePts = MathLogic.milne(eq.getF(), x0, y0, xn, h, eps);

            List<Point> eulerPtsH2 = MathLogic.eulerImproved(eq.getF(), x0, y0, xn, h / 2.0);
            List<Point> rk4PtsH2 = MathLogic.rungeKutta4(eq.getF(), x0, y0, xn, h / 2.0);

            eulerError = MathLogic.calculateRungeError(eulerPts, eulerPtsH2, 2);
            rk4Error = MathLogic.calculateRungeError(rk4Pts, rk4PtsH2, 4);
            milneError = MathLogic.calculateExactError(milnePts, eq, x0, y0);

            if (eulerError <= eps && rk4Error <= eps && milneError <= eps) {
                break;
            }

            if (refinements == maxRefinements) {
                break;
            }

            h /= 2.0;
            refinements++;
        }

        if (refinements > 0) {
            showWarning(
                    "Шаг автоматически уменьшен",
                    "Исходный шаг h = " + hInput + " не обеспечил точность " + eps + "\n" +
                            "Шаг был успешно уменьшен в " + (int) Math.pow(2.0, refinements) + " раз\n" +
                            "Текущий рабочий шаг: " + h + "\n" +
                            "Количество делений сетки: " + refinements
            );

            hField.setText(String.format(Locale.US, "%.6f", h));
        }

        currentExactPts = MathLogic.exactSolution(eq, x0, y0, xn, h);
        currentEulerPts = eulerPts;
        currentRk4Pts = rk4Pts;
        currentMilnePts = milnePts;

        resultsList.clear();
        for (int i = 0; i < eulerPts.size(); i++) {
            double currX = eulerPts.get(i).getX();
            double exactY = eq.getExact().apply(currX, x0, y0);
            double eulerY = eulerPts.get(i).getY();
            double rk4Y = i < rk4Pts.size() ? rk4Pts.get(i).getY() : Double.NaN;
            double milneY = i < milnePts.size() ? milnePts.get(i).getY() : Double.NaN;

            resultsList.add(new ResultRow(currX, exactY, eulerY, rk4Y, milneY));
        }

        errorList.clear();
        errorList.add(new ErrorInfo("Модиф. Эйлер", formatError(eulerError), "Правило Рунге (p=2)"));
        errorList.add(new ErrorInfo("Рунге-Кутта 4", formatError(rk4Error), "Правило Рунге (p=4)"));
        errorList.add(new ErrorInfo("Метод Милна", formatError(milneError), "Точное решение"));

        renderChart();
        updateSeriesVisibility();
    }

    private void renderChart() {
        lineChart.getData().clear();

        addSeriesToChart("Точное решение", currentExactPts, COLOR_EXACT, 0);
        addSeriesToChart("Модиф. Эйлер", currentEulerPts, COLOR_EULER, 1);
        addSeriesToChart("Рунге-Кутта 4", currentRk4Pts, COLOR_RK4, 2);
        addSeriesToChart("Метод Милна", currentMilnePts, COLOR_MILNE, 3);
    }

    private void updateSeriesVisibility() {
        // Обновляем видимость серий в соответствии с состоянием чекбоксов
        Platform.runLater(() -> {
            for (int i = 0; i < 4; i++) {
                boolean visible = false;
                switch (i) {
                    case 0 -> visible = exactCheckBox.isSelected();
                    case 1 -> visible = eulerCheckBox.isSelected();
                    case 2 -> visible = rk4CheckBox.isSelected();
                    case 3 -> visible = milneCheckBox.isSelected();
                }
                applySeriesVisibility(i, visible);
            }
        });
    }

    private void applySeriesVisibility(int seriesIndex, boolean visible) {
        Platform.runLater(() -> {
            // Пытаемся найти узлы серии по различным селекторам
            String[] selectors = {
                    ".chart-series-line.series" + seriesIndex,
                    ".chart-line-symbol.series" + seriesIndex,
                    ".default-color" + seriesIndex + ".chart-series-line",
                    ".default-color" + seriesIndex + ".chart-line-symbol",
                    ".series" + seriesIndex
            };

            for (String selector : selectors) {
                lineChart.lookupAll(selector).forEach(node -> {
                    node.setVisible(visible);
                    node.setManaged(visible);
                });
            }
        });
    }

    private void addSeriesToChart(String name, List<Point> points, String color, int index) {
        if (points.isEmpty()) return;

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName(name);

        for (Point p : points) {
            series.getData().add(new XYChart.Data<>(p.getX(), p.getY()));
        }

        lineChart.getData().add(series);

        // Применяем стили к серии
        String indexStr = Integer.toString(index);
        Platform.runLater(() -> {
            lineChart.lookupAll(".series" + indexStr).forEach(node -> {
                if (node.getStyleClass().contains("chart-series-line")) {
                    String dashStyle = name.equals("Точное решение") ? "-fx-stroke-dash-array: 10 5;" : "";
                    node.setStyle("-fx-stroke: " + color + "; -fx-stroke-width: 2.5; " + dashStyle);
                } else if (node.getStyleClass().contains("chart-legend-item-symbol")) {
                    node.setStyle("-fx-background-color: " + color + ";");
                } else if (node.getStyleClass().contains("chart-line-symbol")) {
                    node.setStyle("-fx-background-color: black; -fx-padding: 3px; -fx-background-radius: 5px;");
                }
            });
            updateSeriesVisibility();
        });
    }

    private double parseDouble(String text, double defaultValue) {
        try {
            return Double.parseDouble(text.replace(",", "."));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String formatError(double value) {
        if (value == 0.0) {
            return "0.0";
        } else if (value < 1e-9) {
            return "< 0.0000000001";
        } else if (value < 0.0001) {
            return String.format("%.8f", value);
        } else {
            return String.format("%.6f", value);
        }
    }

    private void showWarning(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setTitle("Предупреждение");
        alert.setHeaderText(header);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
                "-fx-background-color: " + BG_WHITE + ";" +
                        "-fx-border-color: " + PEACH + ";" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;"
        );

        alert.showAndWait();
    }

    public BorderPane getRoot() {
        return root;
    }
}