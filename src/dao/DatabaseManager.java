package dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import util.EmailNotifier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DATABASE_URL = "jdbc:sqlite:investments_v2.db";

    private static final Logger logger =
            LogManager.getLogger(DatabaseManager.class);

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DATABASE_URL);
    }

    public static void initializeDatabase() {
        String createInvestmentsTable = """
                CREATE TABLE IF NOT EXISTS investments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL,
                    investment_amount REAL NOT NULL,
                    current_value REAL NOT NULL,
                    investment_date TEXT NOT NULL,
                    expected_return REAL NOT NULL,
                    risk_level TEXT NOT NULL
                );
                """;

        String createStockDetailsTable = """
                CREATE TABLE IF NOT EXISTS stock_details (
                    investment_id INTEGER PRIMARY KEY,
                    ticker TEXT,
                    dividend_yield REAL,
                    FOREIGN KEY (investment_id) REFERENCES investments(id)
                        ON DELETE CASCADE
                );
                """;

        String createBondDetailsTable = """
                CREATE TABLE IF NOT EXISTS bond_details (
                    investment_id INTEGER PRIMARY KEY,
                    interest_rate REAL,
                    maturity_date TEXT,
                    FOREIGN KEY (investment_id) REFERENCES investments(id)
                        ON DELETE CASCADE
                );
                """;

        String createCryptoDetailsTable = """
                CREATE TABLE IF NOT EXISTS crypto_details (
                    investment_id INTEGER PRIMARY KEY,
                    blockchain TEXT,
                    volatility_index REAL,
                    FOREIGN KEY (investment_id) REFERENCES investments(id)
                        ON DELETE CASCADE
                );
                """;

        String createRealEstateDetailsTable = """
                CREATE TABLE IF NOT EXISTS real_estate_details (
                    investment_id INTEGER PRIMARY KEY,
                    location TEXT,
                    property_type TEXT,
                    monthly_rental_income REAL,
                    renovate_cost REAL,
                    renovation_interval_years INTEGER,
                    FOREIGN KEY (investment_id) REFERENCES investments(id)
                        ON DELETE CASCADE
                );
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON;");

            statement.execute(createInvestmentsTable);
            statement.execute(createStockDetailsTable);
            statement.execute(createBondDetailsTable);
            statement.execute(createCryptoDetailsTable);
            statement.execute(createRealEstateDetailsTable);

            logger.info("Database initialized successfully with 5 tables");

        } catch (SQLException e) {
            logger.error("Database initialization error", e);

            EmailNotifier.sendCriticalError(
                    "Database Initialization Error",
                    e
            );
        }
    }
}