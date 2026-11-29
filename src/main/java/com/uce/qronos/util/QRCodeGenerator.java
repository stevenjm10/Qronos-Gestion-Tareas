package com.uce.qronos.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class QRCodeGenerator {

    /**
     * Genera un código QR en formato de imagen (PNG) representado como un arreglo de bytes.
     * Esto cumple con el RF-02 (Generación de QR único).
     *
     * @param text   El contenido del QR (en nuestro caso, el UUID del estudiante).
     * @param width  Ancho de la imagen en píxeles (ej. 250).
     * @param height Alto de la imagen en píxeles (ej. 250).
     * @return byte[] Arreglo de bytes de la imagen PNG.
     * @throws WriterException Si falla la codificación del QR.
     * @throws IOException     Si falla la escritura de la imagen.
     */
    public static byte[] generarQR(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        
        // 1. Crear la matriz de bits (la "cuadrícula" del QR)
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        // 2. Configurar colores (Opcional: Negro sobre Blanco es el estándar)
        // MatrixToImageConfig config = new MatrixToImageConfig(0xFF000000, 0xFFFFFFFF);

        // 3. Escribir la matriz en un flujo de salida (Stream)
        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);

        // 4. Retornar los datos de la imagen
        return pngOutputStream.toByteArray();
    }
}