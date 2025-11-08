package ru.t1.consulting.talentforce.helper.mail;

import lombok.Builder;
import lombok.Data;

import javax.mail.Message;
import javax.mail.MessagingException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static ru.t1.consulting.talentforce.helper.mail.MessageParser.getHtmlDocument;

@Builder
@Data
public class MessageFilter {
    private String subject;
    private String keyword;


    public List<Message> filter(List<Message> messageList) {
        Stream<Message> messageStream = messageList.stream();
        if (subject != null) {
            messageStream = messageStream
                    .filter(message -> {
                        try {
                            return message.getSubject().contains(subject);
                        } catch (MessagingException e) {
                            e.printStackTrace();
                        }
                        return false;
                    });
        }
        if (keyword != null) {
            messageStream = messageStream
                    .filter(message -> getHtmlDocument(message).body().wholeText().contains(keyword));
        }
        return messageStream.collect(Collectors.toList());

    }
}
