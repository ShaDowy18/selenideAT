package ru.t1.consulting.talentforce.testdata.faker;

import net.datafaker.Faker;
import org.apache.commons.lang3.RandomStringUtils;
import ru.t1.consulting.talentforce.config.TestConfig;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;

/**
 * Класс для генерации тестовых данных
 */

public class GeneratorTestData {

    private static final ThreadLocal<Faker> fakerRu = ThreadLocal.withInitial(() -> new Faker(Locale.forLanguageTag("ru-RU")));
    private static final ThreadLocal<Faker> faker = ThreadLocal.withInitial(Faker::new);

    private static boolean isPatronymic(String name) {
        return name.endsWith("вич") | name.endsWith("ов") | name.endsWith("ев") | name.endsWith("ич") |
                name.endsWith("вна") | name.endsWith("ова") | name.endsWith("ева") | name.endsWith("чна");
    }

    /**
     * @return сущность ФИО для автотеста
     */
    public Fio getFullNameAutotest() {
        List<String> fullName = List.of(fakerRu.get().name().nameWithMiddle().split(" "));
        Fio fio;
        if (isPatronymic(fullName.get(1))) {//iof
            fio = new Fio(fullName.get(2) + "-Автотест", fullName.get(0), fullName.get(1));
        } else {
            fio = new Fio(fullName.get(0) + "-Автотест", fullName.get(1), fullName.get(2));
        }
        return fio;
    }

    /**
     * @return сущность обычные ФИО
     */
    public Fio getRandomFIO() {
        List<String> fullName = List.of(fakerRu.get().name().nameWithMiddle().split(" "));
        Fio fio;
        if (isPatronymic(fullName.get(1))) {//iof
            fio = new Fio(fullName.get(2), fullName.get(0), fullName.get(1));
        } else {
            fio = new Fio(fullName.get(0), fullName.get(1), fullName.get(2));
        }
        return fio;
    }

    /**
     * Возвращает случайное имя на латинском
     */
    public String getRandomFirstNameEu() {
        return faker.get().name().firstName();
    }

    /**
     * Возвращает случайную фамилию на латинском
     */
    public String getRandomLastNameEu() {
        return faker.get().name().lastName();
    }

    /**
     * Возвращает случайное имя на русском
     */
    public String getRandomFirstName() {
        return fakerRu.get().name().firstName();
    }

    /**
     * Возвращает случайную фамилию на русском
     */
    public String getRandomLastName() {
        return fakerRu.get().name().lastName();
    }

    /**
     * Возвращает гендер по отчеству
     *
     * @param patronymic - отчество
     * @param isRussian  - если true, то вернет гендер на русском языке
     */
    public String getGender(String patronymic, boolean isRussian) {
        String genderCode;
        if (patronymic.endsWith("вич") | patronymic.endsWith("ов") | patronymic.endsWith("ев") | patronymic.endsWith("ич") | patronymic.endsWith("лы")) {
            genderCode = isRussian ? "Мужской" : "MALE";
        } else if (patronymic.endsWith("вна") | patronymic.endsWith("ова") | patronymic.endsWith("ева") | patronymic.endsWith("чна") | patronymic.endsWith("зы")) {
            genderCode = isRussian ? "Женский" : "FEMALE";
        } else {
            genderCode = "Unrecognized gender code";
        }

        return genderCode;
    }

    public String getPhoneTenNumber() {
        return convertPhoneNumber(false);
    }

    public String getFullPhoneNumber() {
        return convertPhoneNumber(true);
    }

    private String convertPhoneNumber(boolean isFullPhone) {
        String phone = fakerRu.get().phoneNumber().phoneNumberInternational()
                .replaceAll(" ", "")
                .replaceAll("-", "");
        if (isFullPhone)
            return phone.replaceFirst("\\+", "");
        else
            return phone.replaceFirst("\\+7", "");
    }

    public String convertPhoneTenNumber(String phone) {
        if (phone.charAt(0) == '7') phone = phone.substring(1);
        StringBuilder sb = new StringBuilder(phone);
        sb.insert(0, "(")
                .insert(4, ") ")
                .insert(9, "-")
                .insert(12, "-");
        return sb.toString();
    }

    /**
     * Возвращает возраст от 10 до 120
     */
    public Integer getRandomAge() {
        return fakerRu.get().number().numberBetween(10, 120);
    }

    /**
     * Возвращает значение от 100 до 999
     */
    public Integer getValue1XX() {
        return fakerRu.get().number().numberBetween(100, 999);
    }

    /**
     * Возвращает значение от 10 до 99
     */
    public String getValue1X() {
        return String.valueOf(fakerRu.get().number().numberBetween(10, 99));
    }


    /**
     * Возвращает значение от 1 до 9
     */
    public Integer getValueX() {
        return fakerRu.get().number().numberBetween(1, 9);
    }

    /**
     * Возвращает случайный пароль
     */
    public String getPassword() {
        return new Random().ints(10, 33, 122)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }

    /**
     * Возвращает значение зарплаты
     */
    public Integer getSalary() {
        return fakerRu.get().number().numberBetween(10000, 500000);
    }

    /**
     * Возвращает случайно сгенерированный UUID
     */
    public String generateRowId() {
        return UUID.randomUUID().toString();
    }

    public String generateRealEmail(String number) {
        String[] mail = TestConfig.config.mailLogin().split("@");
        return mail[0] + "+" + number + "@" + mail[1];
    }

    public String generateRandomString(int length, boolean letters, boolean numbers) {
        return RandomStringUtils.random(length, letters, numbers);
    }
}
