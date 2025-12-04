package lambda;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.awt.image.RescaleOp;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class S3ImageProcessor {

    private static final S3Client s3Client = S3Client.builder().build();

    /**
     * Get an image from the input S3 bucket and resize the image to given width and height,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket  The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage   The path to the input image.
     * @param outputImage  The path to the output image.
     * @param newWidth     The new width of resized image.
     * @param newHeight    The new height of resized image.
     */
    public static void resize(String inputBucket, String outputBucket, String inputImage, 
                            String outputImage, int newWidth, int newHeight) {
        try {
            // Read image from S3
            BufferedImage originalImage = readImageFromS3(inputBucket, inputImage);

            // Resize the image
            Image scaledImage = originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = resizedImage.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, null);
            g2d.dispose();

            // Write image to S3
            writeImageToS3(outputBucket, outputImage, resizedImage);

        } catch (IOException e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }

    /**
     * Get an image from the input S3 bucket and grayscale the image,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket  The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage   The path to the input image.
     * @param outputImage  The path to the output image.
     */
    public static void grayscale(String inputBucket, String outputBucket, String inputImage, 
                                String outputImage) {
        try {
            // Read image from S3
            BufferedImage originalImage = readImageFromS3(inputBucket, inputImage);

            // Convert to grayscale
            BufferedImage grayscaleImage = new BufferedImage(
                originalImage.getWidth(), 
                originalImage.getHeight(), 
                BufferedImage.TYPE_BYTE_GRAY
            );
            Graphics2D g2d = grayscaleImage.createGraphics();
            g2d.drawImage(originalImage, 0, 0, null);
            g2d.dispose();

            // Write image to S3
            writeImageToS3(outputBucket, outputImage, grayscaleImage);

        } catch (IOException e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }

    /**
     * Get an image from the input S3 bucket and perform edge enhancement on the image,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket  The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage   The path to the input image.
     * @param outputImage  The path to the output image.
     */
    public static void edgeEnhancement(String inputBucket, String outputBucket, String inputImage, 
                                      String outputImage) {
        try {
            // Read image from S3
            BufferedImage originalImage = readImageFromS3(inputBucket, inputImage);

            // Define edge enhancement kernel (Laplacian filter)
            float[] edgeKernel = {
                -1, -1, -1,
                -1,  9, -1,
                -1, -1, -1
            };
            
            Kernel kernel = new Kernel(3, 3, edgeKernel);
            ConvolveOp convolveOp = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
            BufferedImage edgeImage = convolveOp.filter(originalImage, null);

            // Write image to S3
            writeImageToS3(outputBucket, outputImage, edgeImage);

        } catch (IOException e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }

    /**
     * Get an image from the input S3 bucket and perform contrast enhancement on the image using given scale and offset,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket  The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage   The path to the input image.
     * @param outputImage  The path to the output image.
     * @param scale        The scale used to indicate how we want to increase (scale > 1) or decrease (scale < 1) to contrast.
     * @param offset       The offset used to adjust the brightness.
     */
    public static void contrastEnhancement(String inputBucket, String outputBucket, String inputImage, 
                                          String outputImage, float scale, float offset) {
        try {
            // Read image from S3
            BufferedImage originalImage = readImageFromS3(inputBucket, inputImage);

            // Apply contrast enhancement
            RescaleOp rescaleOp = new RescaleOp(scale, offset, null);
            BufferedImage contrastImage = rescaleOp.filter(originalImage, null);

            // Write image to S3
            writeImageToS3(outputBucket, outputImage, contrastImage);

        } catch (IOException e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }

    /**
     * Helper method to read an image from S3 bucket.
     */
    private static BufferedImage readImageFromS3(String bucket, String key) throws IOException {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .build();

        try (InputStream inputStream = s3Client.getObject(getObjectRequest)) {
            return ImageIO.read(inputStream);
        }
    }

    /**
     * Helper method to write an image to S3 bucket.
     */
    private static void writeImageToS3(String bucket, String key, BufferedImage image) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Determine format from file extension
        String format = "png";
        if (key.toLowerCase().endsWith(".jpg") || key.toLowerCase().endsWith(".jpeg")) {
            format = "jpg";
        }
        
        ImageIO.write(image, format, outputStream);
        byte[] imageBytes = outputStream.toByteArray();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType("image/" + format)
            .build();

        s3Client.putObject(putObjectRequest, RequestBody.fromBytes(imageBytes));
    }
}