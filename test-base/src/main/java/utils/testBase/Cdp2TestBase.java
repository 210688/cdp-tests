package utils.testBase;

import helpers.junit.CustomListener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import pages.cdp2.FormAddingGuPage;
import pages.cdp2.LoginPage;
import pages.cdp2.MainPage;
import pages.cdp2.SidebarPage;

import static helpers.DriverSelenoidConfig.configureSelenide;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@ExtendWith(CustomListener.class)
@TestInstance(PER_METHOD)
public class Cdp2TestBase {

    public LoginPage loginPage = new LoginPage();
    public MainPage mainPage = new MainPage();
    public SidebarPage sidebarPage = new SidebarPage();
    public FormAddingGuPage formAddingGuPagePage = new FormAddingGuPage();

    @BeforeAll
    static void setUp() {
        configureSelenide();
    }
}

