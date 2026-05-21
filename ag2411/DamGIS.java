package ag2411;

import java.awt.BorderLayout;
import java.awt.Desktop;
import javax.swing.UIManager;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.HashMap;
import javax.swing.border.TitledBorder;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.imageio.ImageIO;


public class DamGIS extends JFrame {
	
	private JPanel contentPane;
	private MapPanel mapPanel;
	private DefaultListModel<String> layerListModel = new DefaultListModel<>();
	private JList<String> layerList = new JList<String>(layerListModel);
    private File[] selectedFiles;
    private Layer selectedLayer;
    private BackgroundPanel background;
    private HashMap<String, Layer> layerMap = new HashMap<String, Layer>();
    private JPopupMenu menu = new JPopupMenu();
    private JLabel statusBar;
    private LegendPanel legendPanel;
    
    private JMenuItem menuLangEn;
    private JMenuItem menuLangSv;
    private JMenuItem menuLangZh;
    private JMenu menuLanguage;
    private JMenu menuFile;
    private JMenuItem menuFileOpen;
    private JMenuItem menuFileSave;
    private ResourceBundle bundle;

    private JMenu menuOperations;
    private JMenu localOperations;
    private JMenu focalOperations;
    private JMenu zonalOperations;
    private JMenu distanceOperations;
    private JMenu menuHelp;
    private JButton exitButton;
    private JScrollPane layerScroll;
    private JMenuItem menuLocalSum;
    private JMenuItem menuLocalDiff;
    private JMenuItem menuLocalMultiply;
    private JMenuItem menuLocalDivide;
    private JMenuItem menuLocalFlooding;
    private JMenuItem menuFocalVariety;
    private JMenuItem menuFocalMedian;
    private JMenuItem menuFocalSlope;
    private JMenuItem menuZonalMinimum;
    private JMenuItem menuZonalMaximum;
    private JMenuItem menuEuclideanDistance;
    private JMenuItem helpItem;
    private JMenuItem rename;
    private JMenuItem delete;
    private JMenuItem zoom;
    
    
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                DamGIS frame = new DamGIS();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    
    private void switchLanguage(Locale locale) {
        bundle = ResourceBundle.getBundle("ag2411.Messages", locale);

        setTitle(bundle.getString("app.title"));
        menuFile.setText(bundle.getString("menu.file"));
        menuFileOpen.setText(bundle.getString("menu.open"));
        menuFileSave.setText(bundle.getString("menu.save"));
        menuOperations.setText(bundle.getString("menu.operations"));
        localOperations.setText(bundle.getString("menu.operations.local"));
        focalOperations.setText(bundle.getString("menu.operations.focal"));
        zonalOperations.setText(bundle.getString("menu.operations.zonal"));
        distanceOperations.setText(bundle.getString("menu.operations.distance"));
        menuLanguage.setText(bundle.getString("menu.language"));
        menuLangEn.setText(bundle.getString("lang.english"));
        menuLangSv.setText(bundle.getString("lang.swedish"));
        menuLangZh.setText(bundle.getString("lang.chinese"));
        menuHelp.setText(bundle.getString("menu.help"));
        helpItem.setText(bundle.getString("menu.help.open"));
        exitButton.setText(bundle.getString("button.exit"));
        TitledBorder border = (TitledBorder) layerScroll.getBorder();
        border.setTitle(bundle.getString("border.layers"));
        layerScroll.repaint();
        
        menuLocalSum.setText(bundle.getString("menu.local.sum"));
        menuLocalDiff.setText(bundle.getString("menu.local.diff"));
        menuLocalMultiply.setText(bundle.getString("menu.local.multiply"));
        menuLocalDivide.setText(bundle.getString("menu.local.divide"));
        menuLocalFlooding.setText(bundle.getString("menu.local.flooding"));
        menuFocalVariety.setText(bundle.getString("menu.focal.variety"));
        menuFocalMedian.setText(bundle.getString("menu.focal.median"));
        menuFocalSlope.setText(bundle.getString("menu.focal.slope"));
        menuZonalMinimum.setText(bundle.getString("menu.zonal.minimum"));
        menuZonalMaximum.setText(bundle.getString("menu.zonal.maximum"));
        menuEuclideanDistance.setText(bundle.getString("menu.distance"));
        
        rename.setText(bundle.getString("layer.rename"));
        delete.setText(bundle.getString("layer.delete"));
        zoom.setText(bundle.getString("layer.zoom"));
        
        UIManager.put("FileChooser.openDialogTitleText", bundle.getString("filechooser.open"));
        UIManager.put("FileChooser.openButtonText", bundle.getString("filechooser.open"));
        UIManager.put("FileChooser.cancelButtonText", bundle.getString("filechooser.cancel"));
        UIManager.put("FileChooser.fileNameLabelText", bundle.getString("filechooser.filename"));
        UIManager.put("FileChooser.filesOfTypeLabelText", bundle.getString("filechooser.filetype"));
        UIManager.put("FileChooser.saveButtonText", bundle.getString("filechooser.save"));
        UIManager.put("FileChooser.lookInLabelText", bundle.getString("filechooser.lookin"));
        if (mapPanel != null) {
        	mapPanel.setresourceBundle(bundle);
        }
        SwingUtilities.updateComponentTreeUI(this);


        getJMenuBar().revalidate();
        getJMenuBar().repaint();
    }
    

    public DamGIS() {
    	bundle = ResourceBundle.getBundle("ag2411.Messages_en", Locale.ENGLISH);
    	// ----------------------------
        // FRAME SETUP
        // ----------------------------
    	setTitle("DamGIS");
        Dimension screenSize = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        int frameWidth = (int) (screenSize.width * 0.9);
        int frameHeight = (int) (screenSize.height * 0.9); 
        setSize(frameWidth, frameHeight);
        setMinimumSize(new Dimension((int)(screenSize.width * 0.35),(int)(screenSize.height * 0.45)));
        setLocationRelativeTo(null); // center the window

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        contentPane = new JPanel();
        contentPane.setLayout(new BorderLayout());
        
        background = new BackgroundPanel("/img/DamGISlogo.png");
        setContentPane(contentPane);
        
        statusBar = new JLabel();
        JPanel southPanel = new JPanel(new BorderLayout());
        legendPanel = new LegendPanel();
        southPanel.add(statusBar, BorderLayout.WEST);
        southPanel.add(legendPanel, BorderLayout.EAST);
        southPanel.setOpaque(false);
        contentPane.add(southPanel, BorderLayout.SOUTH);
        contentPane.add(background, BorderLayout.CENTER);

        
        // ----------------------------
        // LAYERS PANEL
        // ----------------------------
        layerScroll = new JScrollPane(layerList);
        layerScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        layerScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        layerScroll.setBorder(BorderFactory.createTitledBorder(bundle.getString("border.layers")));
        JPanel layerPanel = new JPanel(new BorderLayout());
        layerPanel.add(layerScroll, BorderLayout.CENTER);
        contentPane.add(layerPanel, BorderLayout.WEST);
        
        rename = new JMenuItem(bundle.getString("layer.rename"));
        delete = new JMenuItem(bundle.getString("layer.delete"));
        zoom = new JMenuItem(bundle.getString("layer.zoom"));
        menu.add(rename);
        menu.add(delete);
        menu.add(zoom);
        layerList.setComponentPopupMenu(menu);
        
        rename.addActionListener(e -> renameLayer());
        delete.addActionListener(e -> deleteLayer());
        zoom.addActionListener(e -> zoomToLayer());


        // ----------------------------
        // SCALING
        // ----------------------------
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
            	updateGlobalFontScaling();
            	int w = getWidth();
                int h = getHeight();
                

                layerPanel.setPreferredSize(new Dimension((int)(w*0.2+15), h));
                layerPanel.revalidate();
                southPanel.setPreferredSize(new Dimension(w,(int)(h*0.1+15)));
                legendPanel.setPreferredSize(new Dimension((int) (w*0.5), (int)(h*0.1+15)));
                southPanel.revalidate();
                if (legendPanel != null) {
                    legendPanel.revalidate();
                    legendPanel.repaint();
                }
            }
        });
        
        
        // ----------------------------
        // MENU BAR
        // ----------------------------
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);
        
        
        // ----------------------------
        // FILE MENU (LEFT)
        // ----------------------------
        menuFile = new JMenu("File");
        menuBar.add(menuFile);
        
        int menuShortcutKey = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        
        menuFileOpen = new JMenuItem("Open", new ImageIcon(new ImageIcon(getClass().getResource("/icons/Open.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        menuFileOpen.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, menuShortcutKey));
        menuFile.add(menuFileOpen);
        menuFileOpen.addActionListener(e -> openFiles());
        
        menuFileSave = new JMenuItem("Save", new ImageIcon(new ImageIcon(getClass().getResource("/icons/SSave.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        menuFileSave.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, menuShortcutKey));
        menuFile.add(menuFileSave);
        menuFileSave.addActionListener(e -> saveCurrentMap("png"));
         
         
        // ----------------------------
        // OPERATIONS MENU (LEFT)
        // ----------------------------
        menuOperations = new JMenu("Operations");
        menuBar.add(menuOperations);
        
        localOperations = new JMenu("Local");
        focalOperations = new JMenu("Focal");
        zonalOperations = new JMenu("Zonal");
        distanceOperations = new JMenu("Distance");
        menuOperations.add(localOperations);
        menuOperations.add(focalOperations);
        menuOperations.add(zonalOperations);
        menuOperations.add(distanceOperations);
        
        localOperations.add(menuLocalSum = new JMenuItem("Local Sum"));
        localOperations.add(menuLocalDiff = new JMenuItem("Local Difference"));
        localOperations.add(menuLocalMultiply = new JMenuItem("Local Multiply"));
        localOperations.add(menuLocalDivide = new JMenuItem("Local Divide"));
        localOperations.add(menuLocalFlooding = new JMenuItem("Local Flooding"));
        
        focalOperations.add(menuFocalVariety = new JMenuItem("Focal Variety"));
        focalOperations.add(menuFocalMedian = new JMenuItem("Focal Median"));
        focalOperations.add(menuFocalSlope = new JMenuItem("Focal Slope"));
        
        zonalOperations.add(menuZonalMinimum = new JMenuItem("Zonal Minimum"));
        zonalOperations.add(menuZonalMaximum = new JMenuItem("Zonal Maximum"));
        
        distanceOperations.add(menuEuclideanDistance = new JMenuItem("Euclidean Distance"));
        
        
        // ----------------------------
        // CENTER SPACE (GLUE)
        // ----------------------------
        menuBar.add(Box.createHorizontalGlue());
        
        
        // ----------------------------
        // LANGUAGE MENU (RIGHT)
        // ----------------------------
        menuLanguage = new JMenu("");
        menuLanguage.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/icons/united-kingdom.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        
        menuLangEn = new JMenuItem("English", new ImageIcon(new ImageIcon(getClass().getResource("/icons/united-kingdom.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        menuLangZh = new JMenuItem("中文", new ImageIcon(new ImageIcon(getClass().getResource("/icons/china.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        menuLangSv = new JMenuItem("Svenska", new ImageIcon(new ImageIcon(getClass().getResource("/icons/sweden.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        menuLanguage.add(menuLangEn);
        menuLanguage.add(menuLangZh);
        menuLanguage.add(menuLangSv);
        
        menuBar.add(menuLanguage);
        
        menuLangEn.addActionListener(e -> {
        	switchLanguage(Locale.ENGLISH);
        	menuLanguage.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/icons/united-kingdom.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        });
        menuLangSv.addActionListener(e -> {
        	switchLanguage(new Locale("sv"));
        	menuLanguage.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/icons/sweden.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        });
        menuLangZh.addActionListener(e -> {
        	switchLanguage(Locale.CHINESE);
        	menuLanguage.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/icons/china.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        });
        
        
        // ----------------------------
        // HELP APPLICATION
        // ----------------------------
        menuHelp = new JMenu("Help");
        helpItem = new JMenuItem("Open help.pdf");
        
        helpItem.addActionListener(e -> openPdfFromResources("/help.pdf"));
        
        menuHelp.add(helpItem);
        menuBar.add(menuHelp);
        
        
        // ----------------------------
        // EXIT APPLICATION
        // ----------------------------
        exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> System.exit(0));
        
        menuBar.add(exitButton);
        
        
        // ----------------------------
        // RUN OPERATIONS
        // ----------------------------
        // Implement localSum
        menuLocalSum.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		localOperation("localSum");
        	}
        });
        
        // Implement localDiff
        menuLocalDiff.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		localOperation("localDiff");
        	}
        });
        
        // Implement localMultiply
        menuLocalMultiply.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		localOperation("localMultiply");
        	}
        });
        
        // Implement localDivide
        menuLocalDivide.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		localOperation("localDivide");
        	}
        });
        
        // Implement localFlooding
        menuLocalFlooding.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		localOperationFlooding("localFlooding");
        	}
        });
        
        // Implement focalVariety
        menuFocalVariety.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		focalOperation("focalVariety");
        	}
        });
        
        // Implement focalMedian
        menuFocalMedian.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		focalOperation("focalMedian");
        	}
        });
        
        // Implement focalSlope
        menuFocalSlope.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		focalOperation("focalSlope");
        	}
        });
        
        // Implement zonalMinimum
        menuZonalMinimum.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		zonalOperation("zonalMinimum");
        	}
        });
        
        // Implement zonalMaximum
        menuZonalMaximum.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		zonalOperation("zonalMaximum");
        	}
        });
        
        // Implement euclidianDistance
        menuEuclideanDistance.addActionListener(new ActionListener() {
        	@Override
        	public void actionPerformed(ActionEvent e) {
        		distanceOperation("euclideanDistance");
        	}
        });
        
        layerList.addListSelectionListener(e -> {
    		if (!e.getValueIsAdjusting()) {
    			selectedLayer = layerMap.get(layerList.getSelectedValue());
    		}
    	});
        
        
        // ----------------------------
        // SWITCH LAYER
        // ----------------------------
    	layerList.addMouseListener(new MouseAdapter(){
    		@Override
    		public void mouseClicked(MouseEvent e) {
    			if (e.getClickCount() == 2) {
    				e.consume();
    				int index = layerList.locationToIndex(e.getPoint());
    				if (index!= -1) {
    					String element = (String)
    					layerList.getModel().getElementAt(index);
    					selectedLayer = layerMap.get(element);
    					int scale = 2;
    					viewMapLayer(selectedLayer, scale);
    				}
    			}
    		}
    	});
    }
    
    
    public void updateStatus(String text) {
    	statusBar.setText(text);
    }
    
    
    private void viewMapLayer(Layer layer, int scale) {
    	selectedLayer = layer;
    	BufferedImage layerImage;
    	layerImage = layer.toImage();
    	
    	if (mapPanel != null) {
    		contentPane.remove(mapPanel);
    	}
    	if (background != null) {
    		contentPane.remove(background);
    	}
        int h = getHeight();
        int layerHeight = layerImage.getHeight();
        scale =(int)(h/layerHeight);
        mapPanel = new MapPanel(layerImage, scale, selectedLayer, this, bundle);
    	
    	contentPane.add(mapPanel,BorderLayout.CENTER);
    	contentPane.revalidate();
    	contentPane.repaint();
    	
    	// Compute min/max per pixel
    	double[] minMax = layer.getMinMax();
    	double minValue = minMax[0];
    	double maxValue = minMax[1];

    	// Update the bottom-panel legend
    	double[] values = layer.getUniqueValues();
    	legendPanel.updateAuto(values, minValue, maxValue);
    }
    
    
    private void renameLayer() {
    	int index = layerList.getSelectedIndex();
    	if (index < 0) {
    		return;
    	}
    	String oldName= layerListModel.get(index);
    	String newName = JOptionPane.showInputDialog(bundle.getString("layer.newname"), oldName);
    	if (newName == null || newName.trim().isEmpty()) {
    	    return;
    	}
    	
    	if (newName.equals(oldName) ) {
    		return;
    	}
    	if (layerMap.containsKey(newName)) {
    		JOptionPane.showMessageDialog(null, bundle.getString("error.nameexist"));
    		return;
    	}
    	
    	Layer layer = layerMap.remove(oldName);
    	layerMap.put(newName, layer);
    	layerListModel.set(index, newName);
    	
    }
    
    
    private void deleteLayer() {
    	String removeKey = null;
    	for (String key : layerMap.keySet()) {
    		if (layerMap.get(key) == selectedLayer) {
    			removeKey = key;
    		}
    	}
    	if (removeKey != null) {
    		layerListModel.removeElement(removeKey);
    		layerMap.remove(removeKey);
    	}
    	selectedLayer = null;
    	contentPane.remove(mapPanel);
    	contentPane.add(background,BorderLayout.CENTER);
    	contentPane.revalidate();
    	contentPane.repaint();

    }
    
    
    private void zoomToLayer() {
    	int index = layerList.getSelectedIndex();
    	if (index >= 0) {
    		String name = layerListModel.get(index);
    		Layer layer = layerMap.get(name);
    		if (layer != null) {
    			viewMapLayer(layer, 2);
    		}
    	}
    }
    
    
    private boolean layerToTableOfContents(Layer layer, String layerName) {
    	if(!layerMap.containsKey(layerName)) {
    		layerMap.put(layerName, layer);
        	layerListModel.addElement(layerName);
        	return true;
    	}
    	else {
    		JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.nameexist"));
    		return false;
    	}
    }
    
    
    private void localOperation(String operationName) {
    	JFrame inputFrame = new JFrame(bundle.getString("local.title"));
    	inputFrame.setSize(400, 200);
    	inputFrame.setLocationRelativeTo(null);
    	inputFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    	JPanel inputPanel = new JPanel();
    	JLabel inputLayerLabel = new JLabel(bundle.getString("localsum.inputlayer"));
    	JTextField inputLayerField = new JTextField(System.getProperty("user.dir") + "/" , 20);
    	JLabel outputLayerNameLabel = new JLabel(bundle.getString("localsum.outputlayer"));
    	JTextField outputLayerNameField = new JTextField(operationName + "Layer.txt", 20);
    	inputPanel.add(inputLayerLabel);
    	inputPanel.add(inputLayerField);
    	inputPanel.add(outputLayerNameLabel);
    	inputPanel.add(outputLayerNameField);
    	JButton applyButton = new JButton(bundle.getString("button.apply"));
    	inputPanel.add(applyButton);
    	inputFrame.add(inputPanel);
    	inputFrame.setVisible(true);
    	applyButton.addActionListener(ev -> {
    		Layer inputLayer;
    		String outputLayerName = operationName + "Layer.txt";
    		try {
    			inputLayer = layerMap.get(new
    					File(inputLayerField.getText()).getName());
    			outputLayerName = outputLayerNameField.getText();
    			Layer outLayer = null;
    			try {
    				if (operationName == "localSum") {
    					outLayer = selectedLayer.localSum(inputLayer, outputLayerName);
    				}
    				else if (operationName == "localDiff") {
    					outLayer = selectedLayer.localDiff(inputLayer, outputLayerName);
    				}
    				else if (operationName == "localMultiply") {
    					outLayer = selectedLayer.localMultiply(inputLayer,outputLayerName);
    				}
    				else if (operationName == "localDivide") {
    					outLayer = selectedLayer.localDivide(inputLayer, outputLayerName);
    				}
    				int scale = 2;
    				if (outLayer != null) {
    					boolean layerAdded = layerToTableOfContents(outLayer,
    							outputLayerName);
    					if (layerAdded) {
    						viewMapLayer(outLayer, scale);
    						inputFrame.dispose();
    					}
    					
    				}
    				
    			} catch (Exception ex) {
    				JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.nolayer"));
    			}
    		} catch (NumberFormatException ex) {
    			JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.invalidnumber"));
    					return;
    		}
    	});
    }
    
    
    private void localOperationFlooding(String operationName) {
    	JFrame inputFrame = new JFrame(bundle.getString("localflood.title"));
    	inputFrame.setSize(400,200);
    	inputFrame.setLocationRelativeTo(null);
    	inputFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    	
    	JPanel inputPanel = new JPanel();
    	JLabel thresholdLabel = new JLabel(bundle.getString("localflood.threshold"));
    	JTextField thresholdField = new JTextField("", 5);
    	JLabel outputLayerNameLabel = new JLabel(bundle.getString("localflood.outputlayer"));
    	JTextField outputLayerNameField = new JTextField(operationName + "Layer.txt", 20);
    	
    	inputPanel.add(thresholdLabel);
    	inputPanel.add(thresholdField);
    	inputPanel.add(outputLayerNameLabel);
    	inputPanel.add(outputLayerNameField);
    	
    	JButton applyButton = new JButton(bundle.getString("button.apply"));
    	inputPanel.add(applyButton);
    	inputFrame.add(inputPanel);
    	inputFrame.setVisible(true);
    	
    	applyButton.addActionListener(ev -> {
    		double threshold = 0.0;
    		String outputLayerName = operationName + "Layer.txt";
    		try {
    			threshold = Double.parseDouble(thresholdField.getText());
    			outputLayerName = outputLayerNameField.getText();
    			try {
    				Layer outLayer = null;
    				if (operationName == "localFlooding") {
    					outLayer = selectedLayer.floodingHeight(threshold, outputLayerName);
    				}
    				int scale = 2;
    				boolean layerAdded = layerToTableOfContents(outLayer, outputLayerName);
    				if (layerAdded) {
    					viewMapLayer(outLayer, scale);
    				}
    				inputFrame.dispose();
    			} catch (Exception ex) {
    				JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.nolayer"));
    			}
    		} catch (NumberFormatException ex) {
    			JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.invalidnumber"));
    			return;
    		}
    	});
    }
    
    
    private void focalOperation(String operationName) {
    	JFrame inputFrame = new JFrame(bundle.getString("focal.title"));
    	inputFrame.setSize(400, 200);
    	inputFrame.setLocationRelativeTo(null);
    	inputFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    	JPanel inputPanel = new JPanel();
    	JLabel radiusLabel = new JLabel(bundle.getString("focal.radius"));
    	JTextField radiusField = new JTextField("", 5);
    	JLabel isSquaredLabel = new JLabel(bundle.getString("focal.square"));
    	JTextField isSquaredField = new JTextField("", 5);
    	if (operationName != "focalSlope") {
    		inputPanel.add(radiusLabel);
    		inputPanel.add(radiusField);
    		inputPanel.add(isSquaredLabel);
    		inputPanel.add(isSquaredField);
    	}
    	JLabel outputLayerNameLabel = new JLabel(bundle.getString("focal.outputlayer"));
    	JTextField outputLayerNameField = new JTextField(operationName + "Layer.txt", 20);
    	inputPanel.add(outputLayerNameLabel);
    	inputPanel.add(outputLayerNameField);
    	JButton applyButton = new JButton(bundle.getString("button.apply"));
    	inputPanel.add(applyButton);
    	inputFrame.add(inputPanel);
    	inputFrame.setVisible(true);
    	applyButton.addActionListener(ev -> {
    		int radius = 0;
    		boolean isSquare = false;
    		int isSquareValue;
    		String outputLayerName = operationName + "Layer.txt";
    		try {
    			if (operationName != "focalSlope") {
    				radius = Integer.parseInt(radiusField.getText());
    				isSquareValue = Integer.parseInt(isSquaredField.getText());
    				if (isSquareValue == 0 || isSquareValue == 1) {
    					isSquare = (isSquareValue == 1);
    				}
    				else {
    					JOptionPane.showMessageDialog(DamGIS.this,
    							bundle.getString("error.invalidnumber"));
    					return;
    				}
    			}
    			outputLayerName = outputLayerNameField.getText();
    			Layer outLayer = null;
    			try {
    				if (operationName == "focalVariety") {
    					outLayer = selectedLayer.focalVariety(radius, isSquare, outputLayerName);
    				}
    				else if (operationName == "focalMedian"){
    					outLayer = selectedLayer.focalMedian(radius, isSquare, outputLayerName);
    				}
    				else if (operationName == "focalSlope") {
    					outLayer = selectedLayer.focalSlope(outputLayerName);
    				}
    				int scale = 2;
    				if (outLayer != null) {
    					boolean layerAdded = layerToTableOfContents(outLayer, outputLayerName);
    					if (layerAdded) {
    						viewMapLayer(outLayer, scale);
    					}
    				}
    				inputFrame.dispose();
    			} catch (Exception ex) {
    				JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.nolayer"));
    			}
    		} catch (NumberFormatException ex) {
    			JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.invalidnumber"));
    					return;
    		}
    	});
    }
    
    
    private void zonalOperation(String operationName) {
    	JFrame inputFrame = new JFrame(bundle.getString("zonal.title"));
    	inputFrame.setSize(400,200);
    	inputFrame.setLocationRelativeTo(null);
    	inputFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    	
    	JPanel inputPanel = new JPanel();
    	JLabel zoneLayerLabel = new JLabel(bundle.getString("zonal.zonelayer"));
    	JTextField zoneLayerField = new JTextField(System.getProperty("user.dir") + "/" , 20);
    	JLabel outputLayerNameLabel = new JLabel(bundle.getString("zonal.outputlayer"));
    	JTextField outputLayerNameField = new JTextField(operationName + "Layer.txt", 20);
    	
    	inputPanel.add(zoneLayerLabel);
    	inputPanel.add(zoneLayerField);
    	inputPanel.add(outputLayerNameLabel);
    	inputPanel.add(outputLayerNameField);
    	
    	JButton applyButton = new JButton(bundle.getString("button.apply"));
    	inputPanel.add(applyButton);
    	inputFrame.add(inputPanel);
    	inputFrame.setVisible(true);
    	
    	applyButton.addActionListener(ev -> {
    		Layer zoneLayer;
    		String outputLayerName = operationName + "Layer.txt";
    		try {
    			zoneLayer = layerMap.get(new File(zoneLayerField.getText()).getName());
    			outputLayerName = outputLayerNameField.getText();
    			try {
    				Layer outLayer = null;
    				if (operationName == "zonalMinimum") {
    					outLayer = selectedLayer.zonalMinimum(zoneLayer, outputLayerName);
    				}
    				else if (operationName == "zonalMaximum"){
    					outLayer = selectedLayer.zonalMaximum(zoneLayer, outputLayerName);
    				}
    				int scale = 2;
    		    	boolean layerAdded = layerToTableOfContents(outLayer, outputLayerName);
    		    	if (layerAdded) {
    		    		viewMapLayer(outLayer, scale);
    		    	}
    		    	inputFrame.dispose();
    			} catch (Exception ex) {
    				JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.nolayer"));
    			}
    		} catch (NumberFormatException ex) {
    			JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("invalidnumber"));
    			return;
    		}
    	});
    }
    
    
    private void distanceOperation(String operationName) {
        JFrame inputFrame = new JFrame(bundle.getString("distance.title"));
        inputFrame.setSize(400, 200);
        inputFrame.setLocationRelativeTo(null);
        inputFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel inputPanel = new JPanel();
        JLabel outputLayerNameLabel = new JLabel(bundle.getString("distance.outputlayer"));
        JTextField outputLayerNameField = new JTextField(operationName + "Layer.txt", 20);

        inputPanel.add(outputLayerNameLabel);
        inputPanel.add(outputLayerNameField);

        JButton applyButton = new JButton(bundle.getString("button.apply"));
        inputPanel.add(applyButton);
        inputFrame.add(inputPanel);
        inputFrame.setVisible(true);

        applyButton.addActionListener(ev -> {
            String outputLayerName = outputLayerNameField.getText();
            try {
            	Layer outLayer = null;
            	if (operationName == "euclideanDistance") {
            		outLayer = selectedLayer.euclideanDistance(outputLayerName);
            	}
            	int scale = 2;
                boolean layerAdded = layerToTableOfContents(outLayer, outputLayerName);
                if (layerAdded) {
                    viewMapLayer(outLayer, scale);
                }
                inputFrame.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("error.nolayer"));
            }
        });
    }
    
    
    private void openFiles() {
    	JFileChooser fileChooser = new JFileChooser();
    	fileChooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
    	fileChooser.setMultiSelectionEnabled(true);

    	fileChooser.addChoosableFileFilter(new FileFilter() {
    		@Override
    		public boolean accept(File f) {
    			if (f.isDirectory()) {
    				return true;
    			}

    			String name = f.getName().toLowerCase();
    			return name.endsWith(".txt") || name.endsWith(".asc");
    		}

    		@Override
    		public String getDescription() {
    			return "ASCII (*.txt, *.asc)";
    		}
    	});

    	int result = fileChooser.showOpenDialog(DamGIS.this);
    	if (result == JFileChooser.APPROVE_OPTION) {

    		selectedFiles = fileChooser.getSelectedFiles();

    		for (File f : selectedFiles) {
    			System.out.println("Selected file: " + f.getAbsolutePath());
    			if (!layerMap.containsKey(f.getName())) {
    				selectedLayer = new Layer("layer", f.getAbsolutePath());
    				String layerName = f.getName().toLowerCase();
    				int scale = 2;
    				boolean layerAdded = layerToTableOfContents(selectedLayer, layerName);
    				if (layerAdded) {
    					viewMapLayer(selectedLayer, scale);
    				}
    			}
    			else {
    				JOptionPane.showMessageDialog(DamGIS.this, bundle.getString("layer.nameexist"));
    			}
    		}
    	}
    }
    
    
    private void updateGlobalFontScaling() {
        int base = Math.min(getWidth(), getHeight());
        int fontSize = Math.max(12, base / 60);

        Font newFont = new Font("SansSerif", Font.PLAIN, fontSize);

        // Update ALL UI defaults
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);

            if (value instanceof Font) {
                UIManager.put(key, newFont);
            }
        }

        // Update existing components
        SwingUtilities.updateComponentTreeUI(this);
    }
    
    
    private void openPdfFromResources(String resourcePath) {
    	try {
    		InputStream in = getClass().getResourceAsStream(resourcePath);
    		if (in == null) {
    			System.err.println("Resource not found: " + resourcePath);
    			return;
    		}
    		// Create a temporary PDF file
    		File tempFile = File.createTempFile("help-", ".pdf");
    		tempFile.deleteOnExit();
    		// Copy resource stream into the temp file
    		Files.copy(in, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    		// Open it with the system PDF viewer
    		Desktop.getDesktop().open(tempFile);
    	} catch (Exception ex) {
    		ex.printStackTrace();
    	}
    }
    

    private void saveCurrentMap(String format) {
    	if (mapPanel == null) {
    		System.out.println("Nothing to save.");
    	}
    	
    	JFileChooser fileChooser = new JFileChooser();
    	fileChooser.setCurrentDirectory(new File(System.getProperty("user.dir")));
    	fileChooser.setDialogTitle("Save As...");
    	fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("PNG (*.png)", "png"));
    	fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("JPEG (*.jpg, *.jpeg)", "jpg", "jpeg"));
    	fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("ASCII (*.asc)", "asc"));
    	fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("TXT (*.txt)", "txt"));
    	
    	int result = fileChooser.showSaveDialog(this);
    	if (result != JFileChooser.APPROVE_OPTION) {
    		return;
    	}
    	
    	File file = fileChooser.getSelectedFile();
    	FileNameExtensionFilter ff = (FileNameExtensionFilter) fileChooser.getFileFilter();
    	String ext = ff.getExtensions()[0];
    	
    	if (!file.getName().toLowerCase().endsWith("." + ext)) {
    		file = new File(file.getParentFile(), file.getName() + "." + ext);
    	}
    	
    	try {
    		if (ext.equals("png") || ext.equals("jpg") || ext.equals("jpeg")) {
    			ImageIO.write(mapPanel.getImage(), ext, file);
    		}
    		else if (ext.equals("asc") || ext.equals("txt")) {
    			Layer current = selectedLayer;
    			if (current != null) {
    				current.save(file.getAbsolutePath());
    			}
    		}
    		
    		System.out.println("Saved as: " + file.getAbsolutePath());
    	}
    	catch (Exception ex) {
    		ex.printStackTrace();
    	}
    }
}


