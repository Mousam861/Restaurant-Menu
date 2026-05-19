package util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

import javax.servlet.http.Part;

public class FileUploadUtil {

    public static String savePartToUploads(Part part, String uploadsDirPath) throws IOException {
        if (part == null || part.getSize() == 0) return null;

        String submitted = getSubmittedFileName(part);
        if (submitted == null) return null;

        String ext = "";
        int idx = submitted.lastIndexOf('.');
        if (idx > 0) ext = submitted.substring(idx);

        String fileName = UUID.randomUUID().toString() + ext;

        File uploadsDir = new File(uploadsDirPath);
        if (!uploadsDir.exists()) {
            uploadsDir.mkdirs();
        }

        File saved = new File(uploadsDir, fileName);
        try (InputStream in = part.getInputStream(); FileOutputStream out = new FileOutputStream(saved)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        }

        // return relative path (web-accessible)
        return "uploads/" + fileName;
    }

    // Servlet API 3.1 compatible method to get submitted file name
    private static String getSubmittedFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header == null) return null;
        for (String cd : header.split(";")) {
            cd = cd.trim();
            if (cd.startsWith("filename")) {
                String fileName = cd.substring(cd.indexOf('=') + 1).trim().replace("\"", "");
                return fileName.substring(fileName.lastIndexOf('/') + 1).substring(fileName.lastIndexOf('\\') + 1);
            }
        }
        return null;
    }
}
