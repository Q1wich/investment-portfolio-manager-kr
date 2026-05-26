package gui;

import dao.DatabaseManager;
import dao.InvestmentDAO;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.EmailNotifier;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class MainApp extends Application {

    private static final Logger logger = LogManager.getLogger(MainApp.class);

    private TableView<Investment> table;
    private ObservableList<Investment> investmentList;
    private InvestmentDAO dao;

    @Override
    public void start(Stage stage) {
        logger.info("Starting Investment Portfolio GUI");

        DatabaseManager.initializeDatabase();
        dao = new InvestmentDAO();

        investmentList = FXCollections.observableArrayList(dao.getAllInvestments());

        table = new TableView<>();
        table.setPrefHeight(420);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #d0d7de;
                -fx-border-radius: 8;
                -fx-background-radius: 8;
                """);

        TableColumn<Investment, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Investment, String> nameColumn = new TableColumn<>("Назва");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Investment, String> typeColumn = new TableColumn<>("Тип");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<Investment, Double> amountColumn = new TableColumn<>("Сума");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("investmentAmount"));

        TableColumn<Investment, Double> valueColumn = new TableColumn<>("Поточна вартість");
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("currentValue"));

        TableColumn<Investment, Double> profitColumn = new TableColumn<>("Прибуток");
        profitColumn.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().calculateProfit()).asObject()
        );

        TableColumn<Investment, Double> returnColumn = new TableColumn<>("Дохідність %");
        returnColumn.setCellValueFactory(data ->
                new SimpleDoubleProperty(data.getValue().calculateReturnPercentage()).asObject()
        );

        TableColumn<Investment, String> riskColumn = new TableColumn<>("Ризик");
        riskColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRiskLevel().toString())
        );

        TableColumn<Investment, String> detailsColumn = new TableColumn<>("Деталі");
        detailsColumn.setCellValueFactory(data ->
                new SimpleStringProperty(getInvestmentDetails(data.getValue()))
        );

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                typeColumn,
                amountColumn,
                valueColumn,
                profitColumn,
                returnColumn,
                riskColumn,
                detailsColumn
        );

        table.setItems(investmentList);

        String fieldStyle = """
                -fx-background-radius: 8;
                -fx-border-radius: 8;
                -fx-border-color: #cbd5e1;
                -fx-padding: 6;
                -fx-background-color: white;
                """;

        TextField nameField = new TextField();
        nameField.setPromptText("Назва");

        TextField amountField = new TextField();
        amountField.setPromptText("Сума інвестиції");

        TextField valueField = new TextField();
        valueField.setPromptText("Поточна вартість");

        TextField expectedReturnField = new TextField();
        expectedReturnField.setPromptText("Очікувана дохідність");

        TextField investmentDateField = new TextField();
        investmentDateField.setPromptText("Дата YYYY-MM-DD");

        ComboBox<RiskLevel> riskBox = new ComboBox<>();
        riskBox.getItems().addAll(RiskLevel.values());
        riskBox.setPromptText("Ризик");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Stock", "Bond", "Crypto", "RealEstate");
        typeBox.setPromptText("Тип");

        TextField extraField1 = new TextField();
        TextField extraField2 = new TextField();
        TextField extraField3 = new TextField();
        TextField extraField4 = new TextField();
        TextField extraField5 = new TextField();

        extraField1.setPromptText("Поле 1");
        extraField2.setPromptText("Поле 2");
        extraField3.setPromptText("Поле 3");
        extraField4.setPromptText("Поле 4");
        extraField5.setPromptText("Поле 5");

        nameField.setStyle(fieldStyle);
        amountField.setStyle(fieldStyle);
        valueField.setStyle(fieldStyle);
        expectedReturnField.setStyle(fieldStyle);
        investmentDateField.setStyle(fieldStyle);
        extraField1.setStyle(fieldStyle);
        extraField2.setStyle(fieldStyle);
        extraField3.setStyle(fieldStyle);
        extraField4.setStyle(fieldStyle);
        extraField5.setStyle(fieldStyle);
        riskBox.setStyle(fieldStyle);
        typeBox.setStyle(fieldStyle);

        hideExtraFields(extraField1, extraField2, extraField3, extraField4, extraField5);

        typeBox.setOnAction(e -> {
            String type = typeBox.getValue();

            logger.info("Selected investment type in GUI: {}", type);

            if ("Stock".equals(type)) {
                showFields(extraField1, extraField2);
                hideFields(extraField3, extraField4, extraField5);

                extraField1.setPromptText("Ticker");
                extraField2.setPromptText("Dividend Yield");
            } else if ("Bond".equals(type)) {
                showFields(extraField1, extraField2);
                hideFields(extraField3, extraField4, extraField5);

                extraField1.setPromptText("Interest Rate");
                extraField2.setPromptText("Maturity Date YYYY-MM-DD");
            } else if ("Crypto".equals(type)) {
                showFields(extraField1, extraField2);
                hideFields(extraField3, extraField4, extraField5);

                extraField1.setPromptText("Blockchain");
                extraField2.setPromptText("Volatility Index");
            } else if ("RealEstate".equals(type)) {
                showFields(extraField1, extraField2, extraField3, extraField4, extraField5);

                extraField1.setPromptText("Location");
                extraField2.setPromptText("Property Type");
                extraField3.setPromptText("Monthly Rent");
                extraField4.setPromptText("Renovate Cost");
                extraField5.setPromptText("Renovation Years");
            }
        });

        Label totalValueLabel = new Label();
        Label totalProfitLabel = new Label();
        Label totalReturnLabel = new Label();

        HBox summaryBox = new HBox(20,
                totalValueLabel,
                totalProfitLabel,
                totalReturnLabel
        );

        summaryBox.setStyle("""
                -fx-padding: 10;
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-color: #e2e8f0;
                -fx-border-radius: 10;
                -fx-font-weight: bold;
                """);

        Button addButton = new Button("Додати");
        Button deleteButton = new Button("Видалити");
        Button refreshButton = new Button("Оновити");

        ComboBox<String> sortBox = new ComboBox<>();
        sortBox.getItems().addAll(
                "Прибуток",
                "Дохідність",
                "Сума інвестиції",
                "Ризик",
                "Тип"
        );
        sortBox.setPromptText("Сортування");
        sortBox.setStyle(fieldStyle);

        ComboBox<String> sortDirectionBox = new ComboBox<>();
        sortDirectionBox.getItems().addAll(
                "За зростанням",
                "За спаданням"
        );
        sortDirectionBox.setPromptText("Напрям");
        sortDirectionBox.setStyle(fieldStyle);

        Button sortButton = new Button("Сортувати");

        TextField minReturnField = new TextField();
        minReturnField.setPromptText("Min дохідність %");
        minReturnField.setStyle(fieldStyle);

        TextField maxReturnField = new TextField();
        maxReturnField.setPromptText("Max дохідність %");
        maxReturnField.setStyle(fieldStyle);

        Button searchReturnButton = new Button("Пошук за дохідністю");

        ComboBox<RiskLevel> searchRiskBox = new ComboBox<>();
        searchRiskBox.getItems().addAll(RiskLevel.values());
        searchRiskBox.setPromptText("Пошук за ризиком");
        searchRiskBox.setStyle(fieldStyle);

        Button searchRiskButton = new Button("Пошук за ризиком");

        Button resetSearchButton = new Button("Показати всі");

        stylePrimaryButton(addButton);
        styleDangerButton(deleteButton);
        styleSuccessButton(refreshButton);
        styleDarkButton(sortButton);
        styleDarkButton(searchReturnButton);
        styleDarkButton(searchRiskButton);
        styleSuccessButton(resetSearchButton);

        addButton.setOnAction(e -> {
            try {
                String selectedType = typeBox.getValue();

                if (selectedType == null || riskBox.getValue() == null) {
                    showAlert("Помилка", "Оберіть тип інвестиції та рівень ризику.");
                    logger.warn("Investment was not added: type or risk level is missing");
                    return;
                }

                Investment investment;

                if ("Stock".equals(selectedType)) {
                    Stock stock = new Stock();
                    stock.setTicker(extraField1.getText());
                    stock.setDividendYield(Double.parseDouble(extraField2.getText()));
                    investment = stock;
                } else if ("Bond".equals(selectedType)) {
                    Bond bond = new Bond();
                    bond.setInterestRate(Double.parseDouble(extraField1.getText()));
                    bond.setMaturityDate(LocalDate.parse(extraField2.getText()));
                    investment = bond;
                } else if ("Crypto".equals(selectedType)) {
                    Crypto crypto = new Crypto();
                    crypto.setBlockchain(extraField1.getText());
                    crypto.setVolatilityIndex(Double.parseDouble(extraField2.getText()));
                    investment = crypto;
                } else {
                    RealEstate realEstate = new RealEstate();
                    realEstate.setLocation(extraField1.getText());
                    realEstate.setPropertyType(extraField2.getText());
                    realEstate.setMonthlyRentalIncome(Double.parseDouble(extraField3.getText()));
                    realEstate.setRenovateCost(Double.parseDouble(extraField4.getText()));
                    realEstate.setRenovationIntervalYears(Integer.parseInt(extraField5.getText()));
                    investment = realEstate;
                }

                investment.setName(nameField.getText());
                investment.setInvestmentAmount(Double.parseDouble(amountField.getText()));
                investment.setCurrentValue(Double.parseDouble(valueField.getText()));
                investment.setInvestmentDate(LocalDate.parse(investmentDateField.getText()));
                investment.setExpectedReturn(Double.parseDouble(expectedReturnField.getText()));
                investment.setRiskLevel(riskBox.getValue());

                dao.saveInvestment(investment);

                investmentList.setAll(dao.getAllInvestments());
                table.refresh();
                updatePortfolioSummary(totalValueLabel, totalProfitLabel, totalReturnLabel);

                logger.info("Investment added through GUI: {} ({}) with id={}",
                        investment.getName(),
                        investment.getType(),
                        investment.getId());

                clearFields(
                        nameField,
                        amountField,
                        valueField,
                        expectedReturnField,
                        investmentDateField,
                        extraField1,
                        extraField2,
                        extraField3,
                        extraField4,
                        extraField5
                );

            } catch (Exception ex) {
                logger.error("Error while adding investment through GUI", ex);

                EmailNotifier.sendCriticalError(
                        "GUI Add Investment Error",
                        ex
                );

                showAlert("Помилка", "Перевір правильність введених даних. Дата має бути у форматі YYYY-MM-DD.");
            }
        });

        deleteButton.setOnAction(e -> {
            Investment selected = table.getSelectionModel().getSelectedItem();

            if (selected != null) {
                int selectedId = selected.getId();
                String selectedName = selected.getName();
                String selectedType = selected.getType();

                dao.deleteInvestmentById(selectedId);

                investmentList.setAll(dao.getAllInvestments());
                table.refresh();

                updatePortfolioSummary(
                        totalValueLabel,
                        totalProfitLabel,
                        totalReturnLabel
                );

                logger.info("Investment deleted through GUI: {} ({}) with id={}",
                        selectedName,
                        selectedType,
                        selectedId);
            } else {
                logger.warn("Delete button clicked but no investment was selected");
                showAlert("Помилка", "Оберіть інвестицію для видалення.");
            }
        });

        sortButton.setOnAction(e -> {
            Portfolio portfolio = createPortfolioFromCurrentList();

            String selectedSort = sortBox.getValue();
            String selectedDirection = sortDirectionBox.getValue();

            if (selectedSort == null || selectedDirection == null) {
                showAlert("Помилка", "Оберіть параметр і напрям сортування.");
                logger.warn("Sort button clicked without selected sort parameter or direction");
                return;
            }

            List<Investment> sortedList;

            if ("Прибуток".equals(selectedSort)) {
                sortedList = portfolio.sortByProfit();
            } else if ("Дохідність".equals(selectedSort)) {
                sortedList = portfolio.sortByReturnPercentage();
            } else if ("Сума інвестиції".equals(selectedSort)) {
                sortedList = portfolio.sortByInvestmentAmount();
            } else if ("Ризик".equals(selectedSort)) {
                sortedList = portfolio.sortByRiskLevel();
            } else if ("Тип".equals(selectedSort)) {
                sortedList = portfolio.sortByType();
            } else {
                showAlert("Помилка", "Оберіть параметр сортування.");
                logger.warn("Unknown sort parameter selected: {}", selectedSort);
                return;
            }

            if ("За спаданням".equals(selectedDirection)) {
                Collections.reverse(sortedList);
            }

            investmentList.setAll(sortedList);
            table.refresh();

            logger.info("GUI table sorted by: {}, direction: {}", selectedSort, selectedDirection);
        });

        searchReturnButton.setOnAction(e -> {
            try {
                double min = Double.parseDouble(minReturnField.getText());
                double max = Double.parseDouble(maxReturnField.getText());

                Portfolio portfolio = createPortfolioFromAllDatabaseInvestments();

                investmentList.setAll(portfolio.searchByReturnRange(min, max));
                table.refresh();
                updatePortfolioSummary(totalValueLabel, totalProfitLabel, totalReturnLabel);

                logger.info("GUI search by return range: {} - {}", min, max);

            } catch (Exception ex) {
                logger.error("Error while searching by return range", ex);
                showAlert("Помилка", "Перевір діапазон дохідності.");
            }
        });

        searchRiskButton.setOnAction(e -> {
            RiskLevel selectedRisk = searchRiskBox.getValue();

            if (selectedRisk == null) {
                showAlert("Помилка", "Оберіть рівень ризику для пошуку.");
                logger.warn("Risk search clicked without selected risk level");
                return;
            }

            Portfolio portfolio = createPortfolioFromAllDatabaseInvestments();

            investmentList.setAll(portfolio.searchByRiskLevel(selectedRisk));
            table.refresh();
            updatePortfolioSummary(totalValueLabel, totalProfitLabel, totalReturnLabel);

            logger.info("GUI search by risk level: {}", selectedRisk);
        });

        refreshButton.setOnAction(e -> {
            investmentList.setAll(dao.getAllInvestments());
            table.refresh();
            updatePortfolioSummary(totalValueLabel, totalProfitLabel, totalReturnLabel);

            logger.info("GUI table refreshed from database");
        });

        resetSearchButton.setOnAction(e -> {
            investmentList.setAll(dao.getAllInvestments());
            table.refresh();
            updatePortfolioSummary(totalValueLabel, totalProfitLabel, totalReturnLabel);

            logger.info("GUI search reset, all investments displayed");
        });

        HBox formRow1 = new HBox(10,
                nameField,
                typeBox,
                amountField,
                valueField,
                expectedReturnField,
                investmentDateField,
                riskBox
        );

        HBox formRow2 = new HBox(10,
                extraField1,
                extraField2,
                extraField3,
                extraField4,
                extraField5,
                addButton
        );

        HBox sortRow = new HBox(10,
                sortBox,
                sortDirectionBox,
                sortButton
        );

        HBox searchRow = new HBox(10,
                minReturnField,
                maxReturnField,
                searchReturnButton,
                searchRiskBox,
                searchRiskButton,
                resetSearchButton
        );

        HBox buttons = new HBox(10,
                deleteButton,
                refreshButton
        );

        formRow1.setStyle(getPanelStyle());
        formRow2.setStyle(getPanelStyle());
        sortRow.setStyle(getPanelStyle());
        searchRow.setStyle(getPanelStyle());

        buttons.setStyle("""
                -fx-padding: 4 0 0 0;
                """);

        VBox root = new VBox(
                12,
                table,
                summaryBox,
                formRow1,
                formRow2,
                sortRow,
                searchRow,
                buttons
        );

        root.setStyle("""
                -fx-padding: 18;
                -fx-background-color: #f4f6f8;
                -fx-font-family: 'Segoe UI';
                -fx-font-size: 13px;
                """);

        Scene scene = new Scene(root, 1250, 760);

        stage.setTitle("Investment Portfolio Manager");
        stage.setScene(scene);
        stage.show();

        updatePortfolioSummary(totalValueLabel, totalProfitLabel, totalReturnLabel);

        logger.info("Investment Portfolio GUI started successfully");
    }

    private Portfolio createPortfolioFromCurrentList() {
        Portfolio portfolio = new Portfolio("GUI Portfolio");

        for (Investment investment : investmentList) {
            portfolio.addInvestment(investment);
        }

        return portfolio;
    }

    private Portfolio createPortfolioFromAllDatabaseInvestments() {
        Portfolio portfolio = new Portfolio("GUI Portfolio");

        for (Investment investment : dao.getAllInvestments()) {
            portfolio.addInvestment(investment);
        }

        return portfolio;
    }

    private void updatePortfolioSummary(
            Label totalValueLabel,
            Label totalProfitLabel,
            Label totalReturnLabel
    ) {
        Portfolio portfolio = createPortfolioFromCurrentList();

        totalValueLabel.setText(
                "Загальна вартість: " + portfolio.calculateTotalValue()
        );

        totalProfitLabel.setText(
                "Загальний прибуток: " + portfolio.calculateTotalProfit()
        );

        totalReturnLabel.setText(
                "Загальна дохідність: "
                        + String.format("%.2f", portfolio.calculateTotalReturnPercentage())
                        + "%"
        );

        logger.info("Portfolio summary updated in GUI");
    }

    private String getInvestmentDetails(Investment investment) {
        if (investment instanceof Stock stock) {
            return "Ticker: " + stock.getTicker()
                    + ", Dividend Yield: " + stock.getDividendYield();
        }

        if (investment instanceof Bond bond) {
            return "Interest Rate: " + bond.getInterestRate()
                    + ", Maturity Date: " + bond.getMaturityDate();
        }

        if (investment instanceof Crypto crypto) {
            return "Blockchain: " + crypto.getBlockchain()
                    + ", Volatility: " + crypto.getVolatilityIndex();
        }

        if (investment instanceof RealEstate realEstate) {
            return "Location: " + realEstate.getLocation()
                    + ", Type: " + realEstate.getPropertyType()
                    + ", Rent: " + realEstate.getMonthlyRentalIncome();
        }

        return "-";
    }

    private void showFields(TextField... fields) {
        for (TextField field : fields) {
            field.setVisible(true);
            field.setManaged(true);
        }
    }

    private void hideFields(TextField... fields) {
        for (TextField field : fields) {
            field.setVisible(false);
            field.setManaged(false);
            field.clear();
        }
    }

    private void hideExtraFields(TextField... fields) {
        hideFields(fields);
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }

    private void showAlert(String title, String message) {
        logger.warn("Alert shown: {} - {}", title, message);

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getPanelStyle() {
        return """
                -fx-padding: 10;
                -fx-background-color: white;
                -fx-background-radius: 10;
                -fx-border-color: #e2e8f0;
                -fx-border-radius: 10;
                """;
    }

    private void stylePrimaryButton(Button button) {
        button.setStyle("""
                -fx-background-color: #2563eb;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-padding: 7 14 7 14;
                """);
    }

    private void styleDangerButton(Button button) {
        button.setStyle("""
                -fx-background-color: #dc2626;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-padding: 7 14 7 14;
                """);
    }

    private void styleSuccessButton(Button button) {
        button.setStyle("""
                -fx-background-color: #16a34a;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-padding: 7 14 7 14;
                """);
    }

    private void styleDarkButton(Button button) {
        button.setStyle("""
                -fx-background-color: #475569;
                -fx-text-fill: white;
                -fx-font-weight: bold;
                -fx-background-radius: 8;
                -fx-padding: 7 14 7 14;
                """);
    }
}