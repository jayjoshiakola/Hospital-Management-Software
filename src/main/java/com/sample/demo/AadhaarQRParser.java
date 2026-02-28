package com.sample.demo;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

public class AadhaarQRParser {

    public static void main(String[] args) throws Exception {
        String path = "/Users/jayjoshi/jayqr.jpeg"; // Aadhaar QR image path
        String numericData = readQRCode(path);
        System.out.println("📥 QR Payload Length: " + numericData.length());

        // Convert numeric string to bytes
        BigInteger bi = new BigInteger(numericData);
        byte[] fullBytes = bi.toByteArray();
        if (fullBytes[0] == 0x00) { // strip sign byte
            byte[] tmp = new byte[fullBytes.length - 1];
            System.arraycopy(fullBytes, 1, tmp, 0, tmp.length);
            fullBytes = tmp;
        }

        // Header info
        byte version = fullBytes[0];
        byte emailFlag = fullBytes[1];
        byte mobileFlag = fullBytes[2];
        System.out.println("\nUIDAI QR Version: " + version);
        System.out.println("Email included: " + (emailFlag == 1));
        System.out.println("Mobile included: " + (mobileFlag == 1));

        boolean success = false;

        for (int offset = 3; offset < 20; offset++) {
            try {
                System.out.println("\n➡️ Trying offset " + offset);
                byte[] compressedCbor = new byte[fullBytes.length - offset];
                System.arraycopy(fullBytes, offset, compressedCbor, 0, compressedCbor.length);

                byte[] decompressed = decompressZlib(compressedCbor);
                extractJ2K(decompressed);

             // Step 1: Split using 0xFF as delimiter
                String payloadStr = new String(decompressed, StandardCharsets.ISO_8859_1);
                String[] parts = payloadStr.split("\u00FF");

                // Debug all parts
                System.out.println("\n🔍 Parsed Aadhaar Fields:");
                for (int i = 0; i < parts.length; i++) {
                    System.out.println("[" + i + "] " + parts[i]);
                }

                // Step 2: Extract known fields (adjust indexes if needed)
                String name = parts[3];
                String dob = parts[4];
                String gender = parts[5];
                String address = parts[10];
                String pincode = parts[11];
                String district = parts[12];
                String state = parts[13];

                // Mobile digits usually appear near the end (check parts for numeric pattern)
                String mobileLast4 =  parts[17];
                

                System.out.println("\n👤 Name: " + name);
                System.out.println("🎂 DOB: " + dob);
                System.out.println("⚥ Gender: " + gender);
                System.out.println("🏠 Address: " + address);
                System.out.println("📍 District: " + district);
                System.out.println("🌍 State: " + state);
                System.out.println("📮 Pincode: " + pincode);
                System.out.println("📱 Mobile Last 4 Digits: " + (mobileLast4.isEmpty() ? "Not found" : mobileLast4));

                // Step 3: Extract JPEG photo
                
                success = true;
                break;
            } catch (Exception e) {
                System.out.println("❌ Offset " + offset + " failed: " + e.getMessage());
            }
        }

        if (!success) {
            System.out.println("❌ Could not decode Aadhaar QR.");
        }
    }

    private static String readQRCode(String imagePath) throws Exception {
        BufferedImage image = ImageIO.read(new File(imagePath));
        LuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
        Result result = new MultiFormatReader().decode(bitmap);
        return result.getText();
    }

    private static byte[] decompressZlib(byte[] input) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(input);
             InflaterInputStream inflater = new InflaterInputStream(bais, new Inflater(true));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = inflater.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toByteArray();
        }
    }
        
    private static void extractJ2K(byte[] decompressed) throws IOException {
        int start = -1, end = -1;

        // JPEG2000 codestream markers: Start Of Codestream (SOC) = FF 4F, End Of Codestream (EOC) = FF D9
        for (int i = 0; i < decompressed.length - 1; i++) {
            if (decompressed[i] == (byte) 0xFF && decompressed[i + 1] == (byte) 0x4F) {
                start = i;
            }
            if (decompressed[i] == (byte) 0xFF && decompressed[i + 1] == (byte) 0xD9 && start != -1) {
                end = i + 2;
                break;
            }
        }

        if (start != -1 && end != -1) {
            byte[] j2kBytes = new byte[end - start];
            System.arraycopy(decompressed, start, j2kBytes, 0, j2kBytes.length);

            try (FileOutputStream fos = new FileOutputStream("aadhaar_photo.j2k")) {
                fos.write(j2kBytes);
            }
            System.out.println("🖼️ JPEG2000 codestream saved as aadhaar_photo.j2k (" + j2kBytes.length + " bytes)");
        } else {
            System.out.println("⚠️ No JPEG2000 codestream found in payload.");
        }
    }

}
