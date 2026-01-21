
import java.io.IOException;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.PrintWriter;


@WebServlet("/HospitalLoginServlet")
public class HospitalLoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String uname = request.getParameter("uname");
        String upsw = request.getParameter("upsw");

        Connection con = null;
        PreparedStatement pst = null;
        ResultSet rs = null;

        String dbURL = "jdbc:mysql://localhost:3306/cvms";
        String dbUser = "root";
        String dbPass = "";

        try {
            Class.forName("com.mysql.jdbc.Driver");
            con = DriverManager.getConnection(dbURL, dbUser, dbPass);

            String query = "SELECT * FROM hospital_details WHERE email = ? AND password = ?";
            pst = con.prepareStatement(query);
            pst.setString(1, uname);
            pst.setString(2, upsw);

            rs = pst.executeQuery();

            if (rs.next()) {
                // Check block status before login

                if ("yes".equalsIgnoreCase(rs.getString("is_blocked"))) {
                    response.setContentType("text/html");
                    PrintWriter out = response.getWriter();
                    out.println("<script>alert('Your account is blocked by admin. Please contact support.'); location='HospitalLogin.jsp';</script>");
                    return; // Stop further processing
                }

                // If not blocked, proceed with login
                HttpSession session = request.getSession();
                session.setAttribute("hospital_email", uname);
                String hospitalName = rs.getString("hospital_name");
                session.setAttribute("hospital_name", hospitalName);

                response.sendRedirect("HospitalDashboard.jsp");
            } else {
                request.setAttribute("error", "Invalid username or password!");
                RequestDispatcher rd = request.getRequestDispatcher("HospitalLogin.jsp");
                rd.forward(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Internal error occurred: " + e.getMessage());
            RequestDispatcher rd = request.getRequestDispatcher("HospitalLogin.jsp");
            rd.forward(request, response);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (Exception e) {
            }
            try {
                if (pst != null) {
                    pst.close();
                }
            } catch (Exception e) {
            }
            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
            }
        }
    }
}
