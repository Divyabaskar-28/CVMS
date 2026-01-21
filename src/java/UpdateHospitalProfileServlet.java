
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import org.apache.commons.fileupload.*;
import org.apache.commons.fileupload.disk.*;
import org.apache.commons.fileupload.servlet.*;

@WebServlet("/UpdateHospitalProfileServlet")
public class UpdateHospitalProfileServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession(false);
        String email = (String) session.getAttribute("hospital_email");

        if (email == null) {
            response.sendRedirect("HospitalLogin.jsp");
            return;
        }

        String hospitalName = "", branch = "", mobile = "", address = "", zipcode = "", city = "", state = "", country = "", profilePhotoPath = "";

        try {
            // Create upload path inside your project directory
            String uploadPath = getServletContext().getRealPath("/") + "Picture" + File.separator + "Hospitals";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Set up Apache Commons FileUpload
            DiskFileItemFactory factory = new DiskFileItemFactory();
            factory.setSizeThreshold(1024 * 1024 * 3); // 3MB buffer
            factory.setRepository(new File(System.getProperty("java.io.tmpdir")));

            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setFileSizeMax(1024 * 1024 * 10); // 10MB max

            List<FileItem> formItems = upload.parseRequest(request);

            for (FileItem item : formItems) {
                if (item.isFormField()) {
                    String fieldName = item.getFieldName();
                    String value = item.getString("UTF-8");

                    switch (fieldName) {
                        case "hospital_name":
                            hospitalName = value;
                            break;
                        case "branch":
                            branch = value;
                            break;
                        case "mobile":
                            mobile = value;
                            break;
                        case "address":
                            address = value;
                            break;
                        case "zipcode":
                            zipcode = value;
                            break;
                        case "city":
                            city = value;
                            break;
                        case "state":
                            state = value;
                            break;
                        case "country":
                            country = value;
                            break;
                    }
                } else {
                    String fileName = new File(item.getName()).getName();
                    if (fileName != null && !fileName.isEmpty()) {
                        String filePath = uploadPath + File.separator + fileName;
                        File storeFile = new File(filePath);
                        item.write(storeFile);
                        profilePhotoPath = "Picture/Hospitals/" + fileName;
                    }
                }
            }

            String status = "approved";

            Class.forName("com.mysql.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            String updateQuery = profilePhotoPath.isEmpty()
                    ? "UPDATE hospital_details SET hospital_name=?, branch=?, mobile=?, address=?, zipcode=?, city=?, state=?, country=?, status=? WHERE email=?"
                    : "UPDATE hospital_details SET hospital_name=?, branch=?, mobile=?, address=?, zipcode=?, city=?, state=?, country=?, photo=?, status=? WHERE email=?";

            PreparedStatement ps = conn.prepareStatement(updateQuery);
            ps.setString(1, hospitalName);
            ps.setString(2, branch);
            ps.setString(3, mobile);
            ps.setString(4, address);
            ps.setString(5, zipcode);
            ps.setString(6, city);
            ps.setString(7, state);
            ps.setString(8, country);

            if (profilePhotoPath.isEmpty()) {
                ps.setString(9, status);
                ps.setString(10, email);
            } else {
                ps.setString(9, profilePhotoPath);
                ps.setString(10, status);
                ps.setString(11, email);
            }

            int rows = ps.executeUpdate();
            conn.close();

            if (rows > 0) {
                out.println("<script>alert('Profile updated successfully!'); window.location='HospitalDashboard.jsp';</script>");
            } else {
                out.println("<script>alert('Update failed!'); window.location='HospitalEditProfile.jsp';</script>");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            out.println("<script>alert('Error: " + ex.getMessage().replace("'", "") + "'); window.location='HospitalEditProfile.jsp';</script>");
        }
    }
}
