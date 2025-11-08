package ru.t1.consulting.talentforce.api.testdata;

import ru.t1.consulting.talentforce.api.dto.lkk.AnswerDto;
import ru.t1.consulting.talentforce.api.dto.lkk.UploadFileDto;
import ru.t1.consulting.talentforce.api.dto.lkk.ValueFileDto;
import ru.t1.consulting.talentforce.api.dto.lkk.ValuePage4Dto;
import ru.t1.consulting.talentforce.db.model.CandidateModel;

import java.math.BigInteger;
import java.util.List;

import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;

public class CandidateQuestionnaireAnswers {

    public static List<List<AnswerDto>> generateAnswer(List<String> answerID, CandidateModel candidate) {
        String birthDate = convertDate(String.valueOf(candidate.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy");
        List<AnswerDto> page0 = List.of(
                //Фамилия
                AnswerDto.builder()
                        .answerId(answerID.get(0))
                        .id("3ec96279-45f9-7fa5-8f2b-60a78ee39617")
                        .value(candidate.getLast_name())
                        .answerType("line_answer")
                        .relatedFromCandidateField("last_name").build(),
                //Имя
                AnswerDto.builder()
                        .answerId(answerID.get(1))
                        .id("3cbbe6da-8e6e-b46e-6ed3-60a78cbbc9ed")
                        .value(candidate.getFirst_name())
                        .answerType("line_answer")
                        .relatedFromCandidateField("first_name").build(),
                //Отчество
                AnswerDto.builder()
                        .answerId(answerID.get(2))
                        .id("165585ec-54ee-3585-611f-60a78fb96a57")
                        .value(candidate.getMiddle_name())
                        .answerType("line_answer")
                        .relatedFromCandidateField("middle_name").build(),
                //ФИО
                AnswerDto.builder()
                        .answerId(null)
                        .id("62135304-98db-a525-d94d-6090ea6b688c")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Укажите Вашу прежнюю фамилию / фамилии, дату и причину изменения
                AnswerDto.builder()
                        .answerId(null)
                        .id("2ef843d1-3b50-8329-5b6b-609272f09009")
                        .value(null)
                        .answerType("text_answer")
                        .relatedFromCandidateField("").build(),
                //Вы когда-нибудь меняли фамилию?
                AnswerDto.builder()
                        .answerId(null)
                        .id("e204bd59-bba0-0961-b44e-6092727c5906")
                        .value("6d206704-9ad0-0d26-45c4-60927d38af3a")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Дата рождения
                AnswerDto.builder()
                        .answerId(answerID.get(3))
                        .id("853f064d-4de8-562a-fa10-609272ce227d")
                        .value(birthDate)
                        .answerType("date_answer")
                        .relatedFromCandidateField("birth_date").build(),
                //Место рождения (как в паспорте)
                AnswerDto.builder()
                        .answerId(null)
                        .id("80866f2d-021e-77ae-dad2-609273d74f74")
                        .value("Рязань")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Гражданином какой страны Вы являетесь?
                AnswerDto.builder()
                        .answerId(null)
                        .id("8512d908-82f5-f691-50cd-609273365c15")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Ваше гражданство
                AnswerDto.builder()
                        .answerId(null)
                        .id("37d4d306-5484-026c-76dd-609273b7213d")
                        .value("cd98f6d6-39fe-b3ec-460f-60927df0db92")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Когда и по какой причине Вы меняли гражданство?
                AnswerDto.builder()
                        .answerId(null)
                        .id("2995b5eb-711c-5c2c-917b-6092747a9abc")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Вы когда-нибудь меняли гражданство?
                AnswerDto.builder()
                        .answerId(null)
                        .id("5474da19-2ac5-4dcf-3685-609273f3fc86")
                        .value("4bb6fffa-83d2-0767-557f-60927d0f8fc2")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Серия и номер паспорта
                AnswerDto.builder()
                        .answerId(null)
                        .id("a0e116e7-1392-0a99-f924-609274f8209a")
                        .value("12 34 567899")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Дата выдачи
                AnswerDto.builder()
                        .answerId(null)
                        .id("d5076c7c-22d4-bbc5-76ab-60927459fb4a")
                        .value("11.12.2007")
                        .answerType("date_answer")
                        .relatedFromCandidateField("").build(),
                //Место выдачи
                AnswerDto.builder()
                        .answerId(null)
                        .id("7473c2d0-6f6a-653c-bfa8-609274592ce1")
                        .value("РОВД города Рязани")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Регион
                AnswerDto.builder()
                        .answerId(null)
                        .id("8bc9b5f0-0f22-5dcf-4551-60cb199d7698")
                        .value("Рязанская область")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Город/Поселок/Село
                AnswerDto.builder()
                        .answerId(null)
                        .id("7e629f89-2bc1-6ac6-4f65-60cb19d8dc49")
                        .value("Рязаньь")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Район
                AnswerDto.builder()
                        .answerId(null)
                        .id("34b9b728-22e8-66e7-d4e7-60cb29c77703")
                        .value("Октябрьский")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Улица
                AnswerDto.builder()
                        .answerId(null)
                        .id("17c8bfc9-898b-5d1e-47c1-609277c2d0d8")
                        .value("Новоелов")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Дом
                AnswerDto.builder()
                        .answerId(null)
                        .id("2b994945-a839-2970-0224-60cb1abad29d")
                        .value("60к1")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Квартира
                AnswerDto.builder()
                        .answerId(null)
                        .id("8070efcb-1b12-0797-6fcb-609277e7f3e4")
                        .value("123")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Адрес регистрации
                AnswerDto.builder()
                        .answerId(null)
                        .id("bf960a49-baca-1af8-3de9-60927580a4d0")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Регион
                AnswerDto.builder()
                        .answerId(null)
                        .id("8942ba82-6e28-9d49-a18d-60cb1b6f84cd")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Город/Поселок/Село
                AnswerDto.builder()
                        .answerId(null)
                        .id("8987652f-13dc-101c-d43d-60cb1bfaad05")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Район
                AnswerDto.builder()
                        .answerId(null)
                        .id("83947d1b-3763-26d6-657c-60cb1b2843d5")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Улица
                AnswerDto.builder()
                        .answerId(null)
                        .id("10864ab4-1b3e-41b2-ff58-60cb1bf76c43")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Дом
                AnswerDto.builder()
                        .answerId(null)
                        .id("6c0d0e8c-aee6-b3ab-b122-60cb1b16fd27")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Квартира
                AnswerDto.builder()
                        .answerId(null)
                        .id("449b4cc3-6245-3223-2fe1-60cb1b5d5e7f")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Адрес фактического проживания совпадает с адресом регистрации?
                AnswerDto.builder()
                        .answerId(null)
                        .id("99bf5ae4-5e1d-3019-22ab-609276f029a4")
                        .value("d2c9f5b9-cc2b-42b4-87f8-60927d3a51be")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Мобильный номер телефона
                AnswerDto.builder()
                        .answerId(null)
                        .id("62629a04-3991-616b-6934-60cb1ce83786")
                        .value("+7 123 456 78 99")
                        .answerType("line_answer")
                        .relatedFromCandidateField("main_phone").build(),
                //Доп. номер телефона для связи
                AnswerDto.builder()
                        .answerId(null)
                        .id("6653e032-6acb-ac81-077a-60cb1c5d3237")
                        .value("+7 123 456 78 77")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //E-mail
                AnswerDto.builder()
                        .answerId("ce01fad5-357e-216a-7f25-62ea0fa72234")
                        .id("1058d835-f4b2-dcaf-e452-609278bd9ecb")
                        .value("apavlovichev@t1-consulting.ru")
                        .answerType("line_answer")
                        .relatedFromCandidateField("main_email").build(),
                //Контакты
                AnswerDto.builder()
                        .answerId(null)
                        .id("6eb749f2-ca8e-641f-e620-60cb1c65bf83")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //СНИЛС
                AnswerDto.builder()
                        .answerId(null)
                        .id("4a6b3fd5-eb81-72db-c41b-6092788a2bfd")
                        .value("344-324-242 42")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //ИНН
                AnswerDto.builder()
                        .answerId(null)
                        .id("ca9c26af-29a3-6ab9-2eb5-609278f5a24d")
                        .value("424242342424")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Расскажите подробнее, где и кем
                AnswerDto.builder()
                        .answerId(null)
                        .id("8890267b-e768-139f-e67a-6092793d7f18")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Укажите ИНН организации
                AnswerDto.builder()
                        .answerId(null)
                        .id("3679b185-76d9-a42b-8650-60e430d36d3a")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Являетесь ли Вы руководителем или учредителем какой-либо коммерческой структуры?
                AnswerDto.builder()
                        .answerId(null)
                        .id("15bfc15a-b669-2843-ab43-609278cf157b")
                        .value("22353c68-ab6c-9c5a-86eb-60927d137703")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Номер и серия
                AnswerDto.builder()
                        .answerId(null)
                        .id("59cfd2d8-8609-141c-1809-609279a25d2f")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Дата выдачи
                AnswerDto.builder()
                        .answerId(null)
                        .id("5e5f924e-6921-310d-c30b-60927a329ac4")
                        .value(null)
                        .answerType("date_answer")
                        .relatedFromCandidateField("").build(),
                //Место выдачи
                AnswerDto.builder()
                        .answerId(null)
                        .id("b648d2a7-63a5-d84b-2777-60927a076150")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //У Вас есть заграничный паспорт?
                AnswerDto.builder()
                        .answerId(null)
                        .id("90ff1d70-b23e-d53c-e8f1-609279a2df4d")
                        .value("9be2d879-fa8a-5b9b-aaa9-60927ea6b4f0")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Ваше отношение к воинской обязанности и воинское звание (при наличии)
                AnswerDto.builder()
                        .answerId(null)
                        .id("8de1401d-edaa-30d9-5aae-60927ad15d3c")
                        .value("Служил")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Какой иностранный язык Вы знаете?
                AnswerDto.builder()
                        .answerId(null)
                        .id("8e848ea1-187c-2fa3-f0fd-60927b36ec05")
                        .value("Английский")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Ваш уровень владения
                AnswerDto.builder()
                        .answerId(null)
                        .id("e94f03da-8eb9-6aaf-e506-60927b585137")
                        .value("37245f75-9446-468a-9559-60927eefbf1f")
                        .answerType("dropdown_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Знание языков
                AnswerDto.builder()
                        .answerId(null)
                        .id("321b28b0-8c00-5e34-6832-60b8af511c91")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Были ли Вы за границей?
                AnswerDto.builder()
                        .answerId(null)
                        .id("296c5787-b8d7-0619-483d-60cb2458f1fb")
                        .value("4ce85b00-7ac3-b77c-a9cf-60cb246d2d9c")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Страна
                AnswerDto.builder()
                        .answerId(null)
                        .id("2290432b-2b5c-41f4-cb2f-60cb246fb761")
                        .value(null)
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Начало периода
                AnswerDto.builder()
                        .answerId(null)
                        .id("aaf59d9f-119c-777f-d46e-60cb25679ce1")
                        .value(null)
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Конец периода
                AnswerDto.builder()
                        .answerId(null)
                        .id("cb648901-cc49-6273-6a32-60d97b1e6cb1")
                        .value(null)
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Расскажите о Ваших туристических поездках за последний год и/или перечислите Ваши места учебы / работы за границей в течение последних 5 лет
                AnswerDto.builder()
                        .answerId(null)
                        .id("7b9015ff-86e1-63ff-24fe-60dd61f2a2e3")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Цель поездки
                AnswerDto.builder()
                        .answerId(null)
                        .id("3f236faa-2c85-c5a3-69b8-60cb25d82382")
                        .value(null)
                        .answerType("text_answer")
                        .subGroupNum(BigInteger.valueOf(0))
                        .relatedFromCandidateField("").build(),
                //Возбуждались ли в отношении Вас дела об уголовной, административной или иной ответственности?
                AnswerDto.builder()
                        .answerId(null)
                        .id("b4e5c8bb-80ba-797e-f28f-60927cfb5b28")
                        .value("5aca0645-c3b8-71b3-1d15-60927e86d00a") // Да
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Когда и за что?
                AnswerDto.builder()
                        .answerId(null)
                        .id("8489f88d-445b-1e5a-9324-60927cfe1fd4")
                        .value("За пост Вконтакте")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Возбуждались ли в отношении Ваших близких родственников дела об уголовной, административной или иной ответственности?
                AnswerDto.builder()
                        .answerId(null)
                        .id("2f8707a3-c25a-2dc9-5487-60927c680360")
                        .value("cc473024-a99c-2a79-20a5-60927e4f3c30") // Да
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Кто, когда и за что?
                AnswerDto.builder()
                        .answerId(null)
                        .id("34dd521f-c22c-d4b9-cca4-60927c688a34")
                        .value("За пост Вконтакте")
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build());

        List<AnswerDto> page1 = List.of(
                //Уровень образования
                AnswerDto.builder()
                        .answerId(null)
                        .id("7e081f6e-68d5-2aa0-5cab-60bf3fb449be")
                        .value("264fcecb-ee2d-81c7-5ebe-60cb3c01acd8")
                        .answerType("dropdown_answer")
                        .relatedFromCandidateField("").build(),
                AnswerDto.builder()
                        .answerId(null)
                        .id("271bf4a4-e418-cc17-7975-60d5d51e4ecd")
                        .value("РГУ им. С.А. Есенина")
                        .answerType("text_answer")
                        .subGroupNum(new BigInteger("0")).build(),
                //Название учебного заведения
                AnswerDto.builder()
                        .answerId(null)
                        .id("f0fad8ef-9e39-184c-47f1-60bf447d8f81")
                        .value(null)
                        .answerType("date_answer")
                        .relatedFromCandidateField("").build(),
//                //ФИО
//                AnswerDto.builder()
//                        .answerId(null)
//                        .id("62135304-98db-a525-d94d-6090ea6b688c")
//                        .value(null)
//                        .answerType("line_answer")
//                        .relatedFromCandidateField("").build(),
                //Учусь по настоящее время
                AnswerDto.builder()
                        .answerId(null)
                        .id("83d47271-f381-6536-5c67-60f7dd595345")
                        .value("db35958d-539c-5a5a-d452-60f7de0bacb2")
                        .answerType("option_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Номер диплома
                AnswerDto.builder()
                        .answerId(null)
                        .id("98dc91aa-62e9-fd24-03bf-60bf445b78cd")
                        .value(null)
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Квалификация по диплому
                AnswerDto.builder()
                        .answerId(null)
                        .id("e6b9186d-e07c-b449-ca90-60bf44495329")
                        .value("Специалист")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Специальность по диплому
                AnswerDto.builder()
                        .answerId(null)
                        .id("34ea5c07-72cf-c753-0b78-60bf45172b81")
                        .value("Реклама и PR")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Информация об учебном заведении
                AnswerDto.builder()
                        .answerId(null)
                        .id("88a4e947-9d89-f739-9036-60bf3f529f03")
                        .value(null)
                        .answerType("text_answer")
                        .relatedFromCandidateField("").build(),
//                //Ваше гражданство
//                AnswerDto.builder()
//                        .answerId(null)
//                        .id("37d4d306-5484-026c-76dd-609273b7213d")
//                        .value("cd98f6d6-39fe-b3ec-460f-60927df0db92")
//                        .answerType("option_answer")
//                        .subGroupNum(new BigInteger("0"))
//                        .relatedFromCandidateField("").build(),
                //Перечислите, пожалуйста
                AnswerDto.builder()
                        .answerId(null)
                        .id("96e4c0e9-5d98-f29f-e486-60bf4795d095")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Есть ли у Вас дополнительное образование, документы о повышении квалификации?
                AnswerDto.builder()
                        .answerId(null)
                        .id("397fe94d-bffe-3ec7-2566-60bf46e14571")
                        .value("94f4add9-98cc-1ace-0d03-60c05b529f44")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build()
        );

        List<AnswerDto> page2 = List.of(
                //Уровень образования
//                AnswerDto.builder()
//                        .answerId(null)
//                        .id("7e081f6e-68d5-2aa0-5cab-60bf3fb449be")
//                        .value("264fcecb-ee2d-81c7-5ebe-60cb3c01acd8")
//                        .answerType("dropdown_answer")
//                        .relatedFromCandidateField("").build(),
                //Выберите тип родственной связи
                AnswerDto.builder()
                        .answerId(null)
                        .id("e3fce453-5eaf-8f2a-e0c0-60bf4e5d8ead")
                        .value("bcc1cbc7-253a-fcd5-20db-60c05dc05426")
                        .answerType("dropdown_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Фамилия
                AnswerDto.builder()
                        .answerId(null)
                        .id("97ad6e18-a386-030d-aee2-60bf4c788a66")
                        .value("ФамилияМатери")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Имя
                AnswerDto.builder()
                        .answerId(null)
                        .id("1a69f9de-2911-e2dd-5a25-60bf4d9a691c")
                        .value("ИмяМатери")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Отчество
                AnswerDto.builder()
                        .answerId(null)
                        .id("3b0b485b-63ec-0a77-86f2-60bf4d9e0739")
                        .value("ОтчествоМатери")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //ФИО Родственника
                AnswerDto.builder()
                        .answerId(null)
                        .id("416bdace-076a-8068-a270-60cb4153331d")
                        .value(null)
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Укажите  прежнюю фамилию / фамилии и причину изменения
                AnswerDto.builder()
                        .answerId(null)
                        .id("b3d1e42a-b44f-8cd7-6614-60d5d8196a76")
                        .value("ПрежняяФамилияМатери")
                        .answerType("text_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Менял/ла когда-либо фамилию?
                AnswerDto.builder()
                        .answerId(null)
                        .id("c450c0f5-d583-5b0e-5929-60cb401744cc")
                        .value("550f63db-d185-803f-1797-60d5d74c2980")
                        .answerType("option_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Дата рождения
                AnswerDto.builder()
                        .answerId(null)
                        .id("7aa7b351-45e3-3c69-5713-60bf4e1b3a9b")
                        .value("11.11.1950")
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Место рождения
                AnswerDto.builder()
                        .answerId(null)
                        .id("ec5f774b-a5fc-3160-9aa4-60d5d8cc7b22")
                        .value("Рязань")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Адрес места жительства
                AnswerDto.builder()
                        .answerId(null)
                        .id("b33f028d-4930-bcc4-6f30-60bf51f5aec4")
                        .value("рязань, ул. Новая, д.11")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Мобильный номер телефона
                AnswerDto.builder()
                        .answerId(null)
                        .id("225704af-4c73-e508-620d-60cb40627112")
                        .value("+7 312 312 31 23")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Название компании
                AnswerDto.builder()
                        .answerId(null)
                        .id("7fee790a-99b8-2923-73bd-60bfaeb0dcc1")
                        .value("ООО \"Рога и копыта\"")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Должность
                AnswerDto.builder()
                        .answerId(null)
                        .id("ab0e0b83-6bde-e8dd-62dc-60bfae7ea640")
                        .value("Оператор")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Адрес организации
                AnswerDto.builder()
                        .answerId(null)
                        .id("de4f4996-cb8b-ce20-9931-60bfae10d3eb")
                        .value("Рязань, Вознесенская 654")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Занятость
                AnswerDto.builder()
                        .answerId(null)
                        .id("1ece7b1a-2746-5358-c3dc-60bfa96e8db7")
                        .value("816d0268-a7b4-b02f-906a-60bfa90cd4bd")
                        .answerType("option_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Выберите тип родственной связи
                AnswerDto.builder()
                        .answerId(null)
                        .id("e3fce453-5eaf-8f2a-e0c0-60bf4e5d8ead")
                        .value("bf94e186-1d32-4725-4fbc-60c05ddc2288")
                        .answerType("dropdown_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Фамилия
                AnswerDto.builder()
                        .answerId(null)
                        .id("97ad6e18-a386-030d-aee2-60bf4c788a66")
                        .value("ФамилияОтца")
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Имя
                AnswerDto.builder()
                        .answerId(null)
                        .id("1a69f9de-2911-e2dd-5a25-60bf4d9a691c")
                        .value("ИмяОтца")
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Отчество
                AnswerDto.builder()
                        .answerId(null)
                        .id("3b0b485b-63ec-0a77-86f2-60bf4d9e0739")
                        .value("ОтчествоОтца")
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //ФИО Родственника
                AnswerDto.builder()
                        .answerId(null)
                        .id("416bdace-076a-8068-a270-60cb4153331d")
                        .value(null)
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Укажите  прежнюю фамилию / фамилии и причину изменения
                AnswerDto.builder()
                        .answerId(null)
                        .id("b3d1e42a-b44f-8cd7-6614-60d5d8196a76")
                        .value(null)
                        .answerType("text_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Менял/ла когда-либо фамилию?
                AnswerDto.builder()
                        .answerId(null)
                        .id("c450c0f5-d583-5b0e-5929-60cb401744cc")
                        .value("564663fd-c5d6-ec07-bed5-60d5d780ea80")
                        .answerType("option_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Дата рождения
                AnswerDto.builder()
                        .answerId(null)
                        .id("7aa7b351-45e3-3c69-5713-60bf4e1b3a9b")
                        .value("12.12.1950")
                        .answerType("date_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Место рождения
                AnswerDto.builder()
                        .answerId(null)
                        .id("ec5f774b-a5fc-3160-9aa4-60d5d8cc7b22")
                        .value("Рязань")
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Адрес места жительства
                AnswerDto.builder()
                        .answerId(null)
                        .id("b33f028d-4930-bcc4-6f30-60bf51f5aec4")
                        .value("рязань, ул. Новая, д.11")
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Мобильный номер телефона
                AnswerDto.builder()
                        .answerId(null)
                        .id("225704af-4c73-e508-620d-60cb40627112")
                        .value("+7 312 312 31 33")
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Название компании
                AnswerDto.builder()
                        .answerId(null)
                        .id("7fee790a-99b8-2923-73bd-60bfaeb0dcc1")
                        .value(null)
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Должность
                AnswerDto.builder()
                        .answerId(null)
                        .id("ab0e0b83-6bde-e8dd-62dc-60bfae7ea640")
                        .value(null)
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Адрес организации
                AnswerDto.builder()
                        .answerId(null)
                        .id("de4f4996-cb8b-ce20-9931-60bfae10d3eb")
                        .value(null)
                        .answerType("line_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Занятость
                AnswerDto.builder()
                        .answerId(null)
                        .id("1ece7b1a-2746-5358-c3dc-60bfa96e8db7")
                        .value("5066435a-aee0-8c7c-f9b9-60bfa9664984")
                        .answerType("option_answer")
                        .additional(true)
                        .subGroupNum(new BigInteger("1659513603695"))
                        .relatedFromCandidateField("").build(),
                //Родственник
                AnswerDto.builder()
                        .answerId(null)
                        .id("ab23940f-4bd1-4346-e073-60bf4dcb099b")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //У вас есть ближайшие родственники?
                AnswerDto.builder()
                        .answerId(null)
                        .id("93099a8e-f72a-a86d-9e7f-60d98c871348")
                        .value("Нет")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build()
        );

        List<AnswerDto> page3 = List.of(
                //Название организации / сайт
                AnswerDto.builder()
                        .answerId(null)
                        .id("1a231e47-e0a1-5745-20dd-60bf68159806")
                        .value("ООО ПредТСК")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Должность
                AnswerDto.builder()
                        .answerId(null)
                        .id("90c4383d-806d-0bbb-f62a-60bf69d2b7cf")
                        .value("Специалист по тестированию")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Адрес организации
                AnswerDto.builder()
                        .answerId(null)
                        .id("c5498b29-9078-ada5-a913-60bf69e58d75")
                        .value("Москва")
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Начало периода
                AnswerDto.builder()
                        .answerId(null)
                        .id("4683bde0-bcc8-95c3-941f-60bf6a1ff1a6")
                        .value("03.05.2022")
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Конец периода
                AnswerDto.builder()
                        .answerId(null)
                        .id("cb1a842f-c97d-fb95-387b-60bf6a19d0e2")
                        .value(null)
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //По настоящее время
                AnswerDto.builder()
                        .answerId(null)
                        .id("3a80434d-edf3-5bed-a4db-60f9516a2631")
                        .value("3ead07bb-0b7b-b98f-e66e-60f9516f7df6")
                        .answerType("option_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Основная работа
                AnswerDto.builder()
                        .answerId(null)
                        .id("43bfe933-bb10-a6ec-06f0-60cc426928fc")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Замещали ли Вы должности государственной или муниципальной службы за последние 2 года?
                AnswerDto.builder()
                        .answerId(null)
                        .id("376a475d-ffe4-8a70-db7e-60cc40861042")
                        .value("9e2a7fab-c403-b474-d517-60cc4088e599")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build(),
                //Название организации / сайт
                AnswerDto.builder()
                        .answerId(null)
                        .id("cf1e08ef-7dac-3b26-eb99-60cc4031682c")
                        .value(null)
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Должность
                AnswerDto.builder()
                        .answerId(null)
                        .id("99383f83-86e5-9f25-5d30-60cc40b62dbe")
                        .value(null)
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Адрес организации
                AnswerDto.builder()
                        .answerId(null)
                        .id("29c92e48-4855-55bd-df8a-60cc40577407")
                        .value(null)
                        .answerType("line_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Начало периода
                AnswerDto.builder()
                        .answerId(null)
                        .id("e81b11af-699b-ddf0-97b1-60cc4140834b")
                        .value(null)
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Конец периода
                AnswerDto.builder()
                        .answerId(null)
                        .id("8941eb64-0553-6f23-ab70-60cc4100e571")
                        .value(null)
                        .answerType("date_answer")
                        .subGroupNum(new BigInteger("0"))
                        .relatedFromCandidateField("").build(),
                //Государственная или муниципальная служба
                AnswerDto.builder()
                        .answerId(null)
                        .id("a6f50be3-35a4-c40f-876e-60cc409c3543")
                        .value(null)
                        .answerType("line_answer")
                        .relatedFromCandidateField("").build(),
                //Т1 Консалтинг моё первое место работы
                AnswerDto.builder()
                        .answerId(null)
                        .id("e9d52b64-1131-f4a3-9b2c-60cb469d2261")
                        .value("Нет")
                        .answerType("option_answer")
                        .relatedFromCandidateField("").build()
        );
        return List.of(page0, page1, page2, page3);
    }

    public static List<UploadFileDto> generateUploadDocuments(List<String> docId) {
        ValueFileDto valueFileDto0 = ValueFileDto.builder()
                .get("className=questionnaire&action=get_document&id=" + docId.get(0) + "&file_request=true")
                .size(746032)
                .id(docId.get(0))
                .name("test_document.docx")
                .build();
        ValueFileDto valueFileDto1 = ValueFileDto.builder()
                .get("className=questionnaire&action=get_document&id=" + docId.get(1) + "&file_request=true")
                .size(1346032)
                .id(docId.get(1))
                .name("1mb.docx")
                .build();
        List<ValuePage4Dto> valueDto = List.of(
                ValuePage4Dto.builder()
                        .id("3c156877-c8ea-0ec6-65ee-60f933946efa")
                        .subGroupNum("0")
                        .value(List.of(valueFileDto0, valueFileDto1))
                        .build()
        );
        return List.of(
                //Паспорт
                UploadFileDto.builder()
                        .answerId(List.of("9d1639e6-bf9b-b6d2-b9f5-62ea2b78b960"))
                        .id("3c156877-c8ea-0ec6-65ee-60f933946efa")
                        .value(valueDto)
                        .answerType("file_answer")
                        .relatedFromCandidateField("")
                        .build()
        );
    }
}
