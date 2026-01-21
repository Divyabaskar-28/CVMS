
import java.io.*;
import java.sql.*;
import java.security.SecureRandom;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet("/ApproveHospitalServlet")
public class ApproveHospitalServlet extends HttpServlet {

    private void sendApprovalEmail(String recipientEmail, String hospitalName, String password) {
        final String fromEmail = "dd.customerinfo@gmail.com";
        final String fromPassword = "gvue tqwq fozt atpn";

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, fromPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "CVMS Admin"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Hospital Registration Approved");
            message.setText("Dear " + hospitalName + ",\n\n"
                    + "Congratulations! Your hospital registration has been approved.\n"
                    + "Your login password is: " + password + "\n\n"
                    + "Thank you for your patience.\n\nBest regards,\nCVMS Team");

            Transport.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendRejectionEmail(String recipientEmail, String hospitalName) {
        final String fromEmail = "dd.customerinfo@gmail.com";
        final String fromPassword = "gvue tqwq fozt atpn";

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(fromEmail, fromPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "CVMS Admin"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Hospital Registration Rejected");
            message.setText("Dear " + hospitalName + ",\n\n"
                    + "We regret to inform you that your hospital registration has been rejected.\n"
                    + "For further clarification, please feel free to reach our support team.\n\n"
                    + "Thank you for your understanding.\n\nBest regards,\nCVMS Team");

            Transport.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String hospitalIdStr = request.getParameter("hospitalId");
        if (hospitalIdStr == null || hospitalIdStr.isEmpty()) {
            out.println("<script>alert('Hospital ID is missing!');window.location='HospitalApproval.jsp';</script>");
            return;
        }

        int hospitalId;
        try {
            hospitalId = Integer.parseInt(hospitalIdStr);
        } catch (NumberFormatException e) {
            out.println("<script>alert('Invalid Hospital ID format!');window.location='HospitalApproval.jsp';</script>");
            return;
        }

        String action = request.getParameter("action"); // "approve" or "reject"

        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            // Fetch hospital details
            String selectQuery = "SELECT * FROM hospital_details WHERE id = ?";
            pstmt = con.prepareStatement(selectQuery);
            pstmt.setInt(1, hospitalId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String email = rs.getString("email");
                String hospitalName = rs.getString("hospital_name");

                if ("approve".equalsIgnoreCase(action)) {
                    // Generate random password
                    String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$!";
                    SecureRandom rnd = new SecureRandom();
                    StringBuilder passwordBuilder = new StringBuilder();
                    for (int i = 0; i < 8; i++) {
                        passwordBuilder.append(characters.charAt(rnd.nextInt(characters.length())));
                    }
                    String password = passwordBuilder.toString();

                    // Update status and set approved date and password
                    String updateQuery = "UPDATE hospital_details SET status = ?, password = ?, approved_on = NOW() WHERE id = ?";
                    pstmt = con.prepareStatement(updateQuery);
                    pstmt.setString(1, "approved");
                    pstmt.setString(2, password);
                    pstmt.setInt(3, hospitalId);
                    pstmt.executeUpdate();

                    sendApprovalEmail(email, hospitalName, password);
                    out.println("<script>alert('Hospital Approved successfully.');window.location='HospitalApproval.jsp';</script>");

                } else if ("reject".equalsIgnoreCase(action)) {
                    String updateQuery = "UPDATE hospital_details SET status = ? WHERE id = ?";
                    pstmt = con.prepareStatement(updateQuery);
                    pstmt.setString(1, "rejected");
                    pstmt.setInt(2, hospitalId);
                    pstmt.executeUpdate();

                    sendRejectionEmail(email, hospitalName);
                    out.println("<script>alert('Hospital Rejected successfully.');window.location='HospitalApproval.jsp';</script>");
                }
            } else {
                out.println("<script>alert('Hospital not found.');window.location='HospitalApproval.jsp';</script>");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<script>alert('Error occurred!');window.location='HospitalApproval.jsp';</script>");
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (pstmt != null) {
                    pstmt.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

//import java.io.*;
//import java.sql.*;
//import java.security.SecureRandom;
//import java.util.Properties;
//import javax.mail.*;
//import javax.mail.internet.*;
//import javax.servlet.*;
//import javax.servlet.annotation.*;
//import javax.servlet.http.*;
//
//@WebServlet("/ApproveHospitalServlet")
//public class ApproveHospitalServlet extends HttpServlet {
//
//    // For email sending (approval and rejection)
//    private void sendApprovalEmail(String recipientEmail, String hospitalName, String password) {
//        final String fromEmail = "dd.customerinfo@gmail.com";  // your Gmail
//        final String fromPassword = "gvue tqwq fozt atpn";      // your app password
//
//        Properties props = new Properties();
//        props.put("mail.smtp.host", "smtp.gmail.com");
//        props.put("mail.smtp.port", "587");
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//
//        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(fromEmail, fromPassword);
//            }
//        });
//
//        try {
//            Message message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(fromEmail, "CVMS Admin"));
//            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
//            message.setSubject("Hospital Registration Approved");
//            message.setText("Dear " + hospitalName + ",\n\n"
//                    + "Congratulations! Your hospital registration has been approved.\n"
//                    + "Your login password is: " + password + "\n\n"
//                    + "Thank you for your patience.\n\nBest regards,\nCVMS Team");
//
//            Transport.send(message);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void sendRejectionEmail(String recipientEmail, String hospitalName) {
//        final String fromEmail = "dd.customerinfo@gmail.com";  // your Gmail
//        final String fromPassword = "gvue tqwq fozt atpn";      // your app password
//
//        Properties props = new Properties();
//        props.put("mail.smtp.host", "smtp.gmail.com");
//        props.put("mail.smtp.port", "587");
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//
//        Session session = Session.getInstance(props, new javax.mail.Authenticator() {
//            protected PasswordAuthentication getPasswordAuthentication() {
//                return new PasswordAuthentication(fromEmail, fromPassword);
//            }
//        });
//
//        try {
//            Message message = new MimeMessage(session);
//            message.setFrom(new InternetAddress(fromEmail, "CVMS Admin"));
//            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
//            message.setSubject("Hospital Registration Rejected");
//            message.setText("Dear " + hospitalName + ",\n\n"
//                    + "We regret to inform you that your hospital registration has been rejected.\n"
//                    + "For further clarification, please feel free to reach our support team.\n\n"
//                    + "Thank you for your understanding.\n\nBest regards,\nCVMS Team");
//
//            Transport.send(message);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    // Do POST method to handle approval/rejection
//    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        response.setContentType("text/html;charset=UTF-8");
//        PrintWriter out = response.getWriter();
//
//        String hospitalIdStr = request.getParameter("hospitalId");
//        if (hospitalIdStr == null || hospitalIdStr.isEmpty()) {
//            out.println("<script>alert('Hospital ID is missing!');window.location='HospitalApproval.jsp';</script>");
//            return;
//        }
//
//        int hospitalId = 0;
//        try {
//            hospitalId = Integer.parseInt(hospitalIdStr);
//        } catch (NumberFormatException e) {
//            out.println("<script>alert('Invalid Hospital ID format!');window.location='HospitalApproval.jsp';</script>");
//            return;
//        }
//
//        String action = request.getParameter("action"); // "approve" or "reject"
//
//        Connection con = null;
//        PreparedStatement pstmt = null;
//        ResultSet rs = null;
//
//        try {
//            // Database connection
//            Class.forName("com.mysql.jdbc.Driver");
//            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");
//
//            // Fetch hospital details by ID
//            String selectQuery = "SELECT * FROM hospital_details WHERE id = ?";
//            pstmt = con.prepareStatement(selectQuery);
//            pstmt.setInt(1, hospitalId);
//            rs = pstmt.executeQuery();
//
//            if (rs.next()) {
//                String email = rs.getString("email");
//                String hospitalName = rs.getString("hospital_name");
//
//                // Generate a random password if approved
//                String password = null;
//                if ("approve".equals(action)) {
//                    String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$!";
//                    SecureRandom rnd = new SecureRandom();
//                    StringBuilder passwordBuilder = new StringBuilder();
//                    for (int i = 0; i < 8; i++) {
//                        passwordBuilder.append(characters.charAt(rnd.nextInt(characters.length())));
//                    }
//                    password = passwordBuilder.toString();
//
//                    // Update status to approved and set the password
//                    String updateQuery = "UPDATE hospital_details SET status = ?, password = ? WHERE id = ?";
//                    pstmt = con.prepareStatement(updateQuery);
//                    pstmt.setString(1, "approved");
//                    pstmt.setString(2, password);
//                    pstmt.setInt(3, hospitalId);
//                    pstmt.executeUpdate();
//
//                    // Send approval email with the password
//                    sendApprovalEmail(email, hospitalName, password);
//                    out.println("<script>alert('Hospital Approved successfully.');window.location='HospitalApproval.jsp';</script>");
//                } else if ("reject".equals(action)) {
//                    // Update status to rejected
//                    String updateQuery = "UPDATE hospital_details SET status = ? WHERE id = ?";
//                    pstmt = con.prepareStatement(updateQuery);
//                    pstmt.setString(1, "rejected");
//                    pstmt.setInt(2, hospitalId);
//                    pstmt.executeUpdate();
//
//                    // Send rejection email
//                    sendRejectionEmail(email, hospitalName);
//                    out.println("<script>alert('Hospital Rejected successfully.');window.location='HospitalApproval.jsp';</script>");
//                }
//            } else {
//                out.println("<script>alert('Hospital not found.');window.location='HospitalApproval.jsp';</script>");
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            out.println("<script>alert('Error occurred!');window.location='HospitalApproval.jsp';</script>");
//        } finally {
//            try {
//                if (rs != null) rs.close();
//                if (pstmt != null) pstmt.close();
//                if (con != null) con.close();
//            } catch (SQLException e) {
//                e.printStackTrace();
//            }
//        }
//    }
//}
