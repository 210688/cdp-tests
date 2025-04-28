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

    public BpmPage bpmPage = new BpmPage();
    public RegistersPage registersPage = new RegistersPage();
    public TaskPage taskPage = new TaskPage();
    public SidebarPage sidebarPage = new SidebarPage();
    public ActionsPage actionsPage = new ActionsPage();
    public MkapmiiPage mkapmiiPage = new MkapmiiPage();
    public MkaopUgdPage mkaopUgdPage = new MkaopUgdPage();
    public MkasdprvPage mkasdprvPage = new MkasdprvPage();
    public RinrifPage rinrifPage = new RinrifPage();
    public MapsPage mapsPage = new MapsPage();
    public Maps3DPage maps3DPage = new Maps3DPage();
    public OasiPage oasiPage = new OasiPage();
    public OasirxPage oasirxPage = new OasirxPage();
    public DictPage dictPage = new DictPage();
    public RegistrationPage registrationPage = new RegistrationPage();
    public DronePage dronePage = new DronePage();
    public GeneralPage generalPage = new GeneralPage();
    public UgdPage ugdPage = new UgdPage();
    public UserPage userPage = new UserPage();
    public MainPage mainPage = new MainPage();
    public MyDistrictPage myDistrictPage = new MyDistrictPage();
    public EventmanagerPage eventmanagerPage = new EventmanagerPage();
    public BusinessProcessPage businessProcessPage = new BusinessProcessPage();
    public CdpMainPage cdpMainPage = new CdpMainPage();
    public OrgProfilePage orgProfilePage = new OrgProfilePage();
    public LoginPage loginPage = new LoginPage();
    public SolrPage solrPage = new SolrPage();
    public LoginSmsVerificationPage loginSmsVerificationPage = new LoginSmsVerificationPage();
    public TrustBrowserPage trustBrowserPage = new TrustBrowserPage();

    @BeforeAll
    static void setUp() {
        configureSelenide();
    }
}

