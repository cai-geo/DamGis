package ag2411;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.BufferedReader;
import java.util.Random;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;


public class Layer {
    // Attributes
    public String name;                        // name of this layer
    public int nRows;                          // number of rows
    public int nCols;                          // number of columns
    public double[] origin = new double[2];    // x, y-coordinates of lower-left corner
    public double resolution;                  // cell size
    public double[] values;                    // 1D array for raster data
    public double nullValue;                   // value designated "No data"
    
    // Constructor to instanstiate an object of Layer class
    public Layer(String layerName, String fileName) {
        this.name = layerName;
        try {
            // Read input file
            File rFile = new File(fileName);
            FileReader fReader = new FileReader(rFile);
            BufferedReader bReader = new BufferedReader(fReader);

            // Read each line of strings from file
            String text;
            text = bReader.readLine(); // ncols
            this.nCols = Integer.parseInt(text.split("\\s+")[1]);

            text = bReader.readLine(); // nrows
            this.nRows = Integer.parseInt(text.split("\\s+")[1]);

            text = bReader.readLine(); // xllcorner
            this.origin[0] = Double.parseDouble(text.split("\\s+")[1]);

            text = bReader.readLine(); // yllcorner
            this.origin[1] = Double.parseDouble(text.split("\\s+")[1]);

            text = bReader.readLine(); // cellsize
            this.resolution = Double.parseDouble(text.split("\\s+")[1]);

            text = bReader.readLine(); // nodata value
            this.nullValue = Double.parseDouble(text.split("\\s+")[1]);

            // Initialise data array
            this.values = new double[nRows * nCols];

            // Read remaining lines with rows of raster data
            int row = 0;
            while ((text = bReader.readLine()) != null && row < nRows) {
            	text = text.trim(); // Removes spaces or tabs at the start and end of the string
                if (text.isEmpty()) continue;

                String[] parts = text.split("\\s+");
                if (parts.length < nCols) {
                    throw new IOException("Row " + row + " has fewer than nCols values.");
                }

                for (int col = 0; col < nCols; col++) {
                    double v = Double.parseDouble(parts[col]);
                    if (v == this.nullValue) v = Double.NaN;
                    this.values[row * nCols + col] = v;
                }
                row++;
            }

            // Close file reader
            bReader.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Constructor to create an empty layer to store output map algebra operation
    public Layer(String outLayerName, int nRows, int nCols, double[] origin, double resolution, double nullValue) {
        // construct a new layer by assigning a value to each of its attributes
        this.name = outLayerName; // on the left hand side are the attributes of
        this.nRows = nRows; // the new layer;
        this.nCols = nCols; // on the right hand side are the parameters.
        this.origin[0] = origin[0];
        this.origin[1] = origin[1];
        this.resolution = resolution;
        this.nullValue = nullValue;
        // Initialise data array
        this.values = new double[nRows * nCols];
    }

    // Method to print to console
    public void print() {
        System.out.println("ncols               " + nCols);
        System.out.println("nrows               " + nRows);
        System.out.println("xllcorner           " + origin[0]);
        System.out.println("yllcorner           " + origin[1]);
        System.out.println("cellsize            " + resolution);
        System.out.println("NODATA_value        " + nullValue);
        for (int i = 0; i < nRows; i++) {
            for (int j = 0; j < nCols; j++) {
            	double v = values[i * nCols + j];
                if (Double.isNaN(v)) {
                    v = nullValue;
                }
                System.out.print(v + " ");
            }
            System.out.println();
        }
    }
    
    // Method to write to new file
    public void save(String outputFileName) {
        try {
            File file = new File(outputFileName);
            FileWriter fWriter = new FileWriter(file);
            fWriter.write("ncols            " + nCols + "\n");
            fWriter.write("nrows            " + nRows + "\n");
            fWriter.write("xllcorner        " + origin[0] + "\n");
            fWriter.write("yllcorner        " + origin[1] + "\n");
            fWriter.write("cellsize         " + resolution + "\n");
            fWriter.write("NODATA_value     " + nullValue + "\n");

            for (int i = 0; i < nRows; i++) {
                for (int j = 0; j < nCols; j++) {
                	double v = values[i * nCols + j];
                    if (Double.isNaN(v)) {
                        fWriter.write(nullValue + " ");
                    } else {
                        fWriter.write(v + " ");
                    }
                }
                fWriter.write(("\n"));
            }
            // Close file writer
            fWriter.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Buffered image method to create a 24-bit RGB image in greyscale
    public BufferedImage toImage() {
        // This object represents a 24-bit RBG image with a width of ncols & a height of nrows
        BufferedImage image = new BufferedImage(this.nCols, this.nRows, BufferedImage.TYPE_INT_RGB);
        // The above image is empty. Access its raster by the following object.
        WritableRaster raster = image.getRaster();

        // Initialise min and max values
        double max, min;
        max = Double.NEGATIVE_INFINITY;
        min = Double.POSITIVE_INFINITY;

        // Loop through raster to find max and min
        for(int i=0; i<(nRows*nCols); i++){
    		if (!Double.isNaN(values[i])) {
    			double value = values[i];
    			if (value < min) {
    				min = value;
    			}
    			if (value > max){
    				max = value;
    			}
    		}
    	}
        
        // Initialise colour array
        int[] color = {0, 0, 0};
        Color noData = Color.BLUE;
        int[] noData_int = new int[] {noData.getRed(), noData.getGreen(), noData.getBlue()};

        // Assign linear function result for each cell
        // Linear function to convert cell value to greyscale intensity:
        // y = 255 - 255*(x - min)/(max-min)
        for (int i=0; i<(nRows*nCols); i++){
    	    int x = i % nCols; // column
    	    int y = i / nCols; // row
    	    if (Double.isNaN(values[i])) {    // Assign pixel with light grey if no data
    			raster.setPixel(x,y, noData_int);
                continue;
            }

            double result = 255 - 255 * (values[i] - min) / (max - min);
            int grey = (int) Math.round(result);
            color[0] = grey; // Red
            color[1] = grey; // Green
            color[2] = grey; // Blue
            raster.setPixel(x, y, color);
            }
        return image;
    }

    // Buffered image method to create a 24-bit image with random RGB colours
    // input array: values of interest i.e. only water or only urban areas
    public BufferedImage toImage(double[] input) {
        // This object represents a 24-bit RBG image with a width of ncols & a height of nrows
        BufferedImage image = new BufferedImage(this.nCols, this.nRows, BufferedImage.TYPE_INT_RGB);
        // The above image is empty. Access its raster by the following object.
        WritableRaster raster = image.getRaster();

        // Find input array (value of interests) length
        int len = input.length;
        // Intialise array to assign colours
        int[][] colors = new int[len][3];

        // Create random object for assigning random RGB colour
        Random rand = new Random();
        // For each value in input array, set one RGB colour
        for (int i = 0; i < len; i++) {
            int rgb1 = rand.nextInt(256);
            int rgb2 = rand.nextInt(256);
            int rgb3 = rand.nextInt(256);

            int[] color = {rgb1, rgb2, rgb3};
            colors[i] = color;
        }

        // Create blue color array for no data
        Color noData = Color.BLUE;
        int[] noData_int = new int[] {noData.getRed(), noData.getGreen(), noData.getBlue()};


        // Assign linear function result for each cell
        for (int i=0; i<(nRows*nCols); i++){
    	    int x = i % nCols; // column
    	    int y = i / nCols; // row
    	    if (Double.isNaN(values[i])) {    // Assign pixel with light grey if no data
    			raster.setPixel(x,y, noData_int);
                continue;
            }

            // Assign only random colours to values of interst, all other to white
            for (int k = 0; k < input.length; k++) {
                 if (values[i] == input[k]) {
                     raster.setPixel(x,y,colors[k]);
                     break;
                    }
                 else{
                        raster.setPixel(x, y, new int[]{255, 255, 255});
                }

            }
        }
        return image;
    }

    public double[] getMinMax() {
	    double max = Double.NEGATIVE_INFINITY;
	    double min = Double.POSITIVE_INFINITY;
    	for(int i=0; i<(nRows*nCols); i++){
    		if (!Double.isNaN(values[i])) {
    			double value = values[i];
    			if (value < min) {
    				min = value;
    			}
    			if (value > max){
    				max = value;
    			}
    		}
    	}
	    return new double[]{min, max};
	}
    
    public double[] getUniqueValues() {
    	return Arrays.stream(values).filter(v -> !Double.isNaN(v)).toArray();
    }
    
    // Method for localSum operation - NAN values are handled correctly even without specifying 
    public Layer localSum(Layer inLayer, String outLayerName){
        // Create an empty output layer to store data in
        Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
        int totalCells = nRows * nCols;
        
        // Compute sum of corresponding cells between two layers
        for(int i = 0; i < totalCells; i++){
            double sumValue = inLayer.values[i];
            double value = this.values[i];

            // If either one of the layers has no data, then output layer should also have no data
            if (sumValue == inLayer.nullValue || value == this.nullValue) {
                outLayer.values[i] = outLayer.nullValue;
                continue;
            } 

            // Update output layer of the sum of the two layers for each cell
            outLayer.values[i] = values[i] + inLayer.values[i];
        }
        return outLayer;
    }
    
    // Method for localDifference
    public Layer localDiff(Layer inLayer, String outLayerName){
    	// Create an empty output layer to store data in
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	int totalCells = nRows * nCols;
    	// Compute sum of corresponding cells between two layers
    	for(int i = 0; i < totalCells; i++){
    		double diffValue = inLayer.values[i];
    		double value = this.values[i];
    		// If either one of the layers has no data, then output layer should also have no data
    		if (diffValue == inLayer.nullValue || value == this.nullValue) {
    			outLayer.values[i] = outLayer.nullValue;
    			continue;
    		}
    		// Update output layer of the sum of the two layers for each cell
    		outLayer.values[i] = values[i] - inLayer.values[i];
    	}
    	return outLayer;
    }
    
    public Layer localMultiply(Layer inLayer, String outLayerName){
    	// Create an empty output layer to store data in
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	int totalCells = nRows * nCols;
    	// Compute sum of corresponding cells between two layers
    	for(int i = 0; i < totalCells; i++){
    		double diffValue = inLayer.values[i];
    		double value = this.values[i];
    		// If either one of the layers has no data, then output layer should also have no data
    		if (diffValue == inLayer.nullValue || value == this.nullValue) {
    			outLayer.values[i] = outLayer.nullValue;
    			continue;
    		}
    		// Update output layer of the sum of the two layers for each cell
    		outLayer.values[i] = values[i] * inLayer.values[i];
    	}
    	return outLayer;
    }
    
    public Layer localDivide(Layer inLayer, String outLayerName){
    	// Create an empty output layer to store data in
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	int totalCells = nRows * nCols;
    	// Compute sum of corresponding cells between two layers
    	for(int i = 0; i < totalCells; i++){
    		double diffValue = inLayer.values[i];
    		double value = this.values[i];
    		// If either one of the layers has no data, then output layer should also have no data
    		if (diffValue == inLayer.nullValue || value == this.nullValue) {
    			outLayer.values[i] = outLayer.nullValue;
    			continue;
    		}
    		// Update output layer of the sum of the two layers for each cell if trying to divide by zero ouput is nullValue
    		if (inLayer.values[i] == 0) {
    			outLayer.values[i] = outLayer.nullValue;
    		}
    		else {
    			outLayer.values[i] = values[i] / inLayer.values[i];
    		}
    	}
    	return outLayer;
    }

    // FloodingHeight - NAN values are handled correctly even without specifying
    public Layer floodingHeight(double waterHeight, String outLayerName){
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	// get minimum height
    	double min = Double.MAX_VALUE;
    	for(int i = 0; i < (nRows*nCols); i++){
    		if (!Double.isNaN(values[i])) {
    			double value = values[i];
    			if (value < min) {
    				min = value;
    			}
    		}
    	}
    	double height = min + waterHeight;
    	for(int i = 0; i < (nRows*nCols); i++){
    		if (Double.isNaN(values[i])) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		if (values[i] <= height) {
    			outLayer.values[i] = 1;
    		}
    		else {
    			outLayer.values[i] = 0;
    		}
    	}
    	return outLayer;
    }
    
    // focal Variety
    public Layer focalVariety(int radius, boolean isSquare, String outLayerName) { 
 	   Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue); 
 	   for(int i=0; i<(nRows*nCols); i++){ 
 		   
 		   if (Double.isNaN(values[i])) {
 			   outLayer.values[i] = Double.NaN;
 			   continue;
 			   }
 		   
 		   Set<Double> setUniqueValues = new HashSet<>();
 		   int[] neighbors = neighborhood(i, radius, isSquare);
 		   
 		   for(int j : neighbors){ 			   
 			   double v = values[j];
 			   
 			   if (!Double.isNaN(v)) {
 				   setUniqueValues.add(v);
 			   }   
 		   }
 			int variety = setUniqueValues.size();
 			outLayer.values[i] = variety;	
    		} 	   
 	    return outLayer;
    }
    
    public Layer focalMedian(int radius, boolean isSquare, String outLayerName) {
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	for(int i = 0; i < (nRows*nCols); i++){
    		if (Double.isNaN(values[i])) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		int[] neighbors = neighborhood(i, radius, isSquare);
    		ArrayList<Double> listValues = new ArrayList<>();
    		for(int j : neighbors){
    			double v = values[j];
    			if (!Double.isNaN(v)) {
    				listValues.add(v);
    			}
    		}
    		if (listValues.isEmpty()) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		Collections.sort(listValues);
    		int n = listValues.size();
    		double median;
    		if (n % 2 == 1) {
    			median = listValues.get(n/2);
    		} else {
    			median = (listValues.get(n/2-1) +
    					listValues.get(n/2))/2;
    		}
    		outLayer.values[i] = median;
    	}
    	return outLayer;
    }
    
    // focal Slope
    public Layer focalSlope(String outLayerName) {
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	for(int i = 0; i < (nRows * nCols); i++){
    		if (Double.isNaN(values[i])) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		int[] neighborIndices = neighborhood(i, 1, true);
    		if (neighborIndices.length != 9) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		double A = values[neighborIndices[0]];
    		double B = values[neighborIndices[1]];
    		double C = values[neighborIndices[2]];
    		double D = values[neighborIndices[3]];
    		double F = values[neighborIndices[5]];
    		double G = values[neighborIndices[6]];
    		double H = values[neighborIndices[7]];
    		double I = values[neighborIndices[8]];
    		if (Double.isNaN(A) || Double.isNaN(B) || Double.isNaN(C) ||
    				Double.isNaN(D) || Double.isNaN(F) || Double.isNaN(G) ||
    				Double.isNaN(H) || Double.isNaN(I)) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		double dZ_dX = ((C + (2.0 * F) + I) - (A + (2.0 * D) + G)) / (8.0 *
    				resolution);
    		double dZ_dY = ((G + (2.0 * H) + I) - (A + (2.0 * B) + C)) / (8.0 *
    				resolution);
    		double slopeRatio = Math.sqrt((dZ_dX * dZ_dX) + (dZ_dY * dZ_dY));
    		outLayer.values[i] = Math.toDegrees(Math.atan(slopeRatio));
    	}
    	return outLayer;
    }
    
    // Euclidean Distance to Water
    public Layer euclideanDistance(String outLayerName) { 
        
        Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);

        // First collect all water cell indices
        List<Integer> waterCells = new ArrayList<>();
        for (int i = 0; i < nRows * nCols; i++) {
            if (!Double.isNaN(values[i]) && values[i] > 0.0) {  // assuming water > 0
                waterCells.add(i);
            }
        }

        for (int i = 0; i < (nRows * nCols); i++) {

            // If this cell is NoData, leave it NoData
            if (Double.isNaN(values[i])) {
                outLayer.values[i] = Double.NaN;
                continue;
            }

            // Compute row/column of current cell
            int row = i / nCols;
            int col = i % nCols;

            double minDist = Double.MAX_VALUE;

            // loop through all water cells
            for (int w : waterCells) {
                int wRow = w / nCols;
                int wCol = w % nCols;

                double dx = (col - wCol) * resolution;
                double dy = (row - wRow) * resolution;

                double dist = Math.sqrt(dx * dx + dy * dy);

                if (dist < minDist) {
                    minDist = dist;
                }
            }

            outLayer.values[i] = minDist;
        }

        return outLayer;
    }


    public Layer zonalMinimum(Layer zoneLayer, String outLayerName) { 
 	   Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
 	   
 	   // Create a HashMap 
 	   HashMap<Double, Double> hashmap = new HashMap<Double, Double>();
 	   
 	   //loop over every pixel in the image to get the minimum in each zone
 	   for(int i=0; i<(nRows*nCols); i++){ 
 		   //get the values from zone and value layer
 		   double zone = zoneLayer.values[i];
 		   double value = values[i];
 		   //zone and value NaN values do not get used in getting the minimum
 		   if (Double.isNaN(zone)) {
 			   continue;
 		   }
 		   if (Double.isNaN(value)) {
 			   continue;
 		   }
 		   // if the zone key is not already in the hashmap: add it
 		   double doubleZone = (double) zone;
 		   if (!hashmap.containsKey(doubleZone)) {
 			   hashmap.put(doubleZone, values[i]);
 		   }

 		   // zone exists already --> compare values, add lowest one
 		   else {
 			   double currentMin = hashmap.get(doubleZone);
 			   if (value < currentMin) {
 				   hashmap.put(doubleZone, value);
 			   }
 					   
 		   }
 	   }
 	   for (int i=0; i<(nRows*nCols); i++){
 		   double zone = zoneLayer.values[i];
 		   //if value of zone is NaN - NaN for output value
 		   if (Double.isNaN(zone)) {
 			   outLayer.values[i] = Double.NaN;
 			   continue;
 		   }
 		   double doubleZone = (double) zone;
 		   //if value of input pixel is NaN - NaN for output value
 		   if (!hashmap.containsKey(doubleZone)) {
 			   outLayer.values[i] = Double.NaN;
 		   }
 		   else {
 			   double minValue = hashmap.get(doubleZone);
 			   outLayer.values[i] = minValue;
 		   }
 	   }
 	   return outLayer;
    } 
    
    public Layer zonalMaximum(Layer zoneLayer, String outLayerName) {
    	Layer outLayer = new Layer(outLayerName, nRows, nCols, origin, resolution, nullValue);
    	// Create a HashMap
    	HashMap<Double, Double> hashmap = new HashMap<Double, Double>();
    	//loop over every pixel in the image to get the minimum in each zone
    	for(int i = 0; i < (nRows*nCols); i++){
    		//get the values from zone and value layer
    		double zone = zoneLayer.values[i];
    		double value = values[i];
    		//zone and value NaN values do not get used in getting the minimum
    		if (Double.isNaN(zone)) {
    			continue;
    		}
    		if (Double.isNaN(value)) {
    			continue;
    		}
    		// if the zone key is not already in the hashmap: add it
    		double doubleZone = (double) zone;
    		if (!hashmap.containsKey(doubleZone)) {
    			hashmap.put(doubleZone, values[i]);
    		}
    		// zone exists already --> compare values, add lowest one
    		else {
    			double currentMax = hashmap.get(doubleZone);
    			if (value > currentMax) {
    				hashmap.put(doubleZone, value);
    			}
    		}
    	}
    	for (int i = 0; i < (nRows*nCols); i++){
    		double zone = zoneLayer.values[i];
    		//if value of zone is NaN - NaN for output value
    		if (Double.isNaN(zone)) {
    			outLayer.values[i] = Double.NaN;
    			continue;
    		}
    		double doubleZone = (double) zone;
    		//if value of input pixel is NaN - NaN for output value
    		if (!hashmap.containsKey(doubleZone)) {
    			outLayer.values[i] = Double.NaN;
    		}
    		else {
    			double maxValue = hashmap.get(doubleZone);
    			outLayer.values[i] = maxValue;
    		}
    	}
    	return outLayer;
    }

    private int[] neighborhood(int i, int r, boolean isSquare){
        // Create array list object
        ArrayList<Integer> list = new ArrayList<Integer>();
        // Define center cell of neighbourhood grid
        int centerRow = i / nCols;
        int centerCol = i % nCols;
        
        // Loop through neighbourhood 
        for (int row = centerRow - r; row <= centerRow + r; row++) {
            for (int col = centerCol - r; col <= centerCol + r; col++) {
                // Skip over rows and columns outside of neighbourhood 
                if (row < 0 || col < 0) {
                    continue;
                }
                if (row >= nRows || col >= nCols) {
                    continue;
                }

                // If neighbourhood is a circle calculate distance
                if (!isSquare) {
                    int distRow = row - centerRow;
                    int distCol = col - centerCol;
                    if (distRow * distRow + distCol * distCol > r * r) {
                        continue;
                    }
                }

                // Update list with indices of the cells that belong to the neighbourhood
                list.add(row * nCols + col);
            }
        }
        
        // Convert list to an array
        int[] intArray = new int[list.size()];
        int counter = 0;
        for (Integer obj: list) {
            intArray[counter] = obj.intValue();
            counter++;
        }

        // Return array of integers
        return intArray;
    }
}
