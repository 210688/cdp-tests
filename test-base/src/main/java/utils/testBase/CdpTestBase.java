package utils.testBase;

import com.codeborne.selenide.Configuration;
import helpers.DriverSelenoidConfig;
import helpers.junit.extension.CustomListener;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pages.autorization.TrustBrowserPage;
import pages.cdp.*;
import pages.eventmanager.EventmanagerPage;
import pages.feedback.FeedbackPage;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@ExtendWith(CustomListener.class)
@TestInstance(PER_METHOD)
public abstract class CdpTestBase {

    private static final AtomicBoolean configured = new AtomicBoolean(false);
    private static final Logger LOG = LoggerFactory.getLogger(CdpTestBase.class);

    public BpmPage bpmPage = new BpmPage();
    public RegistersPage registersPage = new RegistersPage();
    public TaskPage taskPage = new TaskPage();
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

        @BeforeAll
        static void setupAll() {
            if (configured.compareAndSet(false, true)) {
                DriverSelenoidConfig.configureSelenoid();

                LOG.info("Конфигурируем Selenoid: remote={}, browser={}, version={}, baseUrl={}",
                        Configuration.remote,
                        Configuration.browser,
                        Configuration.browserVersion,
                        Configuration.baseUrl);
            }
        }
    }
