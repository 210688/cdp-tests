package utils.testBase;


import api.steps.cdp2.NavigatorCdp2Steps;
import helpers.junit.extension.CustomListener;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import pages.cdp2.FormActionsPage;
import pages.cdp2.FormRegistersPage;
import pages.cdp2.SidebarPage;
import utils.ValuesOfCreatedGfFields;
import utils.ValuesOfCreatedGuFields;
import utils.ValuesOfCreatedProcessFields;
import utils.ValuesOfTasksFields;

import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@ExtendWith(CustomListener.class)
@TestInstance(PER_METHOD)
public class Cdp2TestBaseForPages {

    public SidebarPage sidebarPage = new SidebarPage();
    public FormRegistersPage formRegistersPage = new FormRegistersPage();
    public FormActionsPage formActionsPage = new FormActionsPage();
    public NavigatorCdp2Steps navigatorCdp2Steps = new NavigatorCdp2Steps();
    public ValuesOfCreatedGuFields valuesOfGu = new ValuesOfCreatedGuFields();
    public ValuesOfCreatedGfFields valuesOfGf = new ValuesOfCreatedGfFields();
    public ValuesOfCreatedProcessFields valuesOfProcess = new ValuesOfCreatedProcessFields();
    public ValuesOfTasksFields valuesOfTasksFields = new ValuesOfTasksFields();




}

