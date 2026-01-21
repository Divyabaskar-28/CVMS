
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Paths;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ParentDetailsServlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10, // 10MB
        maxRequestSize = 1024 * 1024 * 50 // 50MB
)
public class ParentDetailsServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String pname = request.getParameter("pname");
        int page = Integer.parseInt(request.getParameter("page"));
        String pgender = request.getParameter("pgender");
        String email = request.getParameter("pemail").trim();
        String pmobile = request.getParameter("pmobile");
        String paddress = request.getParameter("paddress");
//        String prole = request.getParameter("prole");
        String password = request.getParameter("pwd");

        // Define where to save uploaded image
        // Correct path inside the deployed WAR directory
        String uploadPath = getServletContext().getRealPath("") + File.separator + "Picture" + File.separator + "Parents";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();  // Automatically create Parents folder
        }

// Get and save the uploaded file
        Part filePart = request.getPart("pphoto");
        String originalFileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String uniqueFileName = System.currentTimeMillis() + "_" + originalFileName;

        String fullFilePath = uploadPath + File.separator + uniqueFileName;
        String relativePath = "Picture/Parents/" + uniqueFileName;  // Save this to DB

        filePart.write(fullFilePath);  // This will now succeed

        // Database insert
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement insertStmt = null;
        ResultSet rs = null;

        try {
            Class.forName("com.mysql.jdbc.Driver");  // or use com.mysql.cj.jdbc.Driver if using newer version
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            // Check if email already exists
            String checkSql = "SELECT * FROM parent_details WHERE pemail = ?";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            rs = checkStmt.executeQuery();
            if (rs.next()) {
                out.println("<script>alert('Email is already registered.');</script>");
                request.getRequestDispatcher("ParentRegistration.jsp").include(request, response);
                return;
            }

            // Insert parent details
            String insertSql = "INSERT INTO parent_details (pname, page, pgender, pemail, pmobile, paddress, role, password, profile_photo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setString(1, pname);
            insertStmt.setInt(2, page);
            insertStmt.setString(3, pgender);
            insertStmt.setString(4, email);
            insertStmt.setString(5, pmobile);
            insertStmt.setString(6, paddress);
            insertStmt.setString(7, "Parents");
            insertStmt.setString(8, password);
            insertStmt.setString(9, relativePath);  // Store relative path in DB

            int result = insertStmt.executeUpdate();
            if (result > 0) {
                out.println("<script>alert('Registration Successful!');</script>");
                request.getRequestDispatcher("ParentLogin.jsp").include(request, response);
            } else {
                out.println("<script>alert('Registration Failed. Please try again.');</script>");
                request.getRequestDispatcher("ParentRegistration.jsp").include(request, response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<script>alert('An error occurred.');</script>");
            request.getRequestDispatcher("ParentRegistration.jsp").include(request, response);
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (checkStmt != null) {
                    checkStmt.close();
                }
                if (insertStmt != null) {
                    insertStmt.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
