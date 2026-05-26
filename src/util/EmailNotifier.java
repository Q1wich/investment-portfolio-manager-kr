package util;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailNotifier {

    private static final String FROM_EMAIL =
            "valerameteor48@gmail.com";

    private static final String APP_PASSWORD =
            "mfnv mymp swme jgpn";

    private static final String TO_EMAIL =
            "andrii.soltys.oi.2023@lpnu.ua";

    public static void sendCriticalError(
            String subject,
            Exception exception
    ) {

        Properties properties = new Properties();

        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");

        Session session = Session.getInstance(
                properties,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication
                    getPasswordAuthentication() {

                        return new PasswordAuthentication(
                                FROM_EMAIL,
                                APP_PASSWORD
                        );
                    }
                }
        );

        try {

            Message message = new MimeMessage(session);

            message.setFrom(new InternetAddress(FROM_EMAIL));

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(TO_EMAIL)
            );

            message.setSubject(subject);

            message.setText(
                    "Critical database error occurred:\n\n" + exception.getMessage()
            );

            Transport.send(message);

            System.out.println("Error email sent successfully.");

        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}