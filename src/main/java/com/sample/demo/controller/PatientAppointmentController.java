package com.sample.demo.controller;


import java.awt.Color;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Chunk;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.ListItem;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
// LineSeparator import removed (not used in this controller)
import com.sample.demo.dto.PagedResponse;
import com.sample.demo.dto.PatientAppointmentUpdateRequest;
// ChiefComplaint and CurrentMedication imports removed because these sections are hidden in PDFs/UI
import com.sample.demo.entity.DiagnosisEntity;
import com.sample.demo.entity.DurationOfSymptom;
import com.sample.demo.entity.FamilyHistoryEvent;
import com.sample.demo.entity.FollowUpInstruction;
import com.sample.demo.entity.LifestyleAdvice;
import com.sample.demo.entity.MedicalHistoryEvent;
import com.sample.demo.entity.PatientAppointment;
import com.sample.demo.entity.PhysicalExaminationFinding;
import com.sample.demo.entity.PrescribedMedication;
import com.sample.demo.entity.PresentingSymptom;
// ProvisionalDiagnosis section removed from PDF; keep entity in codebase but remove import here
import com.sample.demo.entity.RecommendedInvestigation;
import com.sample.demo.entity.SurgicalHistoryEvent;
import com.sample.demo.entity.TreatmentPlan;
import com.sample.demo.repository.PatientAppointmentRepository;
import com.sample.demo.util.PdfQrCodeUtil;
import com.sample.demo.service.PatientAppointmentService;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/appointments")
public class PatientAppointmentController {

    @Autowired
    private PatientAppointmentRepository repo;

    @Autowired
    private PatientAppointmentService appointmentService;

    @GetMapping
    public PagedResponse<PatientAppointment> getAll(
            @RequestParam(value = "date", required = false) String dateFilter,
            @RequestParam(value = "search", required = false) String searchQuery,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        if (searchQuery != null && !searchQuery.isBlank()) {
            Page<PatientAppointment> result = appointmentService.search(searchQuery, pageable);
            return PagedResponse.fromPage(result);
        }

        if (dateFilter != null && dateFilter.equalsIgnoreCase("TODAY")) {
            Page<PatientAppointment> result = appointmentService.findAppointmentsOn(LocalDate.now(), pageable);
            return PagedResponse.fromPage(result);
        }

        Page<PatientAppointment> result = appointmentService.findAll(pageable);
        return PagedResponse.fromPage(result);
    }

    @GetMapping("/{id}")
    public PatientAppointment getById(@PathVariable Long id) {
        return repo.findById(id).orElse(null);
    }

    @PostMapping
    public PatientAppointment create(@RequestBody PatientAppointment e) {
        return appointmentService.save(e);
    }

    @PutMapping("/{id}")
    public PatientAppointment update(@PathVariable Long id, @RequestBody PatientAppointment e) {
        e.setId(id);
        return appointmentService.save(e);
    }

    @PutMapping("/{id}/details")
    public PatientAppointment updateDetails(@PathVariable Long id, @RequestBody PatientAppointmentUpdateRequest request) {
        return appointmentService.updateClinicalDetails(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.findById(id).map(existing -> {
            try {
                java.lang.reflect.Field f = existing.getClass().getDeclaredField("isDeleted");
                f.setAccessible(true);
                f.setBoolean(existing, true);
            } catch (Exception ex) {
                // best-effort: if reflection fails, try to set 'deleted' field via setter if available
                try { existing.getClass().getMethod("setDeleted", boolean.class).invoke(existing, true); } catch (Exception e) { /* ignore */ }
            }
            return repo.save(existing);
        }).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }

//    @GetMapping("/search")
//    public List<PatientAppointment> search(@RequestParam("query") String q) {
//        // You must implement this method in your repository!
//        return repo.findByBloodPressureContainingIgnoreCaseOrPatient_NameContainingIgnoreCase(q, q);
//    }
    @GetMapping("/{id}/print")
    public void printAppointmentPdf(@PathVariable Long id, HttpServletResponse response) {
        PatientAppointment appt = repo.findById(id).orElse(null);
        if (appt == null) throw new RuntimeException("Appointment not found");

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=appointment-" + id + ".pdf");

        try {
            OutputStream out = response.getOutputStream();
            // Reduce top margin by 3/4 inch (54pt): 216 - 54 = 162
            Document doc = new Document(PageSize.A4, 40, 40, 162, 40);
            // Two-pass approach: write to a temporary byte array first, then stamp page numbers
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            PdfWriter.getInstance(doc, baos);
            doc.open();

            // Use Verdana for PDF fonts (register system font dirs first)
            try {
                FontFactory.registerDirectories();
            } catch (Exception e) {
                // ignore if registration fails; FontFactory will fallback to defaults
            }
            Font sectionFont = FontFactory.getFont("Verdana", 14, Font.BOLD, new Color(40, 40, 40));
            Font textFont = FontFactory.getFont("Verdana", 12, Font.NORMAL, new Color(55, 65, 81));

            Image qrCode = PdfQrCodeUtil.createPatientQrCode(appt.getPatient() != null ? appt.getPatient().getIdentifier() : null);

            // Top row: patient info on left, QR code on right
            if (appt.getPatient() != null) {
                PdfPTable topTable = new PdfPTable(new float[]{3f, 1f});
                topTable.setWidthPercentage(100);

                PdfPCell left = new PdfPCell();
                left.setBorder(Rectangle.NO_BORDER);
                left.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);

                Paragraph headerLine = new Paragraph("Name / Age / Sex", sectionFont);
                headerLine.setSpacingAfter(4f);
                String name = safeNullable(appt.getPatient().getName());
                String age = safeNullable(appt.getPatient().getAge());
                String sex = safeNullable(appt.getPatient().getGender());
                Paragraph valuesLine = new Paragraph(
                        (name != null ? name : "") + " / " + (age != null ? age : "") + " / " + (sex != null ? sex : ""),
                        textFont);

                left.addElement(headerLine);
                left.addElement(valuesLine);

                PdfPCell right = new PdfPCell();
                right.setBorder(Rectangle.NO_BORDER);
                // center contents so the Date paragraph is centered above the QR code
                right.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
                right.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
                if (qrCode != null) {
                    qrCode.scaleAbsolute(90, 90);
                    try {
                        java.time.format.DateTimeFormatter df = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        String today = java.time.LocalDate.now().format(df);
                        Paragraph datePara = new Paragraph();
                        datePara.add(new com.lowagie.text.Chunk("Date ", FontFactory.getFont("Verdana", 12, Font.BOLD, new Color(40,40,40))));
                        datePara.add(new com.lowagie.text.Chunk(today, textFont));
                        datePara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                        right.addElement(datePara);
                    } catch (Exception ex) { /* ignore */ }
                    qrCode.setAlignment(Image.ALIGN_CENTER);
                    right.addElement(qrCode);
                }

                topTable.addCell(left);
                topTable.addCell(right);
                doc.add(topTable);
                doc.add(Chunk.NEWLINE);
            } else {
                // no patient - just show QR if present
                if (qrCode != null) {
                    qrCode.scaleAbsolute(90, 90);
                    qrCode.setAlignment(Image.ALIGN_CENTER);
                    try {
                        java.time.format.DateTimeFormatter df = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        String today = java.time.LocalDate.now().format(df);
                        Paragraph datePara = new Paragraph();
                        datePara.add(new com.lowagie.text.Chunk("Date ", FontFactory.getFont("Verdana", 12, Font.BOLD, new Color(40,40,40))));
                        datePara.add(new com.lowagie.text.Chunk(today, textFont));
                        datePara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                        doc.add(datePara);
                    } catch (Exception ex) { /* ignore */ }
                    doc.add(qrCode);
                }
            }

            // compact: no appointment date or vitals line to save space

            // Utility to add sections only if present
            // Chief Complaints hidden from PDF per request
            addSection(doc, "Presenting Symptoms", appt.getPresentingSymptoms(), PresentingSymptom::getText, sectionFont, textFont);
            addSection(doc, "Duration of Symptoms", appt.getDurationOfSymptoms(), DurationOfSymptom::getText, sectionFont, textFont);
            addSection(doc, "History of", appt.getMedicalHistoryEvents(), MedicalHistoryEvent::getText, sectionFont, textFont);
            addSection(doc, "Surgical History", appt.getSurgicalHistoryEvents(), SurgicalHistoryEvent::getText, sectionFont, textFont);
            addSection(doc, "Family History", appt.getFamilyHistoryEvents(), FamilyHistoryEvent::getText, sectionFont, textFont);
            // Current Medications hidden from PDF per request
            addSection(doc, "Clinical Examination", appt.getPhysicalExaminationFindings(), PhysicalExaminationFinding::getText, sectionFont, textFont);
            // Provisional Diagnosis hidden from PDF per request
            addSection(doc, "Radiological Findings", appt.getRecommendedInvestigations(), RecommendedInvestigation::getText, sectionFont, textFont);
            addSection(doc, "Diagnosis", appt.getDiagnosisEntitys(), DiagnosisEntity::getText, sectionFont, textFont);
            addSection(doc, "Treatment Given", appt.getTreatmentPlans(), TreatmentPlan::getText, sectionFont, textFont);
            addSection(doc, "Prescribed Medications", appt.getPrescribedMedications(), PrescribedMedication::getText, sectionFont, textFont);
            addSection(doc, "Follow-up Instructions", appt.getFollowUpInstructions(), FollowUpInstruction::getText, sectionFont, textFont);
            addSection(doc, "Advice", appt.getLifestyleAdvices(), LifestyleAdvice::getText, sectionFont, textFont);
            // Doctor's Notes hidden from PDF per request

            // Footer: doctor name on bottom-right in bold
            Paragraph footer = new Paragraph("Dr Hemant Joshi", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK));
            footer.setAlignment(com.lowagie.text.Element.ALIGN_RIGHT);
            doc.add(Chunk.NEWLINE);
            doc.add(footer);

            doc.close();

            // Second pass: if the document has more than 1 page, stamp "Page X of N" on every page
            byte[] original = baos.toByteArray();
            com.lowagie.text.pdf.PdfReader reader = new com.lowagie.text.pdf.PdfReader(original);
            int totalPages = reader.getNumberOfPages();
            if (totalPages <= 1) {
                // single page - return as-is
                out.write(original);
                out.flush();
                return;
            }

            java.io.ByteArrayOutputStream finalBaos = new java.io.ByteArrayOutputStream();
            com.lowagie.text.pdf.PdfStamper stamper = new com.lowagie.text.pdf.PdfStamper(reader, finalBaos);
            // choose a base font (try Verdana then fall back to Helvetica)
            com.lowagie.text.pdf.BaseFont bf = null;
            try {
                try {
                    bf = com.lowagie.text.pdf.BaseFont.createFont("/Library/Fonts/Verdana.ttf", com.lowagie.text.pdf.BaseFont.WINANSI, com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED);
                } catch (Exception ex) {
                    try {
                        bf = com.lowagie.text.pdf.BaseFont.createFont("C:/Windows/Fonts/verdana.ttf", com.lowagie.text.pdf.BaseFont.WINANSI, com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED);
                    } catch (Exception ex2) {
                        bf = com.lowagie.text.pdf.BaseFont.createFont(com.lowagie.text.pdf.BaseFont.HELVETICA, com.lowagie.text.pdf.BaseFont.WINANSI, com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED);
                    }
                }
            } catch (Exception e) {
                // fallback to Helvetica if anything goes wrong
                try {
                    bf = com.lowagie.text.pdf.BaseFont.createFont(com.lowagie.text.pdf.BaseFont.HELVETICA, com.lowagie.text.pdf.BaseFont.WINANSI, com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED);
                } catch (Exception ex) {
                    // ignore - bf may remain null and we'll skip stamping
                }
            }

            try {
                for (int i = 1; i <= totalPages; i++) {
                    com.lowagie.text.pdf.PdfContentByte cb = stamper.getOverContent(i);
                    if (cb == null) continue;
                    if (bf == null) continue;
                    com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
                    float x = pageSize.getWidth() / 2f;
                    float y = pageSize.getBottom() + 18f; // slightly above the bottom margin
                    String text = "Page " + i + " of " + totalPages;
                    cb.beginText();
                    cb.setFontAndSize(bf, 9);
                    cb.showTextAligned(com.lowagie.text.pdf.PdfContentByte.ALIGN_CENTER, text, x, y, 0);
                    cb.endText();
                }
            } finally {
                try { stamper.close(); } catch (Exception e) { /* ignore */ }
                try { reader.close(); } catch (Exception e) { /* ignore */ }
            }

            // Footer: doctor name on bottom-right in bold for single-page case was added earlier before close.
            // write final bytes to response
            out.write(finalBaos.toByteArray());
            out.flush();
            return;
        } catch (Exception ex) {
            throw new RuntimeException("Error generating PDF", ex);
        }
    }

    // Utility method for adding non-empty sections with nice formatting
    private <T> void addSection(Document doc, String sectionName, Set<T> items, Function<T, String> toText, Font sectionFont, Font textFont) throws DocumentException {
        if (items != null && !items.isEmpty()) {
            doc.add(new Paragraph(sectionName, sectionFont));
            com.lowagie.text.List pdfList = new com.lowagie.text.List(com.lowagie.text.List.UNORDERED);
            // Reduce spacing between items and sections (keep ListItem spacing at 0)
            java.util.List<String> values = items.stream().map(toText).filter(s -> s != null && !s.trim().isEmpty()).collect(Collectors.toList());
            for (String text : values) {
                ListItem li = new ListItem(text, textFont);
                li.setSpacingAfter(0f);
                pdfList.add(li);
            }
            if (pdfList.size() > 0) {
                doc.add(pdfList);
                // no extra paragraph after section to keep compact layout
            }
        }
    }

    // Return null for empty values to skip printing
    private String safeNullable(Object value) {
        if (value == null) return null;
        String s = value.toString();
        if (s.trim().isEmpty()) return null;
        return s;
    }

    // Removed addInfoCard table rendering to keep PDF compact

    // Page numbering is handled in a post-process stamping pass now.

    @GetMapping("/byIds")
    public java.util.List<PatientAppointment> byIds(@RequestParam("ids") java.util.List<Long> ids) {
        return repo.findAllById(ids);
    }
}

