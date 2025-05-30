package utils.testBase;

import helpers.junit.CustomListener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import pages.autorization.TrustBrowserPage;
import pages.buisnesPage.BusinessProcessPage;
import pages.cdp.*;
import pages.drone.DronePage;
import pages.eventmanager.EventmanagerPage;
import pages.feedback.FeedbackPage;
import pages.maps.MapsPage;
import pages.maps3d.Maps3DPage;
import pages.mka.MkaopUgdPage;
import pages.mka.MkapmiiPage;
import pages.myDistrict.MyDistrictPage;
import pages.oasi.OasiPage;
import pages.oasirx.OasirxPage;
import pages.rinrif.RinrifPage;
import pages.ugd.UgdPage;

import static helpers.DriverSelenoidConfig.configureSelenide;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@ExtendWith(CustomListener.class)
@TestInstance(PER_METHOD)
public class CdpTestBase {

    public BpmPage bpmPage = new BpmPage();
    public RegistersPage registersPage = new RegistersPage();
    public TaskPage taskPage = new TaskPage();
    public SidebarPage sidebarPage = new SidebarPage();
    public ActionsPage actionsPage = new ActionsPage();
    public FeedbackPage feedbackPage = new FeedbackPage();
    public MkapmiiPage mkapmiiPage = new MkapmiiPage();
    public MkaopUgdPage mkaopUgdPage = new MkaopUgdPage();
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

