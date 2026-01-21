
import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.nio.file.Paths;
import java.io.File;

@WebServlet("/HospitalDetailsServlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10, // 10MB
        maxRequestSize = 1024 * 1024 * 50 // 50MB
)
public class HospitalDetailsServlet extends HttpServlet {

    private static final String UPLOAD_DIRECTORY = "Picture/Hospitals"; // folder for images

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        // Get form fields
        String name = request.getParameter("hname");
        String branch = request.getParameter("branch");
        String regId = request.getParameter("hid");
//        String role = request.getParameter("hrole");
        String email = request.getParameter("hemail").trim();
        String mobile = request.getParameter("hmobile");
        String address = request.getParameter("haddress");
        String zip = request.getParameter("hzipcode");
        String city = request.getParameter("hcity");
        String state = request.getParameter("hstate");
        String country = request.getParameter("hcountry");

        // Upload photo
        String uploadPath = getServletContext().getRealPath("/") + File.separator + UPLOAD_DIRECTORY;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        Part filePart = request.getPart("hphoto");
        String originalFileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String uniqueFileName = System.currentTimeMillis() + "_" + originalFileName;
        String filePath = UPLOAD_DIRECTORY + "/" + uniqueFileName;
        filePart.write(uploadPath + File.separator + uniqueFileName);

        try {
            // Connect to DB
            Class.forName("com.mysql.jdbc.Driver");
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            // Check for duplicate email
            PreparedStatement checkStmt = con.prepareStatement("SELECT * FROM hospital_details WHERE email = ?");
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                out.println("<script>alert('Email already registered!');window.location='HospitalRegistration.jsp';</script>");
            } else {
                // Insert new hospital
                String query = "INSERT INTO hospital_details(hospital_name, branch, registration_id, role, email, mobile, address, zipcode, city, state, country, photo, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement ps = con.prepareStatement(query);
                ps.setString(1, name);
                ps.setString(2, branch);
                ps.setString(3, regId);
                ps.setString(4,"Hospital" ); // Not used
                ps.setString(5, email);
                ps.setString(6, mobile);
                ps.setString(7, address);
                ps.setString(8, zip);
                ps.setString(9, city);
                ps.setString(10, state);
                ps.setString(11, country);
                ps.setString(12, filePath);
                ps.setString(13, "pending");

                int result = ps.executeUpdate();

                if (result > 0) {
                    out.println("<script>alert('Hospital Registered Successfully! Please wait for admin approval.');window.location='HospitalLogin.jsp';</script>");
                } else {
                    out.println("<script>alert('Registration Failed!');window.location='HospitalRegistration.jsp';</script>");
                }

                ps.close();
            }

            rs.close();
            checkStmt.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<script>alert('Something went wrong. Please try again later.');window.location='HospitalRegistration.jsp';</script>");
        }
    }
}
