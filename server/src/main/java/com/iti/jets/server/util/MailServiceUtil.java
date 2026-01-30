package com.iti.jets.server.util;

import com.iti.jets.server.config.DBConnection;
import com.iti.jets.server.model.entity.UserEntity;
import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class MailServiceUtil {

    private static String SMTP_USERNAME;
    private static String SMTP_PASSWORD;

    private static void getData(){
        Properties props = new Properties();

        try (InputStream input = MailServiceUtil.class.getClassLoader().getResourceAsStream("smtp_config.properties")) {
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        SMTP_USERNAME = props.getProperty("smtp.username");
        SMTP_PASSWORD = props.getProperty("smtp.password");
    }

    public static void sendMailInvitation(UserEntity sender, UserEntity receiver) {
        getData();

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USERNAME, SMTP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress(SMTP_USERNAME));
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(receiver.getEmail())
            );

            message.setSubject("📩 New Friend Request");

            String emailBody = """
                    Hello %s,

                    You have received a new friend request on JetChat application 🎉

                    👤 From: %s

                    Open the application to accept or reject the request.

                    Best regards,
                    JetChat Team
                    """.formatted(
                    receiver.getUserName(),
                    sender.getUserName()
            );

            message.setText(emailBody);

            Transport.send(message);

            System.out.println("Friend request email sent to " + receiver.getEmail());

        } catch (MessagingException e) {
            System.err.println("Failed to send email invitation");
            e.printStackTrace();
        }
    }
}
