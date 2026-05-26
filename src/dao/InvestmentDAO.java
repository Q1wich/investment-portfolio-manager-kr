package dao;

import model.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.EmailNotifier;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvestmentDAO {
    private static final Logger logger =
            LogManager.getLogger(InvestmentDAO.class);

    public void saveInvestment(Investment investment) {
        String sql = """
                INSERT INTO investments (
                    name,
                    type,
                    investment_amount,
                    current_value,
                    investment_date,
                    expected_return,
                    risk_level
                )
                VALUES (?, ?, ?, ?, ?, ?, ?);
                """;

        try (Connection connection = DatabaseManager.getConnection()) {
            enableForeignKeys(connection);
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            )) {
                statement.setString(1, investment.getName());
                statement.setString(2, investment.getType());
                statement.setDouble(3, investment.getInvestmentAmount());
                statement.setDouble(4, investment.getCurrentValue());
                statement.setString(5, investment.getInvestmentDate().toString());
                statement.setDouble(6, investment.getExpectedReturn());
                statement.setString(7, investment.getRiskLevel().name());

                statement.executeUpdate();

                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1);
                        investment.setId(generatedId);
                        saveInvestmentDetails(connection, investment);
                    }
                }

                connection.commit();

                logger.info("Investment saved: {} ({}) with id={}",
                        investment.getName(),
                        investment.getType(),
                        investment.getId());

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            logger.error("Error saving investment", e);

            EmailNotifier.sendCriticalError(
                    "Investment Save Error",
                    e
            );
        }
    }

    public List<Investment> getAllInvestments() {
        List<Investment> investments = new ArrayList<>();

        String sql = """
                SELECT *
                FROM investments
                ORDER BY id
                """;

        try (Connection connection = DatabaseManager.getConnection()) {
            enableForeignKeys(connection);

            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    Investment investment =
                            createInvestmentFromResultSet(connection, resultSet);

                    if (investment != null) {
                        investments.add(investment);

                        logger.info("Investment loaded: {} ({})",
                                investment.getName(),
                                investment.getType());
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Error loading investments", e);

            EmailNotifier.sendCriticalError(
                    "Investment Load Error",
                    e
            );
        }

        return investments;
    }

    public void updateInvestment(Investment investment) {
        String sql = """
                UPDATE investments
                SET name = ?,
                    type = ?,
                    investment_amount = ?,
                    current_value = ?,
                    investment_date = ?,
                    expected_return = ?,
                    risk_level = ?
                WHERE id = ?;
                """;

        try (Connection connection = DatabaseManager.getConnection()) {
            enableForeignKeys(connection);
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, investment.getName());
                statement.setString(2, investment.getType());
                statement.setDouble(3, investment.getInvestmentAmount());
                statement.setDouble(4, investment.getCurrentValue());
                statement.setString(5, investment.getInvestmentDate().toString());
                statement.setDouble(6, investment.getExpectedReturn());
                statement.setString(7, investment.getRiskLevel().name());
                statement.setInt(8, investment.getId());

                int affectedRows = statement.executeUpdate();

                if (affectedRows > 0) {
                    deleteInvestmentDetails(connection, investment.getId());
                    saveInvestmentDetails(connection, investment);

                    logger.info("Investment updated: {} ({}) with id={}",
                            investment.getName(),
                            investment.getType(),
                            investment.getId());
                } else {
                    logger.warn("No investment found for update with id={}",
                            investment.getId());
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            logger.error("Error updating investment", e);

            EmailNotifier.sendCriticalError(
                    "Investment Update Error",
                    e
            );
        }
    }

    public void deleteInvestmentById(int id) {
        String sql = """
                DELETE FROM investments
                WHERE id = ?;
                """;

        try (Connection connection = DatabaseManager.getConnection()) {
            enableForeignKeys(connection);
            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                deleteInvestmentDetails(connection, id);

                statement.setInt(1, id);
                int affectedRows = statement.executeUpdate();

                if (affectedRows > 0) {
                    logger.info("Investment deleted from database with id={}", id);
                } else {
                    logger.warn("No investment found for deleting with id={}", id);
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            logger.error("Error deleting investment", e);

            EmailNotifier.sendCriticalError(
                    "Investment Delete Error",
                    e
            );
        }
    }

    public void clearInvestments() {
        try (Connection connection = DatabaseManager.getConnection()) {
            enableForeignKeys(connection);
            connection.setAutoCommit(false);

            try {
                deleteAllDetails(connection);

                try (PreparedStatement statement =
                             connection.prepareStatement("DELETE FROM investments")) {
                    statement.executeUpdate();
                }

                connection.commit();

                logger.info("All investments cleared from database");

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            logger.error("Error clearing investments", e);

            EmailNotifier.sendCriticalError(
                    "Investment Clear Error",
                    e
            );
        }
    }

    private void saveInvestmentDetails(
            Connection connection,
            Investment investment
    ) throws SQLException {

        if (investment instanceof Stock stock) {
            saveStockDetails(connection, stock);
        } else if (investment instanceof Bond bond) {
            saveBondDetails(connection, bond);
        } else if (investment instanceof Crypto crypto) {
            saveCryptoDetails(connection, crypto);
        } else if (investment instanceof RealEstate realEstate) {
            saveRealEstateDetails(connection, realEstate);
        }
    }

    private void saveStockDetails(
            Connection connection,
            Stock stock
    ) throws SQLException {

        String sql = """
                INSERT INTO stock_details (
                    investment_id,
                    ticker,
                    dividend_yield
                )
                VALUES (?, ?, ?);
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, stock.getId());
            statement.setString(2, stock.getTicker());
            statement.setDouble(3, stock.getDividendYield());

            statement.executeUpdate();
        }
    }

    private void saveBondDetails(
            Connection connection,
            Bond bond
    ) throws SQLException {

        String sql = """
                INSERT INTO bond_details (
                    investment_id,
                    interest_rate,
                    maturity_date
                )
                VALUES (?, ?, ?);
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bond.getId());
            statement.setDouble(2, bond.getInterestRate());

            if (bond.getMaturityDate() != null) {
                statement.setString(3, bond.getMaturityDate().toString());
            } else {
                statement.setString(3, null);
            }

            statement.executeUpdate();
        }
    }

    private void saveCryptoDetails(
            Connection connection,
            Crypto crypto
    ) throws SQLException {

        String sql = """
                INSERT INTO crypto_details (
                    investment_id,
                    blockchain,
                    volatility_index
                )
                VALUES (?, ?, ?);
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, crypto.getId());
            statement.setString(2, crypto.getBlockchain());
            statement.setDouble(3, crypto.getVolatilityIndex());

            statement.executeUpdate();
        }
    }

    private void saveRealEstateDetails(
            Connection connection,
            RealEstate realEstate
    ) throws SQLException {

        String sql = """
                INSERT INTO real_estate_details (
                    investment_id,
                    location,
                    property_type,
                    monthly_rental_income,
                    renovate_cost,
                    renovation_interval_years
                )
                VALUES (?, ?, ?, ?, ?, ?);
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, realEstate.getId());
            statement.setString(2, realEstate.getLocation());
            statement.setString(3, realEstate.getPropertyType());
            statement.setDouble(4, realEstate.getMonthlyRentalIncome());
            statement.setDouble(5, realEstate.getRenovateCost());
            statement.setInt(6, realEstate.getRenovationIntervalYears());

            statement.executeUpdate();
        }
    }

    private Investment createInvestmentFromResultSet(
            Connection connection,
            ResultSet resultSet
    ) throws SQLException {

        String type = resultSet.getString("type");
        int id = resultSet.getInt("id");

        Investment investment;

        switch (type) {
            case "Stock" -> investment = loadStock(connection, id);
            case "Bond" -> investment = loadBond(connection, id);
            case "Crypto" -> investment = loadCrypto(connection, id);
            case "RealEstate" -> investment = loadRealEstate(connection, id);

            default -> {
                logger.warn("Unknown investment type in database: {}", type);
                return null;
            }
        }

        investment.setId(id);
        investment.setName(resultSet.getString("name"));
        investment.setInvestmentAmount(resultSet.getDouble("investment_amount"));
        investment.setCurrentValue(resultSet.getDouble("current_value"));
        investment.setInvestmentDate(
                LocalDate.parse(resultSet.getString("investment_date"))
        );
        investment.setExpectedReturn(resultSet.getDouble("expected_return"));
        investment.setRiskLevel(
                RiskLevel.valueOf(resultSet.getString("risk_level"))
        );

        return investment;
    }

    private Stock loadStock(
            Connection connection,
            int investmentId
    ) throws SQLException {

        Stock stock = new Stock();

        String sql = """
                SELECT *
                FROM stock_details
                WHERE investment_id = ?;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, investmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    stock.setTicker(resultSet.getString("ticker"));
                    stock.setDividendYield(resultSet.getDouble("dividend_yield"));
                }
            }
        }

        return stock;
    }

    private Bond loadBond(
            Connection connection,
            int investmentId
    ) throws SQLException {

        Bond bond = new Bond();

        String sql = """
                SELECT *
                FROM bond_details
                WHERE investment_id = ?;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, investmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    bond.setInterestRate(resultSet.getDouble("interest_rate"));

                    String maturityDate = resultSet.getString("maturity_date");

                    if (maturityDate != null) {
                        bond.setMaturityDate(LocalDate.parse(maturityDate));
                    }
                }
            }
        }

        return bond;
    }

    private Crypto loadCrypto(
            Connection connection,
            int investmentId
    ) throws SQLException {

        Crypto crypto = new Crypto();

        String sql = """
                SELECT *
                FROM crypto_details
                WHERE investment_id = ?;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, investmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    crypto.setBlockchain(resultSet.getString("blockchain"));
                    crypto.setVolatilityIndex(resultSet.getDouble("volatility_index"));
                }
            }
        }

        return crypto;
    }

    private RealEstate loadRealEstate(
            Connection connection,
            int investmentId
    ) throws SQLException {

        RealEstate realEstate = new RealEstate();

        String sql = """
                SELECT *
                FROM real_estate_details
                WHERE investment_id = ?;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, investmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    realEstate.setLocation(resultSet.getString("location"));
                    realEstate.setPropertyType(resultSet.getString("property_type"));
                    realEstate.setMonthlyRentalIncome(
                            resultSet.getDouble("monthly_rental_income")
                    );
                    realEstate.setRenovateCost(
                            resultSet.getDouble("renovate_cost")
                    );
                    realEstate.setRenovationIntervalYears(
                            resultSet.getInt("renovation_interval_years")
                    );
                }
            }
        }

        return realEstate;
    }

    private void deleteInvestmentDetails(
            Connection connection,
            int investmentId
    ) throws SQLException {

        deleteFromDetailsTable(connection, "stock_details", investmentId);
        deleteFromDetailsTable(connection, "bond_details", investmentId);
        deleteFromDetailsTable(connection, "crypto_details", investmentId);
        deleteFromDetailsTable(connection, "real_estate_details", investmentId);
    }

    private void deleteAllDetails(Connection connection) throws SQLException {
        deleteAllFromTable(connection, "stock_details");
        deleteAllFromTable(connection, "bond_details");
        deleteAllFromTable(connection, "crypto_details");
        deleteAllFromTable(connection, "real_estate_details");
    }

    private void deleteFromDetailsTable(
            Connection connection,
            String tableName,
            int investmentId
    ) throws SQLException {

        String sql = "DELETE FROM " + tableName + " WHERE investment_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, investmentId);
            statement.executeUpdate();
        }
    }

    private void deleteAllFromTable(
            Connection connection,
            String tableName
    ) throws SQLException {

        String sql = "DELETE FROM " + tableName;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    private void enableForeignKeys(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON;");
        }
    }
}