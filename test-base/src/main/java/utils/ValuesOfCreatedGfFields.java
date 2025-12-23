package utils;

import lombok.Getter;

import static utils.RandomUtils.randomDigits;
import static utils.RandomUtils.getRandomStringText;

@Getter
public class ValuesOfCreatedGfFields {
    private final String nameGf = "Госфункция для автотестов";
    private final String listOfRegulatoryLegalActs;
    private final String resultExecution;
    private final String objectsInRelationToWhichStateFunctions;
    private final String subjectOfStateFunction;


    public ValuesOfCreatedGfFields(){
        this.listOfRegulatoryLegalActs = getRandomStringText(10);
        this.resultExecution = getRandomStringText(10);
        this.objectsInRelationToWhichStateFunctions = getRandomStringText(10);
        this.subjectOfStateFunction = RandomUtils.randomDigits(1);
    }

}

