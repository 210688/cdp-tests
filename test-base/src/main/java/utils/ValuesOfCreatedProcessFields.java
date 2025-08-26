package utils;

import lombok.Getter;

import static utils.RandomUtils.getRandomInt;
import static utils.RandomUtils.getRandomStringText;

@Getter
public class ValuesOfCreatedProcessFields {

    private final String nameOfProcess = "Процесс для автотестов";
    private final String descriptionOfProcess;
    private final String descriptionOfResult;
    private final String listOfRegulatoryLegalActs;

    private final String processExecutionTime = "7";
    private final String bPResponsibleRoleOwner = "Сороксемь";
    private final String dITSystemOperatorRoleOwner = "Сорокшесть";
    private final String operatingOrganizationRoleOwner = "Сороквосемь";



    public ValuesOfCreatedProcessFields(){
        this.descriptionOfProcess = getRandomStringText(10);
        this.descriptionOfResult = getRandomStringText(10);
        this.listOfRegulatoryLegalActs = getRandomStringText(10);

    }

}

