package ru.t1.consulting.talentforce.helper.mail;

import com.sun.mail.imap.IdleManager;
import lombok.SneakyThrows;
import org.jsoup.nodes.Document;
import ru.t1.consulting.talentforce.config.TestConfig;

import javax.mail.*;
import javax.mail.event.MessageCountEvent;
import javax.mail.event.MessageCountListener;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.*;

import static java.util.concurrent.Executors.newSingleThreadExecutor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;
import static ru.t1.consulting.talentforce.helper.mail.MessageParser.getHtmlDocument;

public class MailHelper {
    private static final String IMAP_SERVER = TestConfig.config.mailImapServer();
    private static final String SMTP_SERVER = TestConfig.config.mailSmtpServer();
    private static final String PASSWORD = TestConfig.config.mailPassword();
    private final String email;
    private final String emailWithoutAlias;
    private final List<Message> messages = new ArrayList<>();
    private Session imapSession;
    private Session smtpSession;
    private Folder folder;
    private Store store;
    private IdleManager idleManager;


    public MailHelper(String email) {
        this.email = email;
        emailWithoutAlias = TestConfig.config.mailLogin();
        assertThat(emailWithoutAlias)
                .as("Expected: Можно работать только с почтой " + emailWithoutAlias + " и с алиасами. \nActual: " + this.email)
                .isEqualTo(emailWithoutAlias);
    }

    @SneakyThrows
    private void createImapSession() {
        Properties properties = new Properties();
        properties.putAll(Map.of("mail.debug", "false",
                "mail.store.protocol", "imaps",
                "mail.imap.ssl.enable", "true",
                "mail.imap.port", "993",
                "mail.imaps.usesocketchannels", "true")
        );
        imapSession = Session.getDefaultInstance(properties);
        imapSession.setDebug(false);
        store = imapSession.getStore();
        store.connect(IMAP_SERVER, emailWithoutAlias, PASSWORD);
        folder = store.getFolder(TestConfig.config.mailFolder());
        folder.open(Folder.READ_ONLY);
    }

    @SneakyThrows
    private void createSmtpSession() {
        Properties properties = new Properties();
        properties.putAll(Map.of(
                "mail.smtp.host", SMTP_SERVER,
                "mail.smtp.ssl.enable", "true",
                "mail.smtp.starttls.enable", "true",
                "mail.smtp.port", "465",
                "mail.smtp.auth", "true")
        );
        smtpSession = Session.getInstance(properties,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(email, PASSWORD);
                    }
                });
    }

    public String getMessageBody(MessageFilter filterM) {
        return getMessage(filterM).body().wholeText().trim();
    }

    @SneakyThrows
    public MailHelper startListening() {
        createImapSession();
        folder.addMessageCountListener(new MessageCountListener() {
            @Override
            public void messagesAdded(MessageCountEvent messageCountEvent) {
                messages.addAll(List.of(messageCountEvent.getMessages()));
            }

            @Override
            public void messagesRemoved(MessageCountEvent messageCountEvent) {

            }
        });
        idleManager = new IdleManager(imapSession, newSingleThreadExecutor());
        idleManager.watch(folder);
        return this;
    }

    @SneakyThrows
    public Document getMessage(MessageFilter filterM) {
        if (idleManager == null) {
            throw new IllegalStateException("Необходимо вызвать метод startListening() перед вызовом метода getMessage()");
        }
        try {
            int timeOut = TestConfig.config.mailTimeout();
            int viewPeriod = 1000;
            List<Message> messagesFromManager;
            Message message = null;
            for (int i = 0; i < timeOut / viewPeriod; i++) {
                if (messages.size() > 0) {
                    messagesFromManager = filterM.filter(messages);
                    if (messagesFromManager.size() > 0) {
                        message = messagesFromManager.get(messagesFromManager.size() - 1);
                        break;
                    } else {
                        Thread.sleep(viewPeriod);
                    }
                    if (i == timeOut / viewPeriod - 1) {
                        fail("таймаут ожидания письма " + timeOut + " мс: " +
                                "Список новых сообщений за период данный времени:\n" +
                                Arrays.toString(messages.stream().map(message1 -> {
                                    try {
                                        return message1.getSubject() + ": " + getHtmlDocument(message1).body().wholeText().trim();
                                    } catch (MessagingException e) {
                                        throw new RuntimeException(e);
                                    }
                                }).toArray()));
                    }
                } else {
                    Thread.sleep(viewPeriod);
                }
                if (i == timeOut / viewPeriod - 1) {
                    fail("Таймаут ожидания письма " + timeOut + " мс: " +
                            "Новых писем не было обнаружено");
                }
            }
            assertThat(message).isNotNull();
            return getHtmlDocument(message);
        } finally {
            messages.clear();
            idleManager.stop();
            folder.close(true);
            store.close();
        }
    }

    @SneakyThrows
    public void sendMessage(String recipientEmail, String subject, String text) {
        createSmtpSession();
        MimeMessage message = new MimeMessage(smtpSession);
        message.setFrom(new InternetAddress(emailWithoutAlias, email));
        message.addRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
        message.setSubject(subject);
        message.setText(text);
        Transport.send(message);
        createImapSession();
        Folder folder = store.getFolder("Sent");
        folder.open(Folder.READ_WRITE);
        folder.appendMessages(new Message[]{message});
    }
}
