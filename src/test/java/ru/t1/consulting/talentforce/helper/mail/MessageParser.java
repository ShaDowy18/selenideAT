package ru.t1.consulting.talentforce.helper.mail;

import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMultipart;
import javax.mail.internet.MimeUtility;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MessageParser {
    @SneakyThrows
    public static Document getHtmlDocument(Message message) {
        String text = null;
        if (message.isMimeType("text/plain")) {
            text = message.getContent().toString();
        } else if (message.isMimeType("multipart/*")) {
            MimeMultipart mimeMultipart = (MimeMultipart) message.getContent();
            BodyPart bp = mimeMultipart.getBodyPart(0);
            text = decode(IOUtils.toString(bp.getInputStream(), StandardCharsets.UTF_8));
        }
        return Jsoup.parse(text);
    }

    private static String decode(String text) {
        if (text.length() == 0) {
            return text;
        }
        try {
            byte[] asciiBytes = text.getBytes(StandardCharsets.UTF_8);
            InputStream decodedStream = MimeUtility.decode(new ByteArrayInputStream(asciiBytes), "quoted-printable");
            byte[] tmp = new byte[asciiBytes.length];
            int n = decodedStream.read(tmp);
            byte[] res = new byte[n];
            System.arraycopy(tmp, 0, res, 0, n);
            return new String(res, StandardCharsets.UTF_8);
        } catch (IOException | MessagingException e) {
            return text;
        }
    }
}
