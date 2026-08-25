package utils.testBase;


import api.steps.cdp2.NavigatorCdp2Steps;
import helpers.junit.extension.CustomListener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import pages.cdp2.*;

import static helpers.DriverSelenoidConfig.configureSelenoid;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@ExtendWith(CustomListener.class)
@TestInstance(PER_METHOD)
public class Cdp2TestBase {

    public LoginPage loginPage = new LoginPage();

    public FormRegistersPage formRegistersPage = new FormRegistersPage();
    public MainPage mainPage = new MainPage();

    public SidebarPage sidebarPage = new SidebarPage();
    public FormAddingGuPage formAddingGuPage = new FormAddingGuPage();
    public FormAddingGfPage formAddingGfPage = new FormAddingGfPage();
    public FormGuRegisterPage formGuRegisterPage = new FormGuRegisterPage();
    public FormGfRegisterPage formGfRegisterPage = new FormGfRegisterPage();
    public FormActionsPage formActionsPage = new FormActionsPage();

    public FormTasksPage formTasksPage = new FormTasksPage();
    public NavigatorCdp2Steps navigatorCdp2Steps = new NavigatorCdp2Steps();
    public NavigatorPage navigatorPage = new NavigatorPage();
    public ModellerPage modellerPage = new ModellerPage();


    @BeforeAll
    static void setUp() {
        configureSelenoid();
    }
}

