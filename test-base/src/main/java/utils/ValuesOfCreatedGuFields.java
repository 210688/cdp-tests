package utils;

import lombok.Getter;

import static utils.RandomUtils.randomDigits;
import static utils.RandomUtils.getRandomStringText;

@Getter
public class ValuesOfCreatedGuFields {
    private final String nameGu = "Госуслуга для автотестов";

    private final String nameOfPreCreatedGu = "Автогосуслуга";

    private final String basisOfGuField;

    private final String resultProvision;

    private final String circleOfApplicants;

    private final String requestProvisionApplicant;

    private final String listOfGrounds;

    private final String listOfGroundsForSuspension;

    private final String amountOfFeecharged;

    private final String otherRequirements;

    private final String serviceProvisionPeriod;

    private final String requiredListOfDocuments;

    public ValuesOfCreatedGuFields (){
        this.basisOfGuField = getRandomStringText(10);
        this.resultProvision = getRandomStringText(10);
        this.circleOfApplicants = getRandomStringText(10);
        this.requestProvisionApplicant = getRandomStringText(10);
        this.listOfGrounds = getRandomStringText(10);
        this.listOfGroundsForSuspension = getRandomStringText(10);
        this.amountOfFeecharged = getRandomStringText(10);
        this.otherRequirements = getRandomStringText(10);
        this.serviceProvisionPeriod = RandomUtils.randomDigits(1);
        this.requiredListOfDocuments = getRandomStringText(10);
    }

}

