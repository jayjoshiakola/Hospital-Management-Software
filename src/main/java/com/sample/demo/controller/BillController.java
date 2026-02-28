package com.sample.demo.controller;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.sample.demo.dto.BillDto;
import com.sample.demo.dto.BillSaveRequest;
import com.sample.demo.dto.PagedResponse;
import com.sample.demo.entity.Bill;
import com.sample.demo.entity.BillItem;
import com.sample.demo.entity.Patient;
import com.sample.demo.service.BillService;
import com.sample.demo.util.PdfQrCodeUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    @Autowired
    private BillService billService;

    private static final Locale INR_LOCALE = Locale.forLanguageTag("en-IN");

    @GetMapping
    public PagedResponse<BillDto> list(
        @RequestParam(value = "search", required = false) String search,
        @RequestParam(value = "page", defaultValue = "0") int page,
        @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return billService.list(search, page, size);
    }

    @GetMapping("/{id}")
    public BillDto getById(@PathVariable Long id) {
        return billService.getById(id);
    }

    @PostMapping
    public BillDto create(@RequestBody BillSaveRequest request) {
        return billService.create(request);
    }

    @PutMapping("/{id}")
    public BillDto update(@PathVariable Long id, @RequestBody BillSaveRequest request) {
        return billService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        billService.delete(id);
    }

    @GetMapping("/{id}/pdf")
    public void print(@PathVariable Long id, HttpServletResponse response) {
        Bill bill = billService.getEntity(id);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "inline; filename=bill-" + id + ".pdf");

        try (OutputStream out = response.getOutputStream()) {
            // left, right, top, bottom -> set top margin to 162 (2.25 inches) — reduced by 3/4 inch from previous 3in
            Document document = new Document(PageSize.A4, 36, 36, 162, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLACK);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.BLACK);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);

            Patient patient = bill.getPatient();
            Image qrCode = PdfQrCodeUtil.createPatientQrCode(patient != null ? patient.getIdentifier() : null);
            if (qrCode != null) {
                qrCode.scaleAbsolute(90, 90);
                // do not add here; we'll add it later next to bill details so it appears lower on the page
                // center the image so when added inside a centered cell it aligns to the cell center
                qrCode.setAlignment(Image.ALIGN_CENTER);
            }

            document.add(new Paragraph("Hospital Invoice", titleFont));
            document.add(new Paragraph("Generated on: " + LocalDate.now(), bodyFont));
            document.add(Chunk.NEWLINE);

            // Header layout: left (bill details) | right (patient details + QR aligned to far right)
            // Narrower left column so patient section shifts left visually.
            PdfPTable headerTable = new PdfPTable(new float[]{2.2f, 2.3f});
            headerTable.setWidthPercentage(100);

            // Left cell: Bill details
            PdfPCell billCell = new PdfPCell();
            billCell.setBorder(PdfPCell.NO_BORDER);
            billCell.setPaddingRight(14f); // add a little gutter between columns
            billCell.addElement(new Paragraph("Bill Details", sectionFont));
            billCell.addElement(new Paragraph("Bill #: " + bill.getId(), bodyFont));
            billCell.addElement(new Paragraph("Bill Date: " + safe(bill.getDate()), bodyFont));
            billCell.addElement(new Paragraph("Status: " + safe(bill.getStatus()), bodyFont));

            // Right cell will contain a nested 2-col table: patient info | QR (so QR is flush right)
            PdfPCell patientOuter = new PdfPCell();
            patientOuter.setBorder(PdfPCell.NO_BORDER);
            patientOuter.setPaddingLeft(0f);
            PdfPTable patientInner = new PdfPTable(new float[]{3.2f, 1f});
            patientInner.setWidthPercentage(100);

            // Patient info cell (inner left)
            PdfPCell patientInfoCell = new PdfPCell();
            patientInfoCell.setBorder(PdfPCell.NO_BORDER);
            patientInfoCell.addElement(new Paragraph("Patient", sectionFont));
            if (patient != null) {
                patientInfoCell.addElement(new Paragraph("Name: " + safe(patient.getName()), bodyFont));
                patientInfoCell.addElement(new Paragraph("Phone: " + safe(patient.getPhoneNumber()), bodyFont));
                patientInfoCell.addElement(new Paragraph("City: " + safe(patient.getCity()), bodyFont));
            } else {
                patientInfoCell.addElement(new Paragraph("N/A", bodyFont));
            }

            // QR cell (inner right) — center contents so date label centers over QR
            PdfPCell qrCell = new PdfPCell();
            qrCell.setBorder(PdfPCell.NO_BORDER);
            qrCell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);
            qrCell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
            if (qrCode != null) {
                // ensure consistent size & right alignment
                qrCode.scaleAbsolute(90, 90);
                qrCode.setAlignment(Image.ALIGN_CENTER);
                // print today's date centered above the QR code
                try {
                    java.time.format.DateTimeFormatter df = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    String today = java.time.LocalDate.now().format(df);
                    // create a centered paragraph with bold label "Date" on the left and the date value on the right
                    Paragraph datePara = new Paragraph();
                    datePara.add(new com.lowagie.text.Chunk("Date ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK)));
                    datePara.add(new com.lowagie.text.Chunk(today, bodyFont));
                    datePara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                    qrCell.addElement(datePara);
                } catch (Exception ex) {
                    // ignore formatting errors and continue to add QR
                }
                qrCell.addElement(qrCode);
            }

            patientInner.addCell(patientInfoCell);
            patientInner.addCell(qrCell);
            patientOuter.addElement(patientInner);

            headerTable.addCell(billCell);
            headerTable.addCell(patientOuter);
            document.add(headerTable);
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Bill Items", sectionFont));
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setSpacingBefore(8f);
            table.setWidths(new float[]{4f, 1.2f, 1.3f, 1.5f});

            addHeaderCell(table, "Description");
            addHeaderCell(table, "Qty");
            addHeaderCell(table, "Rate");
            addHeaderCell(table, "Amount");

            Set<BillItem> items = bill.getItems();
            if (items != null && !items.isEmpty()) {
                for (BillItem item : items) {
                    table.addCell(createCell(safe(item.getDescription()), bodyFont));
                    table.addCell(createCell(String.valueOf(item.getQuantity()), bodyFont));
                    table.addCell(createCell(formatMoney(item.getRate()), bodyFont));
                    table.addCell(createCell(formatMoney(item.getAmount()), bodyFont));
                }
            } else {
                PdfPCell emptyCell = new PdfPCell(new Paragraph("No items", bodyFont));
                emptyCell.setColspan(4);
                table.addCell(emptyCell);
            }

            document.add(table);
            document.add(Chunk.NEWLINE);

            BigDecimal subtotal = items == null ? BigDecimal.ZERO : items.stream()
                .map(BillItem::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal discount = defaultZero(bill.getDiscount());
            BigDecimal net = defaultZero(bill.getTotalAmount());
            BigDecimal paid = defaultZero(bill.getPaidAmount());
            BigDecimal balance = net.subtract(paid);
            if (balance.compareTo(BigDecimal.ZERO) < 0) {
                balance = BigDecimal.ZERO;
            }

            document.add(new Paragraph("Subtotal: " + formatMoney(subtotal), bodyFont));
            document.add(new Paragraph("Discount: " + formatMoney(discount), bodyFont));
            document.add(new Paragraph("Net Total: " + formatMoney(net), bodyFont));
            document.add(new Paragraph("Paid: " + formatMoney(paid), bodyFont));
            document.add(new Paragraph("Balance Due: " + formatMoney(balance), bodyFont));
            document.add(Chunk.NEWLINE);
            // Footer: doctor name on bottom-right in bold
            Paragraph footer = new Paragraph("Dr Hemant Joshi", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.BLACK));
            footer.setAlignment(com.lowagie.text.Element.ALIGN_RIGHT);
            document.add(footer);

            document.close();
        } catch (IOException | DocumentException ex) {
            throw new RuntimeException("Failed to generate bill PDF", ex);
        }
    }

    private void addHeaderCell(PdfPTable table, String text) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
        PdfPCell cell = new PdfPCell(new Paragraph(text, headerFont));
        cell.setBackgroundColor(new Color(29, 53, 87));
        cell.setPadding(8f);
        table.addCell(cell);
    }

    private PdfPCell createCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setPadding(6f);
        return cell;
    }

    private String safe(Object value) {
        return value == null ? "—" : value.toString();
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String formatMoney(BigDecimal value) {
        NumberFormat format = NumberFormat.getCurrencyInstance(INR_LOCALE);
        return format.format(defaultZero(value));
    }
}
