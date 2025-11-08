package ru.t1.consulting.talentforce.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.ConfigFactory;

@Config.Sources({"file:src/test/resources/stands/${stand}.properties", "system:properties", "system:env"})
public interface TestConfig extends Config {
    TestConfig config = ConfigFactory.create(TestConfig.class, System.getProperties());


    @Key("key")
    String key();

    @DefaultValue("10000")
    long timeout();

    @DefaultValue(value = "4")
    @Key("parallel.number")
    int numberOfParallel();

    @DefaultValue("60000")
    long pageLoadTimeout();

    @DefaultValue("false")
    boolean headless();

    //---------------------------------------------------- SELENOID ---------------------------------------------------

    @DefaultValue("chrome")
    @Key("webdriver.browser.name")
    String browser();

    @Key("webdriver.url")
    String selenoidUrl();

    @DefaultValue("true")
    @Key("selenoid.enableVNC")
    boolean enableVNC();

    @DefaultValue("false")
    @Key("selenoid.enableVideo")
    boolean enableVideo();

    @DefaultValue("128.0")
    @Key("selenoid.browserVersion")
    String browserVersion();


    //---------------------------------------------------- URL --------------------------------------------------------

    @Key("url")
    String url();

    @Key("url.proxy")
    String urlProxy();

    @Key("url.lkk")
    String urlLkk();

    @Key("url.back")
    String urlBack();

    //---------------------------------------------------- DATABASE ---------------------------------------------------

    @Key("database.outer.url")
    String databaseOuterUrl();

    @Key("database.inner.url")
    String databaseInnerUrl();

    @Key("database.user")
    String databaseUser();

    @Key("database.pass")
    String databasePass();

    //---------------------------------------------------- API --------------------------------------------------------

    @Key("api.base.uri")
    String apiBaseUri();

    @Key("api.clientId")
    String apiClientId();

    @Key("api.grantType")
    String apiGrantType();

    @Key("api.clientSecret")
    String apiClientSecret();

    //------------------------------------------------- MAIL --------------------------------------------------------

    @Key("mail.standName")
    String mailStandName();

    @Key("mail.standAddress")
    String mailStandAddress();

    @Key("mail.login")
    String mailLogin();

    @Key("mail.password")
    String mailPassword();

    @Key("mail.imap.server")
    String mailImapServer();

    @Key("mail.smtp.server")
    String mailSmtpServer();

    @Key("mail.smtp.port")
    String mailSmtpPort();

    @Key("mail.folder")
    String mailFolder();

    @Key("mail.timeout")
    int mailTimeout();

    //---------------------------------------------------- COMMENT_DATABASE ---------------------------------------------------

    @Key("commentDatabase.outer.url")
    String commentDataBaseOuterUrl();

    @Key("commentDatabase.inner.url")
    String commentDataBaseInnerUrl();

    @Key("commentDatabase.user")
    String commentDataBaseUser();

    @Key("commentDatabase.pass")
    String commentDataBasePass();
}
