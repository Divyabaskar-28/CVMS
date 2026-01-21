
import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import javax.servlet.annotation.WebServlet;
import java.net.URLEncoder;

@WebServlet("/AppointmentActionServlet")
public class AppointmentActionServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String childName = request.getParameter("child_name");
        String hospital = request.getParameter("hospital");
        String branch = request.getParameter("hospital_branch");
        String date = request.getParameter("appointment_date");
        String vaccine = request.getParameter("vaccine");
        String parentEmail = request.getParameter("parent_email");
        String action = request.getParameter("action");
       String reason = null;


        String statusUpdate = "";
        String subject = "";
        String message = "";

        switch (action) {
            case "approve":
                statusUpdate = "approved";
                subject = "Appointment Approved";
                message = "<p>Dear Parent,</p>"
                        + "<p>Your appointment for your child <b>" + childName + "</b> on <b>" + date + "</b> at <b>" + hospital + "</b> has been <span style='color:green;'>approved</span>.</p>"
                        + "<p>Thank you.</p>";
                break;
            case "reject":
                statusUpdate = "rejected";
                subject = "Appointment Rejected";
                message = "<p>Dear Parent,</p>"
                        + "<p>We regret to inform you that the appointment for your child <b>" + childName + "</b> on <b>" + date + "</b> has been <span style='color:red;'>rejected</span>.</p>"
                        + "<p>Please reschedule if needed.</p>";
                break;
            case "complete":
                statusUpdate = "completed";
                String feedbackLink = "http://localhost:8084/CVMS/SubmitFeedback.jsp?email=" + URLEncoder.encode(parentEmail, "UTF-8")
                        + "&hospital=" + URLEncoder.encode(hospital, "UTF-8")
                        + "&child=" + URLEncoder.encode(childName, "UTF-8")
                        + "&date=" + URLEncoder.encode(date, "UTF-8")
                        + "&vaccine=" + URLEncoder.encode(vaccine, "UTF-8");

                message = "<p>Dear Parent,</p>"
                        + "<p>Vaccination for your child <b>" + childName + "</b> has been successfully <span style='color:green;'>completed</span>.</p>"
                        + "<p>Thank you for visiting <b>" + hospital + "</b>.</p>"
                        + "<p>Please provide your valuable feedback: <a href='" + feedbackLink + "' target='_blank'>Click here to submit feedback</a></p>";

//
//              subject = "Vaccination Completed";
//               message = "<p>Dear Parent,</p>"
//                        + "<p>Vaccination for your child <b>" + childName + "</b> has been successfully <span style='color:green;'>completed</span>.</p>"
//                        + "<p>Thank you for visiting <b>" + hospital + "</b>.</p>";
                break;
            case "incomplete":
                statusUpdate = "incompleted";
                subject = "Missed Appointment";

                message = "<p>Dear Parent,</p>"
                        + "<p>You did not visit the hospital on the scheduled date <b>(" + date + ")</b> for your child's <b>" + vaccine + "</b> vaccine appointment.</p>"
                        + "<p>As a result, the appointment has been marked as <span style='color:red;'>INCOMPLETED</span>.</p>"
                        + "<p>Please book a new appointment at your earliest convenience.</p>";
                break;
        }

        Connection conn = null;
        PreparedStatement ps = null;

        try {
            Class.forName("com.mysql.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            if ("reject".equals(action) || "incomplete".equals(action)) {
                String reasonColumn = action.equals("reject") ? "rejection_reason" : "incomplete_reason";
                reason = request.getParameter(reasonColumn); // get the appropriate reason

                String updateSQL = "UPDATE book_appointments SET status = ?, " + reasonColumn + " = ? WHERE child_name = ? AND hospital = ? AND hospital_branch = ? AND appointment_date = ? AND vaccine = ? AND parent_email = ?";
                ps = conn.prepareStatement(updateSQL);
                ps.setString(1, statusUpdate);
                ps.setString(2, reason);
                ps.setString(3, childName);
                ps.setString(4, hospital);
                ps.setString(5, branch);
                ps.setString(6, date);
                ps.setString(7, vaccine);
                ps.setString(8, parentEmail);
            } else {
                String updateSQL = "UPDATE book_appointments SET status = ? WHERE child_name = ? AND hospital = ? AND hospital_branch = ? AND appointment_date = ? AND vaccine = ? AND parent_email = ?";
                ps = conn.prepareStatement(updateSQL);
                ps.setString(1, statusUpdate);
                ps.setString(2, childName);
                ps.setString(3, hospital);
                ps.setString(4, branch);
                ps.setString(5, date);
                ps.setString(6, vaccine);
                ps.setString(7, parentEmail);
            }

            int rows = ps.executeUpdate();

            if (rows > 0) {
                sendEmail(parentEmail, subject, message);
            }

            response.sendRedirect("HospitalViewAppointment.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("text/html");
            PrintWriter out = response.getWriter();
            out.println("<h3 style='color:red;'>Error: " + e.getMessage() + "</h3>");
        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void sendEmail(String toEmail, String subject, String body) {
        final String fromEmail = "dd.customerinfo@gmail.com"; // your Gmail
        final String password = "gvue tqwq fozt atpn"; // app password

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, password);
            }
        });

        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(fromEmail, "CVMS - Child Vaccination Management System"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            msg.setSubject(subject);
            msg.setContent(body, "text/html");

            Transport.send(msg);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
