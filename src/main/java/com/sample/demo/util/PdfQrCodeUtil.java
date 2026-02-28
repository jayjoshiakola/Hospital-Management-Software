package com.sample.demo.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.BadElementException;
import com.lowagie.text.Image;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public final class PdfQrCodeUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int DEFAULT_SIZE = 160;

    private PdfQrCodeUtil() {
    }

    public static Image createPatientQrCode(Long patientId) {
        if (patientId == null) {
            return null;
        }
        Map<String, Object> payload = Map.of("patientId", patientId);
        try {
            String json = MAPPER.writeValueAsString(payload);
            return createQrCodeImage(json, DEFAULT_SIZE);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to serialize patient QR payload", ex);
        }
    }

    /**
     * Create a QR code that encodes the patient identifier (UUID string).
     * This is the preferred method to produce QR codes that reference patients externally.
     */
    public static Image createPatientQrCode(String patientIdentifier) {
        if (patientIdentifier == null || patientIdentifier.isBlank()) return null;
        Map<String, Object> payload = Map.of("patientIdentifier", patientIdentifier);
        try {
            String json = MAPPER.writeValueAsString(payload);
            return createQrCodeImage(json, DEFAULT_SIZE);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to serialize patient QR payload", ex);
        }
    }

    public static Image createQrCodeImage(String text, int size) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            QRCodeWriter writer = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 1);
            BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size, hints);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", baos, new MatrixToImageConfig());
            Image image = Image.getInstance(baos.toByteArray());
            image.scaleAbsolute(size, size);
            return image;
        } catch (WriterException | IOException | BadElementException ex) {
            throw new IllegalStateException("Failed to generate QR code", ex);
        }
    }
}
