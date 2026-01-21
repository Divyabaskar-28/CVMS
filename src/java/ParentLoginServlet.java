
import java.io.IOException;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 *
 * @author RAJASEKARAN
 */
@WebServlet("/ParentLoginServlet")
public class ParentLoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String uname = request.getParameter("uname");
        String upsw = request.getParameter("upsw");

        try (
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");
                PreparedStatement pst = con.prepareStatement("SELECT * FROM parent_details WHERE pemail = ? AND password = ?");) {
            Class.forName("com.mysql.jdbc.Driver");

            pst.setString(1, uname);
            pst.setString(2, upsw);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                String isBlocked = rs.getString("is_blocked");
                if ("yes".equals(isBlocked)) {
                    request.setAttribute("error", "Your account is blocked by admin. Contact support.");
                    request.getRequestDispatcher("ParentLogin.jsp").forward(request, response);
                    return;
                }

                // Invalidate any existing session
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate();
                }

                // Create a new session
                HttpSession session = request.getSession(true);
                session.setAttribute("role", "parent"); // optional: use for access control
                session.setAttribute("parent_email", uname);
                session.setMaxInactiveInterval(30 * 60); // 30 minutes timeout

                response.sendRedirect("ParentDashboard.jsp");
            } else {
                request.setAttribute("error", "Invalid username or password!");
                request.getRequestDispatcher("ParentLogin.jsp").forward(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Internal error: " + e.getMessage());
            request.getRequestDispatcher("ParentLogin.jsp").forward(request, response);
        }
    }
}
