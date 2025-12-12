package lambda.ChatGPT;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.*;
import java.io.ByteArrayOutputStream;

public class ImageProcessor {

    // ---------- Utility: Read image from S3 ----------
    private static BufferedImage readFromS3(String bucket, String key) throws Exception {
        S3Client s3 = S3Client.builder().build();

        ResponseInputStream<?> response = s3.getObject(
                GetObjectRequest.builder().bucket(bucket).key(key).build()
        );

        return ImageIO.read(response);
    }

    // ---------- Utility: Write image to S3 ----------
    private static void writeToS3(BufferedImage img, String bucket, String key) throws Exception {
        S3Client s3 = S3Client.builder().build();

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(img, "png", os);
        byte[] bytes = os.toByteArray();

        s3.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key).build(),
                RequestBody.fromBytes(bytes)
        );
    }

    // ============================================================
    // 1. Resize
    // ============================================================
    /**
     * Get an image from the input S3 bucket and resize the image to given width and height,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     * @param newWidth The new width of resized image.
     * @param newHeight The new height of resized image.
     */
    public static void resize(String inputBucket, String outputBucket,
                              String inputImage, String outputImage,
                              int newWidth, int newHeight) {

        try {
            BufferedImage src = readFromS3(inputBucket, inputImage);
            BufferedImage resized = new BufferedImage(newWidth, newHeight, src.getType());

            Graphics2D g = resized.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(src, 0, 0, newWidth, newHeight, null);
            g.dispose();

            writeToS3(resized, outputBucket, outputImage);

        } catch (Exception e) {
            throw new RuntimeException("Resize failed", e);
        }
    }

    // ============================================================
    // 2. Grayscale
    // ============================================================
    /**
     * Get an image from the input S3 bucket and grayscale the image,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     */
    public static void grayscale(String inputBucket, String outputBucket,
                                 String inputImage, String outputImage) {

        try {
            BufferedImage src = readFromS3(inputBucket, inputImage);
            BufferedImage gray = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);

            Graphics g = gray.getGraphics();
            g.drawImage(src, 0, 0, null);
            g.dispose();

            writeToS3(gray, outputBucket, outputImage);

        } catch (Exception e) {
            throw new RuntimeException("Grayscale failed", e);
        }
    }

    // ============================================================
    // 3. Edge Enhancement (Convolution)
    // ============================================================
    /**
     * Get an image from the input S3 bucket and perform edge enhancement on the image,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     */
    public static void edgeEnhancement(String inputBucket, String outputBucket,
                                       String inputImage, String outputImage) {

        try {
            BufferedImage src = readFromS3(inputBucket, inputImage);

            // Simple edge enhancement kernel
            float[] sharpenKernel = {
                    0, -1,  0,
                   -1,  5, -1,
                    0, -1,  0
            };

            Kernel kernel = new Kernel(3, 3, sharpenKernel);
            ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
            BufferedImage result = op.filter(src, null);

            writeToS3(result, outputBucket, outputImage);

        } catch (Exception e) {
            throw new RuntimeException("Edge enhancement failed", e);
        }
    }

    // ============================================================
    // 4. Contrast Enhancement (RescaleOp)
    // ============================================================
    /**
     * Get an image from the input S3 bucket and perform contrast enhancement on the image using given scale and offset,
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     * @param scale The scale used to increase (>1) or decrease (<1) contrast.
     * @param offset The offset used to adjust brightness.
     */
    public static void contrastEnhancement(String inputBucket, String outputBucket,
                                           String inputImage, String outputImage,
                                           float scale, float offset) {

        try {
            BufferedImage src = readFromS3(inputBucket, inputImage);

            RescaleOp contrast = new RescaleOp(scale, offset, null);
            BufferedImage result = contrast.filter(src, null);

            writeToS3(result, outputBucket, outputImage);

        } catch (Exception e) {
            throw new RuntimeException("Contrast enhancement failed", e);
        }
    }
}
