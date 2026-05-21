package ag2411;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

public class BackgroundPanel extends JPanel {

    private BufferedImage bgImage;

    public BackgroundPanel(String imagePath) {
    	try (InputStream is = getClass().getResourceAsStream(imagePath)) {
    		if (is == null) {
    			System.err.println("Resource not found: " + imagePath);
    		} else {
    			System.out.println("Resource found, available bytes: " + is.available());
    			bgImage = ImageIO.read(is);
    			if (bgImage == null) {
    				System.err.println("Failed to decode image: " + imagePath);
    			} else {
    				System.out.println("Image loaded successfully!");
    			}
    		}
    	} catch (IOException e) {
    		e.printStackTrace();
    	}
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bgImage != null) {
            int panelWidth = getWidth();
            int panelHeight = getHeight();

            double imageAspect = (double) bgImage.getWidth() / bgImage.getHeight();
            double panelAspect = (double) panelWidth / panelHeight;

            int drawWidth, drawHeight;

            if (panelAspect > imageAspect) {
                // panel is wider than image
                drawHeight = panelHeight;
                drawWidth = (int) (panelHeight * imageAspect);
            } else {
                // panel is taller than image
                drawWidth = panelWidth;
                drawHeight = (int) (panelWidth / imageAspect);
            }

            int x = (panelWidth - drawWidth) / 2;
            int y = (panelHeight - drawHeight) / 2;

            g.drawImage(bgImage, x, y, drawWidth, drawHeight, this);
        }
    }
}