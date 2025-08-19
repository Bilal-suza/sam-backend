package com.land.register_land.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Paragraph; // Remove Document import
import com.itextpdf.layout.element.Text;
import com.land.register_land.model.Document; // Explicitly import model.Document
import com.land.register_land.model.Land;
import com.land.register_land.model.LandLocation;
import com.land.register_land.model.LandOwner;
import com.land.register_land.repository.DocumentRepository;
import com.land.register_land.repository.LandRepository;
import com.land.register_land.repository.LandLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class CertificateService {

    @Autowired
    private LandRepository landRepository;

    @Autowired
    private LandLocationRepository landLocationRepository;

    @Autowired
    private DocumentRepository documentRepository;

    private static final String CERTIFICATE_DIR = "Uploads/certificates/";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String generateCertificate(Integer landId) throws Exception {
        // Fetch land, owner, and location details
        Land land = landRepository.findById(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land not found with ID: " + landId));
        LandOwner owner = land.getOwner();
        LandLocation location = landLocationRepository.findByLandLandid(landId);
        if (location == null) {
            throw new IllegalArgumentException("Location not found for land ID: " + landId);
        }

        // Generate unique file name
        String fileName = "certificate_" + land.getLandnumber() + "_" + UUID.randomUUID() + ".pdf";
        String filePath = CERTIFICATE_DIR + fileName;

        // Ensure directory exists
        File directory = new File(CERTIFICATE_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Create PDF
        PdfWriter writer = new PdfWriter(filePath);
        PdfDocument pdf = new PdfDocument(writer);
        com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdf); // Use fully qualified name

        // Add content to PDF
        document.add(new Paragraph(new Text("Land Ownership Certificate").setBold().setFontSize(16)));
        document.add(new Paragraph("Certificate ID: " + UUID.randomUUID().toString()));
        document.add(new Paragraph("Issue Date: " + LocalDateTime.now().format(DATE_FORMATTER)));
        document.add(new Paragraph("\n"));

        // Land Details
        document.add(new Paragraph(new Text("Land Details").setBold()));
        document.add(new Paragraph("Land Number: " + land.getLandnumber()));
        document.add(new Paragraph("Land Use: " + land.getLanduse()));
        document.add(new Paragraph("Registration Date: " + land.getRegisterdate().format(DATE_FORMATTER)));
        document.add(new Paragraph("Registered By: " + land.getRegisteredBy().getFullnames()));
        document.add(new Paragraph("\n"));

        // Owner Details
        document.add(new Paragraph(new Text("Owner Details").setBold()));
        document.add(new Paragraph("Name: " + owner.getFullnames()));
        document.add(new Paragraph("ZanID: " + owner.getZanID()));
        document.add(new Paragraph("Owner Type: " + owner.getOwnertype()));
        document.add(new Paragraph("Email: " + owner.getEmail()));
        document.add(new Paragraph("Phone: " + owner.getPhonenumber()));
        document.add(new Paragraph("\n"));

        // Location Details
        document.add(new Paragraph(new Text("Location Details").setBold()));
        document.add(new Paragraph("Region: " + location.getRegion()));
        document.add(new Paragraph("District: " + location.getDistrict()));
        document.add(new Paragraph("Shehia: " + location.getShehia()));
        document.add(new Paragraph("Plot Number: " + location.getPlotNumber()));
        document.add(new Paragraph("Size: " + location.getSize() + " hectares"));
        document.add(new Paragraph("Coordinates: (" + location.getLongitude() + ", " + location.getLatitude() + ")"));

        // Close document
        document.close();

        // Save document metadata to database
        Document docEntity = new Document(); // Use model.Document
        docEntity.setLand(land);
        docEntity.setOwner(owner);
        docEntity.setFilePath(filePath);
        docEntity.setCreatedAt(LocalDateTime.now());
        documentRepository.save(docEntity);

        return filePath;
    }
}