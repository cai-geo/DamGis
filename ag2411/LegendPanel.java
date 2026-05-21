package ag2411;

import javax.swing.JPanel;
import java.awt.*;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class LegendPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private Color[] colors;
    private float[] fractions;
    private boolean isDiscrete = false;
    private double[] discreteValues = null;
    private double minValue;
    private double maxValue;

    public LegendPanel() {
        // Default size, but will stretch horizontally
        setPreferredSize(new Dimension(200, 60));
    }

    public void updateAuto(double[] allValues, double minValue, double maxValue) {
    	// Compute unique values (ignore NaN)
    	Set<Double> unique = new LinkedHashSet<>();
    	for (double v : allValues) {
    		if (!Double.isNaN(v)) {
    			unique.add(v);
    		}
    	}
    	int n = unique.size();
    	if (n > 0 && n <= 10) {
    		// ------- DISCRETE MODE -------
    		this.isDiscrete = true;
    		this.minValue = minValue;
    		this.maxValue = maxValue;
    		this.discreteValues = unique.stream().mapToDouble(Double::valueOf).toArray();
    		Arrays.sort(this.discreteValues);
    		// greyscale colors automatically
    		this.colors = new Color[n];
    		for (int i = 0; i < n; i++) {
    			float gray = 1f - ((float) i / (n - 1));
    			this.colors[i] = new Color(gray, gray, gray);
    		}
    	} else {
    		// ------- CONTINUOUS MODE -------
    		this.isDiscrete = false;
    		this.minValue = minValue;
    		this.maxValue = maxValue;
    		this.colors = new Color[]{Color.WHITE, Color.BLACK};
    		this.fractions = new float[]{0f, 1f};
    	}
    	repaint();
    }
    
    private void drawContinuousLegend(Graphics2D g2) {
    	int w = getWidth();
    	int h = getHeight();
    	int padding = (int) (w * 0.2);
    	int barHeight = (int)(h * 0.20);
    	int barY = h / 2 - barHeight / 2;
    	if (colors != null && fractions != null) {
    		LinearGradientPaint paint = new LinearGradientPaint(padding, barY, w - padding, barY, fractions, colors);
    		g2.setPaint(paint);
    		g2.fillRoundRect(padding, barY, w - 3 * padding, barHeight, 8, 8);
    	}
    	// NaN box
    	g2.setColor(Color.BLUE);
    	int size = barHeight;
    	int xNaN = w - padding - size;
    	g2.fillRect(xNaN, barY, size, barHeight);
    	g2.setColor(Color.BLACK);
    	g2.drawString("NaN", xNaN + size + 4, barY + barHeight - 4);
    	// Min/max labels
    	g2.drawString(String.format("%.2f", minValue), padding, barY + barHeight + 15);
    	g2.drawString(String.format("%.2f", maxValue), w - 2 * padding, barY + barHeight + 15);
    }
    
    private void drawDiscreteLegend(Graphics2D g2) {
    	int w = getWidth();
    	int h = getHeight();
    	if (colors == null || discreteValues == null) return;
    	int n = discreteValues.length;
    	int boxWidth = w / (n + 1); // +1 for NaN box
    	int boxHeight = h / 3;
    	int y = h / 2 - boxHeight / 2;
    	g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
    	// Draw discrete value boxes
    	for (int i = 0; i < n; i++) {
    		int x = i * boxWidth;
    		g2.setColor(colors[i]);
    		g2.fillRect(x + 5, y, boxWidth - 10, boxHeight);
    		g2.setColor(Color.BLACK);
    		g2.drawRect(x + 5, y, boxWidth - 10, boxHeight);
    		// Draw value label underneath box
    		String label = String.valueOf(discreteValues[i]);
    		g2.drawString(label, x + 10, y + boxHeight + 15);
    	}
    	// Draw NaN box at the end
    	int xNaN = n * boxWidth;
    	g2.setColor(Color.BLUE);
    	g2.fillRect(xNaN + 5, y, boxWidth - 10, boxHeight);
    	g2.setColor(Color.BLACK);
    	g2.drawRect(xNaN + 5, y, boxWidth - 10, boxHeight);
    	g2.drawString("NaN", xNaN + 10, y + boxHeight + 15);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        if (!isDiscrete) {
        	drawContinuousLegend(g2);
        } else {
        	drawDiscreteLegend(g2);
        }
    }
}