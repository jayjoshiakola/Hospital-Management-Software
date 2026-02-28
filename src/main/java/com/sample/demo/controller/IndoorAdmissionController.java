package com.sample.demo.controller;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.ListItem;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
// Phrase import removed - no longer used after layout changes
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
// PdfWriter used fully-qualified in two-pass flow; keep import commented to avoid unused-import warnings
// import com.lowagie.text.pdf.PdfWriter;
// LineSeparator import removed - not used after layout changes
import com.sample.demo.dto.IndoorAdmissionCreateRequest;
import com.sample.demo.dto.IndoorAdmissionDetailsRequest;
import com.sample.demo.dto.IndoorAdmissionDto;
import com.sample.demo.dto.IndoorAdmissionListDto;
import com.sample.demo.dto.PagedResponse;
import com.sample.demo.entity.AdmissionNote;
import com.sample.demo.entity.AdmissionStatusEntity;
import com.sample.demo.entity.Allergy;
import com.sample.demo.entity.ConditionAtAdmission;
import com.sample.demo.entity.ConditionAtDischarge;
import com.sample.demo.entity.ConsentFormStatus;
import com.sample.demo.entity.CurrentMedication;
import com.sample.demo.entity.DateOfDischarge;
import com.sample.demo.entity.DiagnosisOnAdmission;
import com.sample.demo.entity.ExpectedLengthOfStay;
import com.sample.demo.entity.IndoorAdmission;
import com.sample.demo.entity.InitialVital;
import com.sample.demo.entity.InsuranceProvider;
import com.sample.demo.entity.OperationNote;
import com.sample.demo.entity.Patient;
import com.sample.demo.entity.PreviousMedicalHistory;
import com.sample.demo.entity.ReasonForAdmission;
import com.sample.demo.entity.TreatmentGiven;
import com.sample.demo.entity.InvestigationDone;
import com.sample.demo.entity.TreatmentAtDischarge;
import com.sample.demo.entity.TypeOfDischarge;
import com.sample.demo.service.IndoorAdmissionService;
import com.sample.demo.util.PdfQrCodeUtil;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/indoor-admissions")
public class IndoorAdmissionController {

    @Autowired
    private IndoorAdmissionService indoorAdmissionService;

    @GetMapping
    public PagedResponse<IndoorAdmissionListDto> list(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateOfAdmission"));
        return indoorAdmissionService.findAll(search, pageable);
    }

    @GetMapping("/{id}")
    public IndoorAdmissionDto getById(@PathVariable Long id) {
        return indoorAdmissionService.getById(id);
    }

    @PostMapping
    public IndoorAdmissionDto create(@RequestBody IndoorAdmissionCreateRequest request) {
        return indoorAdmissionService.create(request);
    }

    @PutMapping("/{id}")
    public IndoorAdmissionDto update(@PathVariable Long id, @RequestBody IndoorAdmissionCreateRequest request) {
        return indoorAdmissionService.update(id, request);
    }

    @PutMapping("/{id}/details")
    public IndoorAdmissionDto updateDetails(@PathVariable Long id, @RequestBody IndoorAdmissionDetailsRequest request) {
        return indoorAdmissionService.updateDetails(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        indoorAdmissionService.delete(id);
    }

    @GetMapping("/{id}/discharge-card")
    public void printDischargeCard(@PathVariable Long id, HttpServletResponse response) {
        IndoorAdmission admission = indoorAdmissionService.getEntity(id);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=discharge-card-" + id + ".pdf");

            try (OutputStream out = response.getOutputStream()) {
            // left, right, top, bottom -> reduce top margin by 54pt (3/4 inch)
            Document doc = new Document(PageSize.A4, 40, 40, 162, 36);
            // two-pass: write to temporary baos, then stamp page numbers if needed
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            com.lowagie.text.pdf.PdfWriter.getInstance(doc, baos);
            doc.open();

            // Header and section/value fonts (use pure black)
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA, 18, Font.BOLD, new Color(0, 0, 0));
            // Use pure black for section and value text
            Font sectionFont = FontFactory.getFont("Verdana", 15, Font.BOLD, new Color(0, 0, 0));
            Font valueFont = FontFactory.getFont("Verdana", 12, Font.NORMAL, new Color(0, 0, 0));

            Patient patient = admission.getPatient();
            Image qrCode = PdfQrCodeUtil.createPatientQrCode(patient != null ? patient.getIdentifier() : null);
            if (qrCode != null) {
                qrCode.scaleAbsolute(90, 90);
            }

            // Header: centered and black
            Paragraph titlePara = new Paragraph("Indoor Admission Discharge Summary", titleFont);
            titlePara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            doc.add(titlePara);
            doc.add(Chunk.NEWLINE);

            // Patient line: show "Name / Age / Sex" on the left and QR on the right (no boxed info card)
            if (patient != null) {
                String name = patient.getName() == null ? null : capitalizeWords(patient.getName());
                String age = safeNullable(patient.getAge());
                String gender = safeNullable(patient.getGender());

                StringBuilder leftBuilder = new StringBuilder();
                if (name != null) leftBuilder.append(name);
                if (age != null) { if (leftBuilder.length() > 0) leftBuilder.append(" / "); leftBuilder.append(age); }
                if (gender != null) { if (leftBuilder.length() > 0) leftBuilder.append(" / "); leftBuilder.append(gender); }

                PdfPTable topTable = new PdfPTable(new float[]{4f, 1f});
                topTable.setWidthPercentage(100);

                // Left cell: heading (same weight as other section headers) + values below
                PdfPCell leftCell = new PdfPCell();
                leftCell.setBorder(PdfPCell.NO_BORDER);
                leftCell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
                leftCell.setPadding(2f);
                // Heading: "Name / Age / Sex"
                leftCell.addElement(new Paragraph("Name / Age / Sex", sectionFont));
                // Values line
                leftCell.addElement(new Paragraph(leftBuilder.toString(), valueFont));

                PdfPCell rightCell = new PdfPCell();
                rightCell.setBorder(PdfPCell.NO_BORDER);
                // center contents so the Date paragraph is centered above the QR code
                rightCell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
                rightCell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
                if (qrCode != null) {
                    // print today's date centered above the QR code
                    try {
                        java.time.format.DateTimeFormatter df = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        String today = java.time.LocalDate.now().format(df);
                        // create a centered paragraph with bold label "Date" and the date value
                        Paragraph datePara = new Paragraph();
                        datePara.add(new com.lowagie.text.Chunk("Date ", FontFactory.getFont("Verdana", 12, Font.BOLD, new Color(0,0,0))));
                        datePara.add(new com.lowagie.text.Chunk(today, valueFont));
                        datePara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                        rightCell.addElement(datePara);
                    } catch (Exception ex) {
                        // ignore and continue
                    }
                    qrCode.setAlignment(Image.ALIGN_CENTER);
                    rightCell.addElement(qrCode);
                }

                topTable.addCell(leftCell);
                topTable.addCell(rightCell);
                doc.add(topTable);
                doc.add(Chunk.NEWLINE);
            }

            Map<String, String> admissionDetails = new LinkedHashMap<>();
            // Only include Admission Date (date-only, dd/MM/yyyy) and other location fields.
            admissionDetails.put("Admission Date", formatDateOnly(admission.getDateOfAdmission()));
            admissionDetails.put("Ward", safeNullable(admission.getWard()));
            admissionDetails.put("Room", safeNullable(admission.getRoomNumber()));
            admissionDetails.put("Bed", safeNullable(admission.getBedNumber()));
            admissionDetails.put("Department", safeNullable(admission.getDepartment()));
            admissionDetails.put("Mode of Arrival", safeNullable(admission.getModeOfArrival()));
            // Render admission details as a bulleted list (like "Conditions at Admission")
            java.util.Set<String> admissionItems = admissionDetails.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().trim().isEmpty())
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
            addSection(doc, "Admission Details", admissionItems, Function.identity(), sectionFont, valueFont);

            Map<String, String> dischargeDetails = new LinkedHashMap<>();
            // Use label "Date of Discharge" and date-only formatting
            dischargeDetails.put("Date of Discharge", formatDateOnly(admission.getDateOfDischarge()));
            dischargeDetails.put("Advance Payment", safeNullable(admission.getAdvancePaymentAmount()));
            dischargeDetails.put("Insurance Policy", safeNullable(admission.getPolicyNumber()));
            dischargeDetails.put("Guardian", safeNullable(admission.getGuardianName()));
            dischargeDetails.put("Guardian Contact", safeNullable(admission.getGuardianContactNumber()));
            // Render discharge details as a bulleted list (like "Conditions at Admission")
            java.util.Set<String> dischargeItems = dischargeDetails.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().trim().isEmpty())
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
            addSection(doc, "Discharge Details", dischargeItems, Function.identity(), sectionFont, valueFont);

            // removed dividing line per layout request
            doc.add(Chunk.NEWLINE);

            addSection(doc, "Insurance Providers", admission.getInsuranceProviders(), InsuranceProvider::getText, sectionFont, valueFont);
            addSection(doc, "Reason for Admission", admission.getReasonForAdmissions(), ReasonForAdmission::getText, sectionFont, valueFont);
            addSection(doc, "Diagnoses on Admission", admission.getDiagnosisOnAdmissions(), DiagnosisOnAdmission::getText, sectionFont, valueFont);
            addSection(doc, "Conditions at Admission", admission.getConditionAtAdmissions(), ConditionAtAdmission::getText, sectionFont, valueFont);
            addSection(doc, "Initial Vitals", admission.getInitialVitals(), InitialVital::getText, sectionFont, valueFont);
            addSection(doc, "Admission Notes", admission.getAdmissionNotes(), AdmissionNote::getText, sectionFont, valueFont);
            addSection(doc, "Consent Forms", admission.getConsentFormStatuss(), ConsentFormStatus::getText, sectionFont, valueFont);
            addSection(doc, "Admission Status", admission.getAdmissionStatusEntitys(), AdmissionStatusEntity::getText, sectionFont, valueFont);
            addSection(doc, "Expected Length of Stay", admission.getExpectedLengthOfStays(), ExpectedLengthOfStay::getText, sectionFont, valueFont);
            addSection(doc, "Current Medications", admission.getCurrentMedications(), CurrentMedication::getText, sectionFont, valueFont);
            addSection(doc, "Allergies", admission.getAllergys(), Allergy::getText, sectionFont, valueFont);
            addSection(doc, "Previous Medical History", admission.getPreviousMedicalHistorys(), PreviousMedicalHistory::getText, sectionFont, valueFont);
            addSection(doc, "Treatments Given", admission.getTreatmentGivens(), TreatmentGiven::getText, sectionFont, valueFont);
            addSection(doc, "Operation Notes", admission.getOperationNotes(), OperationNote::getText, sectionFont, valueFont);
            addSection(doc, "Investigations Done", admission.getInvestigationDones(), InvestigationDone::getText, sectionFont, valueFont);
            addSection(doc, "Treatment at Discharge", admission.getTreatmentAtDischarges(), TreatmentAtDischarge::getText, sectionFont, valueFont);
            addSection(doc, "Conditions at Discharge", admission.getConditionAtDischarges(), ConditionAtDischarge::getText, sectionFont, valueFont);
            addSection(doc, "Type of Discharge", admission.getTypeOfDischarges(), TypeOfDischarge::getText, sectionFont, valueFont);
            addSection(doc, "Recorded Discharge Dates", admission.getDateOfDischarges(), DateOfDischarge::getText, sectionFont, valueFont);

            // Footer: doctor name on bottom-right in bold
            Paragraph footer = new Paragraph("Dr Hemant Joshi", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK));
            footer.setAlignment(com.lowagie.text.Element.ALIGN_RIGHT);
            doc.add(Chunk.NEWLINE);
            doc.add(footer);

            doc.close();

            // second-pass stamping
            byte[] original = baos.toByteArray();
            com.lowagie.text.pdf.PdfReader reader = new com.lowagie.text.pdf.PdfReader(original);
            int totalPages = reader.getNumberOfPages();
            if (totalPages <= 1) {
                out.write(original);
                out.flush();
                return;
            }

            java.io.ByteArrayOutputStream finalBaos = new java.io.ByteArrayOutputStream();
            com.lowagie.text.pdf.PdfStamper stamper = new com.lowagie.text.pdf.PdfStamper(reader, finalBaos);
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
                try { bf = com.lowagie.text.pdf.BaseFont.createFont(com.lowagie.text.pdf.BaseFont.HELVETICA, com.lowagie.text.pdf.BaseFont.WINANSI, com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED); } catch (Exception ex) { /* ignore */ }
            }

            try {
                for (int i = 1; i <= totalPages; i++) {
                    com.lowagie.text.pdf.PdfContentByte cb = stamper.getOverContent(i);
                    if (cb == null) continue;
                    if (bf == null) continue;
                    com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
                    float x = pageSize.getWidth() / 2f;
                    float y = pageSize.getBottom() + 18f;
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

            out.write(finalBaos.toByteArray());
            out.flush();
            return;
        } catch (Exception ex) {
            throw new RuntimeException("Error generating discharge summary", ex);
        }
    }

    private <T> void addSection(Document doc, String title, Set<T> items, Function<T, String> mapper, Font sectionFont, Font textFont) throws DocumentException {
        if (items == null || items.isEmpty()) {
            return;
        }

        java.util.List<String> values = items.stream()
            .map(mapper)
            .filter(value -> value != null && !value.trim().isEmpty())
            .collect(Collectors.toList());

        if (values.isEmpty()) {
            return;
        }

        doc.add(new Paragraph(title, sectionFont));
        com.lowagie.text.List list = new com.lowagie.text.List(com.lowagie.text.List.UNORDERED);
        for (String value : values) {
            ListItem li = new ListItem(value, textFont);
            li.setSpacingAfter(0f);
            list.add(li);
        }
        doc.add(list);
        // no extra spacing paragraph to keep the PDF compact
    }

    private String safeNullable(Object value) {
        if (value == null) return null;
        String s = value.toString();
        if (s.trim().isEmpty()) return null;
        return s;
    }

    /**
     * Format date-like objects as dd/MM/yyyy. Supports LocalDate, LocalDateTime,
     * java.util.Date and ISO-like date strings. Returns null for null/empty input
     * or the original string if parsing fails.
     */
    private String formatDateOnly(Object value) {
        if (value == null) return null;
        try {
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

            if (value instanceof java.time.LocalDate) {
                return ((java.time.LocalDate) value).format(fmt);
            }
            if (value instanceof java.time.LocalDateTime) {
                return ((java.time.LocalDateTime) value).toLocalDate().format(fmt);
            }
            if (value instanceof java.util.Date) {
                java.time.Instant inst = ((java.util.Date) value).toInstant();
                return java.time.ZonedDateTime.ofInstant(inst, java.time.ZoneId.systemDefault()).toLocalDate().format(fmt);
            }
            // If it's a numeric timestamp in milliseconds
            if (value instanceof Number) {
                long ms = ((Number) value).longValue();
                java.time.Instant inst = java.time.Instant.ofEpochMilli(ms);
                return java.time.ZonedDateTime.ofInstant(inst, java.time.ZoneId.systemDefault()).toLocalDate().format(fmt);
            }
            // Try parsing common ISO date/time strings
            String s = value.toString().trim();
            if (s.isEmpty()) return null;
            try {
                java.time.LocalDate ld = java.time.LocalDate.parse(s, java.time.format.DateTimeFormatter.ISO_LOCAL_DATE);
                return ld.format(fmt);
            } catch (Exception ignored) {}
            try {
                java.time.LocalDateTime ldt = java.time.LocalDateTime.parse(s, java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return ldt.toLocalDate().format(fmt);
            } catch (Exception ignored) {}
            // Fallback: return original string (could already be dd/MM/yyyy)
            return s;
        } catch (Exception ex) {
            return value.toString();
        }
    }

    // Utility to capitalize each word in a name, handling hyphens and apostrophes
    // Examples: "anne-marie" -> "Anne-Marie", "o'brien" -> "O'Brien"
    private String capitalizeWords(String str) {
        if (str == null || str.isBlank()) return str;
        return java.util.Arrays.stream(str.trim().split("\\s+"))
            .map(this::capitalizeCompound)
            .collect(java.util.stream.Collectors.joining(" "));
    }

    // Capitalize a single token but preserve separators like '-' and '\'' and '.'
    private String capitalizeCompound(String token) {
        if (token == null || token.isEmpty()) return token;
        StringBuilder sb = new StringBuilder(token.length());
        boolean capitalizeNext = true;
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (capitalizeNext && Character.isLetter(c)) {
                sb.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                sb.append(Character.toLowerCase(c));
            }
            // After these separators, capitalize the next letter
            if (c == '-' || c == '\'' || c == '.') {
                capitalizeNext = true;
            }
        }
        return sb.toString();
    }

    // addInfoCard removed; replaced by addSection or inlined list rendering

    /**
     * Render simple label/value rows (no boxes, no section header). Labels on left,
     * values on right. Values are right-aligned.
     */
    // addKeyValueTable removed; not used after switching to addSection style
}
