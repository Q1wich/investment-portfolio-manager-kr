package test.model;

import model.Crypto;
import model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class CryptoTest {

    private Crypto createCrypto() {
        Crypto crypto = new Crypto();
        crypto.setId(1);
        crypto.setName("Bitcoin");
        crypto.setInvestmentAmount(1500);
        crypto.setCurrentValue(2200);
        crypto.setInvestmentDate(LocalDate.now().minusYears(2));
        crypto.setExpectedReturn(25);
        crypto.setRiskLevel(RiskLevel.HIGH);
        crypto.setBlockchain("Bitcoin Blockchain");
        crypto.setVolatilityIndex(85);

        return crypto;
    }

    @Test
    public void testGetBlockchain() {
        Crypto crypto = createCrypto();

        assertEquals("Bitcoin Blockchain", crypto.getBlockchain());
    }

    @Test
    public void testGetVolatilityIndex() {
        Crypto crypto = createCrypto();

        assertEquals(85, crypto.getVolatilityIndex(), 0.001);
    }

    @Test
    public void testSetBlockchain() {
        Crypto crypto = createCrypto();

        crypto.setBlockchain("Ethereum Blockchain");

        assertEquals("Ethereum Blockchain", crypto.getBlockchain());
    }

    @Test
    public void testSetVolatilityIndex() {
        Crypto crypto = createCrypto();

        crypto.setVolatilityIndex(60);

        assertEquals(60, crypto.getVolatilityIndex(), 0.001);
    }

    @Test
    public void testIsHighVolatility() {
        Crypto crypto = createCrypto();

        assertTrue(crypto.isHighVolatility());
    }

    @Test
    public void testCalculateProfit() {
        Crypto crypto = createCrypto();

        assertEquals(700, crypto.calculateProfit(), 0.001);
    }

    @Test
    public void testGetType() {
        Crypto crypto = createCrypto();

        assertEquals("Crypto", crypto.getType());
    }
}