package test.dao;

import dao.DatabaseManager;
import dao.InvestmentDAO;
import model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InvestmentDAOTest {

    private InvestmentDAO dao;

    @BeforeEach
    public void setup() {
        DatabaseManager.initializeDatabase();

        dao = new InvestmentDAO();

        dao.clearInvestments();
    }

    private Stock createStock() {
        Stock stock = new Stock();

        stock.setName("Apple");
        stock.setInvestmentAmount(1000);
        stock.setCurrentValue(1200);
        stock.setInvestmentDate(LocalDate.now().minusYears(2));
        stock.setExpectedReturn(10);
        stock.setRiskLevel(RiskLevel.MEDIUM);
        stock.setTicker("AAPL");
        stock.setDividendYield(5);

        return stock;
    }

    private Bond createBond() {
        Bond bond = new Bond();

        bond.setName("Government Bond");
        bond.setInvestmentAmount(2000);
        bond.setCurrentValue(2000);
        bond.setInvestmentDate(LocalDate.now().minusYears(3));
        bond.setExpectedReturn(7);
        bond.setRiskLevel(RiskLevel.LOW);
        bond.setInterestRate(7);
        bond.setMaturityDate(LocalDate.now().plusYears(5));

        return bond;
    }

    private Crypto createCrypto() {
        Crypto crypto = new Crypto();

        crypto.setName("Bitcoin");
        crypto.setInvestmentAmount(1500);
        crypto.setCurrentValue(2400);
        crypto.setInvestmentDate(LocalDate.now().minusYears(1));
        crypto.setExpectedReturn(25);
        crypto.setRiskLevel(RiskLevel.HIGH);
        crypto.setBlockchain("Bitcoin Blockchain");
        crypto.setVolatilityIndex(85);

        return crypto;
    }

    private RealEstate createRealEstate() {
        RealEstate realEstate = new RealEstate();

        realEstate.setName("Apartment in Lviv");
        realEstate.setInvestmentAmount(50000);
        realEstate.setCurrentValue(65000);
        realEstate.setInvestmentDate(LocalDate.now().minusYears(4));
        realEstate.setExpectedReturn(10);
        realEstate.setRiskLevel(RiskLevel.MEDIUM);
        realEstate.setLocation("Lviv");
        realEstate.setPropertyType("Apartment");
        realEstate.setMonthlyRentalIncome(400);
        realEstate.setRenovateCost(5000);
        realEstate.setRenovationIntervalYears(5);

        return realEstate;
    }

    @Test
    public void testSaveInvestment() {
        Stock stock = createStock();

        dao.saveInvestment(stock);

        List<Investment> investments = dao.getAllInvestments();

        assertEquals(1, investments.size());
        assertEquals("Apple", investments.get(0).getName());
        assertTrue(stock.getId() > 0);
    }

    @Test
    public void testGetAllInvestments() {
        dao.saveInvestment(createStock());

        List<Investment> investments = dao.getAllInvestments();

        assertFalse(investments.isEmpty());
    }

    @Test
    public void testSaveAndLoadAllInvestmentTypes() {
        dao.saveInvestment(createStock());
        dao.saveInvestment(createBond());
        dao.saveInvestment(createCrypto());
        dao.saveInvestment(createRealEstate());

        List<Investment> investments = dao.getAllInvestments();

        assertEquals(4, investments.size());

        assertTrue(investments.stream().anyMatch(investment -> investment instanceof Stock));
        assertTrue(investments.stream().anyMatch(investment -> investment instanceof Bond));
        assertTrue(investments.stream().anyMatch(investment -> investment instanceof Crypto));
        assertTrue(investments.stream().anyMatch(investment -> investment instanceof RealEstate));
    }

    @Test
    public void testLoadStockSpecificFields() {
        dao.saveInvestment(createStock());

        Investment investment = dao.getAllInvestments().get(0);

        assertTrue(investment instanceof Stock);

        Stock stock = (Stock) investment;

        assertEquals("AAPL", stock.getTicker());
        assertEquals(5, stock.getDividendYield(), 0.001);
    }

    @Test
    public void testLoadBondSpecificFields() {
        dao.saveInvestment(createBond());

        Investment investment = dao.getAllInvestments().get(0);

        assertTrue(investment instanceof Bond);

        Bond bond = (Bond) investment;

        assertEquals(7, bond.getInterestRate(), 0.001);
        assertNotNull(bond.getMaturityDate());
    }

    @Test
    public void testLoadCryptoSpecificFields() {
        dao.saveInvestment(createCrypto());

        Investment investment = dao.getAllInvestments().get(0);

        assertTrue(investment instanceof Crypto);

        Crypto crypto = (Crypto) investment;

        assertEquals("Bitcoin Blockchain", crypto.getBlockchain());
        assertEquals(85, crypto.getVolatilityIndex(), 0.001);
    }

    @Test
    public void testLoadRealEstateSpecificFields() {
        dao.saveInvestment(createRealEstate());

        Investment investment = dao.getAllInvestments().get(0);

        assertTrue(investment instanceof RealEstate);

        RealEstate realEstate = (RealEstate) investment;

        assertEquals("Lviv", realEstate.getLocation());
        assertEquals("Apartment", realEstate.getPropertyType());
        assertEquals(400, realEstate.getMonthlyRentalIncome(), 0.001);
        assertEquals(5000, realEstate.getRenovateCost(), 0.001);
        assertEquals(5, realEstate.getRenovationIntervalYears());
    }

    @Test
    public void testUpdateInvestment() {
        Stock stock = createStock();

        dao.saveInvestment(stock);

        stock.setName("Tesla");

        dao.updateInvestment(stock);

        List<Investment> investments = dao.getAllInvestments();

        assertEquals("Tesla", investments.get(0).getName());
    }

    @Test
    public void testDeleteInvestmentById() {
        Stock stock = createStock();

        dao.saveInvestment(stock);

        dao.deleteInvestmentById(stock.getId());

        List<Investment> investments = dao.getAllInvestments();

        assertTrue(investments.isEmpty());
    }

    @Test
    public void testClearInvestments() {
        dao.saveInvestment(createStock());

        dao.clearInvestments();

        List<Investment> investments = dao.getAllInvestments();

        assertEquals(0, investments.size());
    }

    @Test
    public void testUnknownInvestmentTypeIsIgnored() throws Exception {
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

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "Unknown Asset");
            statement.setString(2, "UnknownType");
            statement.setDouble(3, 1000);
            statement.setDouble(4, 1200);
            statement.setString(5, LocalDate.now().toString());
            statement.setDouble(6, 10);
            statement.setString(7, RiskLevel.MEDIUM.name());

            statement.executeUpdate();
        }

        List<Investment> investments = dao.getAllInvestments();

        assertTrue(investments.isEmpty());
    }
}