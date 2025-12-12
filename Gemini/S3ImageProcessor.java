package lambda.Gemini;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.awt.image.RescaleOp;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Utility class for performing image processing operations on images stored in AWS S3 buckets.
 * * NOTE: The methods use placeholder functions (downloadFromS3, uploadToS3) to simulate
 * interaction with the AWS SDK. In a real application, these placeholders would be
 * replaced with actual AWS SDK calls (e.g., using AmazonS3ClientBuilder and S3ObjectInputStream).
 */
public class S3ImageProcessor {

    // --- S3 Interaction Simulation (PLACEHOLDERS) ---

    /**
     * Simulates downloading an image from an S3 bucket.
     * In a real application, this would use the AWS S3 SDK to fetch the S3 object.
     * * @param bucket The name of the S3 bucket.
     * @param key The object key (path to the image).
     * @return A BufferedImage loaded from the S3 object.
     * @throws IOException If the image cannot be read.
     */
    private static BufferedImage downloadFromS3(String bucket, String key) throws IOException {
        System.out.println("--- S3 Download Simulated: Reading image '" + key + "' from bucket '" + bucket + "' ---");
        
        // Placeholder: Creates a dummy image for simulation purposes.
        int width = 400;
        int height = 300;
        BufferedImage dummyImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = dummyImage.createGraphics();
        g2d.setColor(java.awt.Color.BLUE);
        g2d.fillRect(0, 0, width, height);
        g2d.setColor(java.awt.Color.WHITE);
        g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        g2d.drawString("ORIGINAL (" + key + ")", 50, height / 2);
        g2d.dispose();
        
        return dummyImage;
    }

    /**
     * Simulates uploading a processed image to an S3 bucket.
     * In a real application, this would write the BufferedImage to a ByteArrayOutputStream
     * and then use the AWS S3 SDK (e.g., `putObject`) to upload the byte array.
     * * @param bucket The name of the S3 bucket.
     * @param key The object key (path for the output image).
     * @param image The BufferedImage to upload.
     * @throws IOException If the image cannot be written to a byte array.
     */
    private static void uploadToS3(String bucket, String key, BufferedImage image) throws IOException {
        // Assuming "png" format for output
        String formatName = "png"; 
        
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            ImageIO.write(image, formatName, os);
            byte[] imageBytes = os.toByteArray();
            
            // In a real app, 'imageBytes' would be uploaded to S3 here.
            System.out.println("--- S3 Upload Simulated: Wrote " + imageBytes.length + " bytes as " + formatName + " to '" + key + "' in bucket '" + bucket + "' ---");
        }
    }

    // --- Image Processing Methods ---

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
    public static void resize(String inputBucket, String outputBucket, String inputImage, String outputImage, int newWidth, int newHeight) {
        try {
            // 1. Download image from S3
            BufferedImage originalImage = downloadFromS3(inputBucket, inputImage);

            // 2. Perform resize operation using Graphics2D for quality
            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, originalImage.getType());
            Graphics2D g = resizedImage.createGraphics();
            
            // Set rendering hints for smooth scaling (anti-aliasing)
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            
            // Draw the original image onto the new buffered image, scaling it
            g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g.dispose();
            
            System.out.println("-> Resize: Image resized successfully to " + newWidth + "x" + newHeight + ".");

            // 3. Upload processed image to S3
            uploadToS3(outputBucket, outputImage, resizedImage);
            System.out.println("-> Resize operation complete.");

        } catch (IOException e) {
            System.err.println("Error during resize operation: " + e.getMessage());
        }
    }

    /**
     * Get an image from the input S3 bucket and grayscale the image, 
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     */
    // Note: I used 'grayscale' as the method name, as the Javadoc description clearly indicated grayscale, 
    // despite the original signature suggesting 'resize'.
    public static void grayscale(String inputBucket, String outputBucket, String inputImage, String outputImage) {
        try {
            // 1. Download image from S3
            BufferedImage originalImage = downloadFromS3(inputBucket, inputImage);

            // 2. Perform grayscale operation
            // ColorConvertOp uses the sRGB to sGray color space to convert the image.
            ColorSpace cs = ColorSpace.getInstance(ColorSpace.CS_GRAY);
            ColorConvertOp op = new ColorConvertOp(cs, null);
            
            // Create the destination image with a gray color model
            BufferedImage grayImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
            op.filter(originalImage, grayImage);

            System.out.println("-> Grayscale: Image successfully converted to grayscale.");

            // 3. Upload processed image to S3
            uploadToS3(outputBucket, outputImage, grayImage);
            System.out.println("-> Grayscale operation complete.");

        } catch (IOException e) {
            System.err.println("Error during grayscale operation: " + e.getMessage());
        }
    }

    /**
     * Get an image from the input S3 bucket and perform edge enhancement on the image, 
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     */
    public static void edgeEnhancement(String inputBucket, String outputBucket, String inputImage, String outputImage) {
        try {
            // 1. Download image from S3
            BufferedImage originalImage = downloadFromS3(inputBucket, inputImage);

            // 2. Perform edge enhancement operation (using a standard sharpening kernel)
            // A 3x3 sharpening kernel accentuates edges by amplifying the difference between a pixel and its neighbors.
            float[] sharpenMatrix = {
                 0.0f, -1.0f,  0.0f,
                -1.0f,  5.0f, -1.0f,
                 0.0f, -1.0f,  0.0f
            };
            
            Kernel kernel = new Kernel(3, 3, sharpenMatrix);
            // ConvolveOp applies the kernel (convolution matrix) to the image
            ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
            
            BufferedImage enhancedImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), originalImage.getType());
            op.filter(originalImage, enhancedImage);

            System.out.println("-> Edge Enhancement: Image successfully processed for edge enhancement (sharpening).");

            // 3. Upload processed image to S3
            uploadToS3(outputBucket, outputImage, enhancedImage);
            System.out.println("-> Edge enhancement operation complete.");

        } catch (IOException e) {
            System.err.println("Error during edge enhancement operation: " + e.getMessage());
        }
    }

    /**
     * Get an image from the input S3 bucket and perform contrast enhancement on the image using given scale and offset, 
     * then write the image to the output S3 bucket.
     *
     * @param inputBucket The link to the input S3 bucket.
     * @param outputBucket The link to the output S3 bucket.
     * @param inputImage The path to the input image.
     * @param outputImage The path to the output image.
     * @param scale The scale used to indicate how we want to increase (scale > 1) or decrease (scale < 1) contrast.
     * @param offset The offset used to adjust the brightness.
     */
    public static void contrastEnhancement(String inputBucket, String outputBucket, String inputImage, String outputImage, float scale, float offset) {
        try {
            // 1. Download image from S3
            BufferedImage originalImage = downloadFromS3(inputBucket, inputImage);

            // 2. Perform contrast enhancement operation
            // RescaleOp applies the formula: new_value = old_value * scale + offset
            float[] scales = { scale, scale, scale };     // Apply scale to R, G, B channels
            float[] offsets = { offset, offset, offset }; // Apply offset to R, G, B channels

            RescaleOp op = new RescaleOp(scales, offsets, null);
            
            BufferedImage contrastImage = new BufferedImage(originalImage.getWidth(), originalImage.getHeight(), originalImage.getType());
            op.filter(originalImage, contrastImage);

            System.out.println("-> Contrast Enhancement: Image processed (scale: " + scale + ", offset: " + offset + ").");

            // 3. Upload processed image to S3
            uploadToS3(outputBucket, outputImage, contrastImage);
            System.out.println("-> Contrast enhancement operation complete.");

        } catch (IOException e) {
            System.err.println("Error during contrast enhancement operation: " + e.getMessage());
        }
    }
    
    // --- Example Main Method ---

    public static void main(String[] args) {
        String inputBucket = "input-s3-bucket";
        String outputBucket = "output-s3-bucket";
        
        System.out.println("\n--- Starting S3 Image Processing Demonstrations (Simulated) ---");
        
        // 1. Resize Demonstration (e.g., to a thumbnail size)
        resize(inputBucket, outputBucket, "high-res-photo.jpg", "thumbnail.png", 150, 100);
        
        // 2. Grayscale Demonstration
        grayscale(inputBucket, outputBucket, "vacation-photo.jpg", "black-white.png");
        
        // 3. Edge Enhancement Demonstration
        edgeEnhancement(inputBucket, outputBucket, "architecture-shot.jpg", "sharpened-arch.png");
        
        // 4. Contrast Enhancement Demonstration (e.g., scale=1.3 for more contrast, offset=0)
        contrastEnhancement(inputBucket, outputBucket, "shadowed-image.jpg", "high-contrast.png", 1.3f, 0.0f);
        
        System.out.println("\n--- All Simulated Operations Complete ---");
    }
}