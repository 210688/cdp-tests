package utils;

import helper.junit.CustomListener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import pages.cdp2.LoginPage;
import pages.cdp2.MainPage;
import pages.cdp2.SidebarPage;

import static helper.DriverSelenoidConfig.configureSelenide;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@ExtendWith(CustomListener.class)
@TestInstance(PER_METHOD)
public class EcpTestBaseTest {



    @BeforeAll
    static void setUp() {
        configureSelenide();
    }
}

