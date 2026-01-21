import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import org.apache.commons.fileupload.*;
import org.apache.commons.fileupload.disk.*;
import org.apache.commons.fileupload.servlet.*;

@WebServlet("/UpdateParentProfileServlet")
@MultipartConfig
public class UpdateParentProfileServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession(false);
        String pemail = (String) session.getAttribute("parent_email");

        if (pemail == null) {
            response.sendRedirect("ParentLogin.jsp");
            return;
        }

        String name = "", gender = "", mobile = "", address = "", profilePhotoPath = "";
        int age = 0;

        try {
            // Define the path to save the uploaded image
            String uploadPath = getServletContext().getRealPath("") + File.separator + "Picture" + File.separator + "Parents";
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();  // Create the directory if it does not exist
            }

            // Apache FileUpload setup
            DiskFileItemFactory factory = new DiskFileItemFactory();
            ServletFileUpload upload = new ServletFileUpload(factory);
            List<FileItem> formItems = upload.parseRequest(request);

            for (FileItem item : formItems) {
                if (item.isFormField()) {
                    String fieldName = item.getFieldName();
                    String value = item.getString("UTF-8");

                    switch (fieldName) {
                        case "pname":
                            name = value;
                            break;
                        case "page":
                            age = Integer.parseInt(value);
                            break;
                        case "pgender":
                            gender = value;
                            break;
                        case "pmobile":
                            mobile = value;
                            break;
                        case "paddress":
                            address = value;
                            break;
                    }
                } else {
                    // Handle uploaded file (profile photo)
                    String fileName = new File(item.getName()).getName();
                    if (fileName != null && !fileName.isEmpty()) {
                        // Generate a unique file name to avoid name collisions
                        String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
                        String filePath = uploadPath + File.separator + uniqueFileName; // Save file to absolute path
                        File storeFile = new File(filePath);
                        item.write(storeFile);  // Write file to disk

                        // Set relative path for DB storage
                        profilePhotoPath = "Picture/Parents/" + uniqueFileName;
                    }
                }
            }

            // Database update
            Class.forName("com.mysql.jdbc.Driver");
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/cvms", "root", "");

            String updateQuery = profilePhotoPath.isEmpty()
                    ? "UPDATE parent_details SET pname=?, page=?, pgender=?, pmobile=?, paddress=? WHERE pemail=?"
                    : "UPDATE parent_details SET pname=?, page=?, pgender=?, pmobile=?, paddress=?, profile_photo=? WHERE pemail=?";

            PreparedStatement ps = conn.prepareStatement(updateQuery);
            ps.setString(1, name);
            ps.setInt(2, age);
            ps.setString(3, gender);
            ps.setString(4, mobile);
            ps.setString(5, address);
            if (!profilePhotoPath.isEmpty()) {
                ps.setString(6, profilePhotoPath);  // Save the relative path to DB
                ps.setString(7, pemail);
            } else {
                ps.setString(6, pemail);
            }

            int rows = ps.executeUpdate();
            conn.close();

            if (rows > 0) {
                out.println("<script>alert('Profile updated successfully!'); window.location='ParentDashboard.jsp';</script>");
            } else {
                out.println("<script>alert('Update failed!'); window.location='ParentprofileEdit.jsp';</script>");
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            out.println("<script>alert('An error occurred!'); window.location='ParentprofileEdit.jsp';</script>");
        }
    }
}
