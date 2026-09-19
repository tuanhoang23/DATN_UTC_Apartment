package com.utc.smartapartment.ultils;


import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

public class QRCode {

    public static String generateQrCode(String data, int wid,int hei){
        StringBuilder result = new StringBuilder();

        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException(
                    "Dữ liệu QR không được để trống"
            );
        }
        try {

            QRCodeWriter writer = new QRCodeWriter();

            BitMatrix bitMatrix = writer.encode(
                    data,
                    BarcodeFormat.QR_CODE,
                    wid,
                    hei
            );

            BufferedImage bufferedImage =
                    MatrixToImageWriter.toBufferedImage(bitMatrix);

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            ImageIO.write(
                    bufferedImage,
                    "png",
                    outputStream
            );

            String base64 =
                    Base64.getEncoder()
                            .encodeToString(
                                    outputStream.toByteArray()
                            );

            return "data:image/png;base64," + base64;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Không thể tạo QR code",
                    e
            );
        }



    }
//
//    private QRCodeUtil() {
//
//    }


}
