package utils.testBase;

import helpers.junit.annotations.GuardUi;
import pages.autorization.TrustBrowserPage;
import pages.cdp.*;
import pages.eventmanager.EventmanagerPage;
import pages.feedback.FeedbackPage;

@GuardUi
public abstract class CdpTestBase {

    public BpmPage bpmPage = new BpmPage();
    public RegistersPage registersPage = new RegistersPage();
    public SidebarPage sidebarPage = new SidebarPage();
    public ActionsPage actionsPage = new ActionsPage();
    public FeedbackPage feedbackPage = new FeedbackPage();
    public DictPage dictPage = new DictPage();
    public RegistrationPage registrationPage = new RegistrationPage();
    public GeneralPage generalPage = new GeneralPage();
    public UserPage userPage = new UserPage();
    public MainPage mainPage = new MainPage();
    public EventmanagerPage eventmanagerPage = new EventmanagerPage();
    public CdpMainPage cdpMainPage = new CdpMainPage();
    public OrgProfilePage orgProfilePage = new OrgProfilePage();
    public LoginPage loginPage = new LoginPage();
    public SolrPage solrPage = new SolrPage();
    public LoginSmsVerificationPage loginSmsVerificationPage = new LoginSmsVerificationPage();
    public TrustBrowserPage trustBrowserPage = new TrustBrowserPage();
}
