package utils;

import lombok.Getter;

import static utils.RandomUtils.randomDigits;
import static utils.RandomUtils.getRandomStringText;

@Getter
public class ValuesOfCreatedProcessFields {

    private final String nameOfProcess = "Процесс для автотестов";
    private final String nameOfTask1 = "Задача для автотестов №1";
    private final String nameOfTask2 = "Задача для автотестов №2";
    private final String nameOfBothTask = "Задача для автотестов";
    private final String descriptionOfCreatedTask = "FromAutotest";
    private final String numberOfPerformance = "1";
    private final String plannedDuration = "1";
    private final String idInProcessDiagramForTask1 = "Activity_210225";
    private final String idInProcessDiagramForTask2 = "Activity_2d210225";
    private final String taskFormCodeForTask1 = "form_template_copy_2";
    private final String taskFormCodeForTask2 = "form_rejection_template_copy_7";
    private final String responsibleOrganization = "Главархив Москвы";
    private final String descriptionOfProcess;
    private final String descriptionOfTask;
    private final String descriptionOfResult;
    private final String listOfRegulatoryLegalActs;
    private final String processExecutionTime = "7";
    private final String bPResponsibleRoleOwner = "Сороксемь";
    private final String dITSystemOperatorRoleOwner = "Сорокшесть";
    private final String operatingOrganizationRoleOwner = "Сороквосемь";
    private final String operatingOrganizationRoleOwnerLogin = "sudir-test48";
    //private final String newUserLogin = "sudir-test45";
    private final String nameOfFolder = "Папка для автотестов";
    private final String versionOfCreatedProcess = " Версия: 1 ";
    private final String informationAboutTasksOfProcess = " Информация о задачах процесса ";



    public ValuesOfCreatedProcessFields(){
        this.descriptionOfProcess = getRandomStringText(10);
        this.descriptionOfTask = getRandomStringText(10);
        this.descriptionOfResult = getRandomStringText(10);
        this.listOfRegulatoryLegalActs = getRandomStringText(10);

    }

}

