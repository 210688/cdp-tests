package utils;

import lombok.Getter;

import static utils.RandomUtils.getRandomMessage;
import static utils.RandomUtils.randomDigits;

@Getter
public class ValuesOfTasksFields {

    private final String nameOfUserRegistrationTask = "Регистрация пользователя";
    private final String nameOfCheckingRegistrationTask = "Проверка регистрации";
    private final String titleNameOfOpenedCheckingRegistrationTask = "Заявка на регистрацию";
    private final String descriptionOfUserRegistrationTask = "В рамках задачи необходимо внести данные для прохождения регистрации и получения доступов к объектам системы";
    private final String descriptionOfCheckingRegistrationTask = "В рамках задачи необходимо изучить заявку и принять решение по согласованию/отказу/отправке на доработку";
    private final String newPhoneNumberOfNewUser;
    private final String randomComment;
    private final String nameOfNewUser = "Сорокпять";
    private final String surnameOfNewUser = "Сорокпять";
    private final String patronymicOfNewUser = "Отчество";
    private final String emailOfNewUser = "sudir-test45@it.mos.ru";
    private final String phoneNumberOfNewUser = "89563342453";
    private final String jobPositionOfNewUser = "Новый пользователь";
    private final String fieldIsRequiredErrorMessage = "Поле обязательно для заполнения.";
    private final String newJobPositionOfNewUser;
    private final String organizationName = "Кронверк";
    private final String organizationFullName = "ООО \"Кронверк Лаб\"";
    private final String companyName = "ГКУ Инфогород";
    private final String organizationINN = "7728351818";
    private final String organizationOGRN = "5167746242021";



    public ValuesOfTasksFields(){
        this.newPhoneNumberOfNewUser = randomDigits(11);
        this.randomComment = getRandomMessage(10, 100);
        this.newJobPositionOfNewUser = getRandomMessage(10, 25);
    }

}

