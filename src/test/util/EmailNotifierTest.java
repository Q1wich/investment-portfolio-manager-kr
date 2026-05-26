package test.util;

import org.junit.jupiter.api.Test;
import util.EmailNotifier;

public class EmailNotifierTest {

    @Test
    public void testSendCriticalError() {

        Exception exception =
                new Exception("Test email notification");

        EmailNotifier.sendCriticalError(
                "TEST EMAIL",
                exception
        );
    }
}