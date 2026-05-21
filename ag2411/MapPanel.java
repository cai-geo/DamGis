package ag2411;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ResourceBundle;

// MapPanel is a subclass of JPanel and thus inherits all its attributes and methods.
public class MapPanel extends JPanel {
    // ATTRIBUTES: All attributes inherited from JPanel plus:
    public BufferedImage image;     // image 
    public int scale;               // scale of image
    private double zoom = 1;
    private double offsetX = 0;
    private double offsetY = 0;
    private Point lastDragPoint = null;
    private double originX, originY, resolution;
    private int nRows, nCols;
    private DamGIS parent;
    private JLabel statusBar;
    public ResourceBundle bundle;

    // CONSRUCTOR: All the constructors inherited from JPanel plus:
    public MapPanel(BufferedImage image, int scale, Layer layer, DamGIS parent, ResourceBundle bundle) {
        // Instantiate a MapPanel in the same way JPanel does.
        super();
        // Initialize additional attributes
        this.image = image; 
        this.scale = scale;
        this.parent = parent;
        this.originX = layer.origin[0];
        this.originY = layer.origin[1];
        this.resolution = layer.resolution;
        this.nRows = layer.nRows;
        this.nCols = layer.nCols;
        this.bundle = bundle;
      
        // Scaling & panning
        MouseAdapter mouseHandler = new MouseAdapter() {
        	@Override
        	public void mousePressed(MouseEvent e) {
        		lastDragPoint = e.getPoint();
        	}
        	@Override
        	public void mouseDragged(MouseEvent e) {
        		if (lastDragPoint != null) {
        			int dx = e.getX() - lastDragPoint.x;
        			int dy = e.getY() - lastDragPoint.y;
        			offsetX += dx;
        			offsetY += dy;
        			lastDragPoint = e.getPoint();
        			repaint();
        		}
        	}
        	@Override
        	public void mouseReleased(MouseEvent e) {
        		lastDragPoint = null;
        	}
        	@Override
        	public void mouseWheelMoved(MouseWheelEvent e) {
        		double oldZoom = zoom;
        		if (e.getWheelRotation() < 0) zoom *= 1.1; // zoom in
        		else zoom /= 1.1; // zoom out
        		zoom = Math.max(0.1, Math.min(zoom, 10.0));
        		// Around the center point of the mouse
        		double cx = e.getX();
        		double cy = e.getY();
        		offsetX = cx - (cx - offsetX) * (zoom / oldZoom);
        		offsetY = cy - (cy - offsetY) * (zoom / oldZoom);
        		repaint();
        	}
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        addMouseWheelListener(mouseHandler);
        
        addMouseMotionListener(new MouseAdapter() {
        	@Override
        	public void mouseMoved(MouseEvent e) {
        		updateMouseCoordinate(e.getX(), e.getY());
        	}
        });
    }

	// METHODS: All methods inherited from JPanel plus:
    // The @Override tag will be ignored by the complier. 
    // It just signifies that MapPanel modifies JPanel’s paintComponent() method.
    public BufferedImage getImage() {
    	return image;
    }
    
    public void updateStatus(String text) {
    	statusBar.setText(text);
    }
    
    public void setresourceBundle(ResourceBundle bundle) {
    	this.bundle = bundle;
    }
    
    public void updateMouseCoordinate(int x, int y) {
    	// Reverse scaling and translation
    	double realX = (x - offsetX) / (scale * zoom);
    	double realY = (y - offsetY) / (scale * zoom);
    	int col = (int) realX;
    	int row = (int) realY;
    	// Out of bounds
    	if (col < 0 || col >= nCols || row < 0 || row >= nRows) {
    		parent.updateStatus(bundle.getString("layer.coords.outofbounds"));
    		return;
    	}
    	// Location of mouse
    	double mapX = originX + col * resolution;
    	double mapY = originY + (nRows - row - 1) * resolution;
    	// Update the status bar
    	parent.updateStatus(String.format(bundle.getString("layer.coords"), row, col, mapX, mapY));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
    	super.paintComponent(g);
    	// no image no paint
    	if (image == null) {
    		return;
    	}
    	// Copy Graphics2D
    	Graphics2D g2d = (Graphics2D) g.create();
    	// Set translation and zoom in/out
    	AffineTransform at = new AffineTransform();
    	at.translate(offsetX, offsetY);
    	at.scale(scale * zoom, scale * zoom); 
    	// DrawImage
    	g2d.drawImage(image, at, null);
    	g2d.dispose();
    }
}