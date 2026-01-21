
import java.sql.*;
import java.time.LocalDate;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import java.time.format.DateTimeFormatter;

public class ReminderEmailTask implements Runnable {

    @Override
    public void run() {
        try {
            System.out.println("ReminderEmailTask started.");

            Class.forName("com.mysql.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            LocalDate tomorrow = LocalDate.now().plusDays(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            String dateStr = tomorrow.format(formatter);

            System.out.println("Looking for appointments on: " + dateStr);

            String query = "SELECT child_name, hospital, hospital_branch, appointment_date, vaccine, parent_email FROM book_appointments WHERE appointment_date=? AND status='approved'";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, dateStr);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String childName = rs.getString("child_name");
                String hospital = rs.getString("hospital");
                String date = rs.getString("appointment_date");
                String vaccine = rs.getString("vaccine");
                String parentEmail = rs.getString("parent_email");

                String subject = "Vaccination Appointment Reminder";
                String message = "Dear Parent,\n\nThis is a reminder that your child \"" + childName + "\" has a vaccination appointment scheduled for tomorrow.\n\n"
                        + "Hospital: " + hospital + "\nDate: " + date + "\nVaccine: " + vaccine + "\n\nPlease be on time.\n\nThank you!";

                boolean mailStatus = sendEmail(parentEmail, subject, message);
                System.out.println("Email to " + parentEmail + ": " + (mailStatus ? "Sent" : "Failed"));
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean sendEmail(String to, String subject, String messageBody) {
        final String fromEmail = "dd.customerinfo@gmail.com";
        final String emailPassword = "gvue tqwq fozt atpn"; // Your App Password

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, emailPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(messageBody);
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }
}
