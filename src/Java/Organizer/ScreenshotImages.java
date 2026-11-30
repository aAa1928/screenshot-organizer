package organizer;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import javax.imageio.stream.ImageInputStream;
import javax.swing.ImageIcon;

class ScreenshotImages {
    private static final int PREVIEW_WIDTH = 152;
    private static final int PREVIEW_HEIGHT = 100;

    static BufferedImage read(Path file) throws IOException {
        BufferedImage image = ImageIO.read(file.toFile());
        if (image == null) {
            throw new IOException("The file is not a readable image.");
        }
        return image;
    }

    static ImageIcon thumbnail(Path file) throws IOException {
        try (ImageInputStream input = new FileImageInputStream(file.toFile())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IOException("The file is not a readable image.");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                // Use one scale factor to fit both limits without distorting or enlarging the image.
                double scale = Math.min(1, Math.min((double) PREVIEW_WIDTH / width,
                        (double) PREVIEW_HEIGHT / height));
                int previewWidth = Math.max(1, (int) Math.round(width * scale));
                int previewHeight = Math.max(1, (int) Math.round(height * scale));

                // Decode fewer pixels when the original is much larger than the preview.
                int step = Math.max(1, (int) (1 / scale));
                ImageReadParam parameters = reader.getDefaultReadParam();
                parameters.setSourceSubsampling(step, step, 0, 0);
                BufferedImage sample = reader.read(0, parameters);

                BufferedImage preview = new BufferedImage(previewWidth, previewHeight,
                        BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = preview.createGraphics();
                try {
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    graphics.drawImage(sample, 0, 0, previewWidth, previewHeight, null);
                } finally {
                    graphics.dispose();
                }
                return new ImageIcon(preview);
            } finally {
                reader.dispose();
            }
        }
    }
}
