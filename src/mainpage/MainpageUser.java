package mainpage;

import shared.*;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Point2D;
import java.io.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.HttpURLConnection;
import java.net.URL;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatClientProperties;

public class MainpageUser extends JFrame{
    // Instance Variables
    private JXMapViewer mapViewer;
    private User currentUser;
    private Ride currentRide;
    private Location pickupLocation;
    private Location dropoffLocation;
    private List<Driver> drivers;
    private static final String LOCATIONS_FILE = "src/data/locations.csv";
    private List<GeoPosition> routePoints = new ArrayList<>();
    private static final String ROUTES_FILE = "src/data/routes.csv";
    private GeoPosition driverPosition = null;
    private Image driverIcon = null;
    private double driverAngle = 0.0;
    private Timer activeTripTimer = null;
    private Timer vehicleMoveTimer = null;

    // Jframe Variables
    private JPanel pnlMain;
    private JLabel lblRequestARide;
    private JPanel pnlRequestARide;
    private JLabel lblPickUpLoc;
    private JTextField tfPickUpLoc;
    private JTextField tfDropOffLoc;
    private JLabel lblDropOffLoc;
    private JLabel lblVehicle;
    private JToggleButton rbtnCar;
    private JRadioButton rbtnMotorcycle;
    private JLabel lblEstDistance;
    private JLabel lblEstFare;
    private JButton btnBook;
    private JPanel pnlRide;
    private JLabel lblActiveRideStatus;
    private JPanel pnlDistFare;
    private JLabel lblPayment;
    private JRadioButton rbtnCash;
    private JRadioButton rbtnCard;
    private JRadioButton rbtnEwallet;
    private JPanel pnlMap;
    private JSeparator underline2;
    private JSeparator underline1;
    private JPanel pnlVehicles;
    private JPanel pnlPickUpLocation;
    private JPanel pnlDropOffLocation;
    private JPanel pnlPaymentMethod;
    private JLabel lblEstDistanceVal;
    private JLabel lblEstFareVal;
    private JButton btnCancelRide;
    private JPanel pnlMotorcycle;
    private JPanel pnlCar;
    private JPanel pnlPaymentMethodBG;
    private JLabel lblBigText;
    private JLabel lblSmallText;
    private JPanel pnlText;
    private JPanel pnlStatus;
    private JLabel lblStatus;
    private JLabel lblLogo;
    private JPanel pnlUser;
    private JLabel lblUserName;
    private JButton btnBecomeDriver;

    public MainpageUser() throws InvalidLocationException{
        this(new User("admin", "admin@example.com", "09123456789"));
    }

    public MainpageUser(User user) throws InvalidLocationException{
        // Hides the cancel ride button and disable functionality
        btnCancelRide.setVisible(false);
        btnCancelRide.disable();

        // Hard coding the images, the form doesn't register them :(
        URL appIconUrl = getClass().getClassLoader().getResource("resources/logo.png");
        setIconImage(new ImageIcon(appIconUrl).getImage());
        URL logoUrl = MainpageUser.class.getClassLoader().getResource("resources/logo.png");
        lblLogo.setIcon(new ImageIcon(new ImageIcon(logoUrl).getImage().getScaledInstance(80, 55, Image.SCALE_SMOOTH)));
        URL userUrl = MainpageUser.class.getClassLoader().getResource("resources/user.png");
        lblUserName.setIcon(new ImageIcon(new ImageIcon(userUrl).getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH)));

        // Make panels, text fields, and buttons round. Woah roundness!!
        pnlRequestARide.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlRound");
        pnlRide.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlRound");
        pnlMap.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlMap");
        pnlStatus.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlStatus");
        pnlDistFare.putClientProperty("FlatLaf.style", "arc: 17");
        pnlCar.putClientProperty("FlatLaf.style", "arc: 17");
        pnlMotorcycle.putClientProperty("FlatLaf.style", "arc: 17");
        pnlPaymentMethodBG.putClientProperty("FlatLaf.style", "arc: 17");
        btnBook.putClientProperty("FlatLaf.style", "arc: 17; font: bold 16 'Inter'");
        btnCancelRide.putClientProperty("FlatLaf.style", "arc: 17; font: bold 16 'Inter'");
        btnBecomeDriver.putClientProperty("FlatLaf.style", "arc: 17; font: bold 16 'Inter'");
        tfDropOffLoc.putClientProperty("FlatLaf.style", "arc: 17");
        tfPickUpLoc.putClientProperty("FlatLaf.style", "arc: 17");

        // Changes cursor to hand pointy thingy
        btnBook.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCancelRide.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBecomeDriver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rbtnCar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rbtnMotorcycle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rbtnCash.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rbtnCard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rbtnEwallet.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Placeholder text for textfields
        tfPickUpLoc.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter pickup location");
        tfDropOffLoc.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter dropoff location");

        ensureDefaultLocations();
        setContentPane(pnlMain);
        setTitle("Spitztour - User's View");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);

        //----------------Start of the Code----------------//
        currentUser = user;
        lblUserName.setText(currentUser.getName());

        drivers = new ArrayList<>();
        drivers.add(new Driver("Speedy Gonzales", "speedingyourgonzales@gmail.com", "09123456789", "Motorcycle", "RUN-5555"));
        drivers.add(new Driver("Waluigi", "waluignumbaone@gmail.com", "09123456789", "Car", "WAH-7777"));

        // Button Functionalities
        btnBook.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                handleBookRide();
            }
        });
        btnCancelRide.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                if(currentRide != null){
                    int choice = JOptionPane.showConfirmDialog(
                            MainpageUser.this,
                            "Are you sure you want to cancel your currrent ride?",
                            "Cancel Ride",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if(choice == JOptionPane.NO_OPTION){
                        return;
                    }
                }
                if(currentRide != null && currentRide.getDriver() != null){
                    currentRide.getDriver().setAvailable(true);
                    currentRide.getDriver().setActiveRide(null);
                }
                resetUI();
            }
        });
        btnBecomeDriver.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                if(currentRide != null){
                   JOptionPane.showMessageDialog(
                           MainpageUser.this,
                           "Please finish or cancel your active ride before switching to driver mode",
                           "Active Ride in Progress",
                           JOptionPane.WARNING_MESSAGE
                   );
                   return;
               }

               String[] options = {"Car", "Motorcycle"};
               int choice = JOptionPane.showOptionDialog(
                        MainpageUser.this,
                        "Select the vehicle you will be driving:",
                        "Become a Driver",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]
               );
               if(choice == JOptionPane.CLOSED_OPTION){
                   return;
               }
               String vehicle = options[choice];

               String plateFormat = (vehicle.equals("Car") ? "^[A-Z]{3}-\\d{4}$" : "^([A-Z]\\d{3}[A-Z]{2}|[A-Z]{2}-\\d{4}|\\d{3}-[A-Z]{3}|\\d{4}-[A-Z]{2})$");
               String plateExample = (vehicle.equals("Car") ? "CAP-2565" : "A123BC or AB-1234");
               while(true){
                   String plateNum = JOptionPane.showInputDialog(
                           MainpageUser.this,
                           "Enter your " + vehicle + " place number (e.g. " + plateExample + "):",
                           "Plate Number",
                           JOptionPane.QUESTION_MESSAGE
                   );
                   if(plateNum == null){
                       return;
                   }
                   plateNum = plateNum.trim().toUpperCase();
                   if(!plateNum.matches(plateFormat)){
                       JOptionPane.showMessageDialog(
                               MainpageUser.this,
                               "Invalid plate number format.",
                               "Invalid Plate Number",
                               JOptionPane.ERROR_MESSAGE
                       );
                       continue;
                   }
                   try{
                       Driver driver = new Driver(currentUser.getName(), currentUser.getEmail(), currentUser.getContactNum(), vehicle, plateNum);
                       resetUI();
                       new MainpageDriver(driver);
                       dispose();
                       return;
                   }
                   catch(Exception ex){
                       JOptionPane.showMessageDialog(
                               MainpageUser.this,
                               "Could not register as driver: " + ex.getMessage(),
                               "Error",
                               JOptionPane.ERROR_MESSAGE
                       );
                   }
               }
            }
        });
    }

    //----------------Methods----------------//

    // Checks and makes sure locations.csv and routes.csv exists
    private void ensureFilesExist(){
        File file1 = new File(LOCATIONS_FILE);
        File file2 = new File(ROUTES_FILE);
        if(file1.getParentFile() != null && file2.getParentFile() != null){
            file1.getParentFile().mkdirs();
            file2.getParentFile().mkdirs();
        }
    }

    // Checks and makes sure locations.csv exists, then adds in locations for offline use
    private void ensureDefaultLocations(){
        File file = new File(LOCATIONS_FILE);
        ensureFilesExist();

        if(!file.exists()){
            try(BufferedWriter writer = new BufferedWriter(new FileWriter(file))){
                writer.write("cit-u,10.29578,123.88044");
                writer.newLine();
                writer.write("ayala,10.31778,123.90500");
                writer.newLine();
                writer.write("it park,10.3304,123.9074");
                writer.newLine();
                writer.write("sm seaside,10.280389,123.881833");
                writer.newLine();
                writer.write("sm city,10.3111,123.9181");
                writer.newLine();
            }
            catch(IOException e){
                e.printStackTrace();
            }
        }
    }

    // Where the magic happens
    public void handleBookRide(){
        String pickup = tfPickUpLoc.getText().trim();
        String dropoff = tfDropOffLoc.getText().trim();

        if(pickup.isEmpty() || dropoff.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please enter valid pickup and dropoff locations");
            return;
        }

        boolean isCar = rbtnCar.isSelected();
        btnBook.setText("LOCATING...");
        lblActiveRideStatus.setText("Active Ride Status: Searching for a driver...");

        setBookingInputsEnabled(false);
        btnBook.setEnabled(false);
        btnCancelRide.setVisible(false);
        btnCancelRide.disable();

        // DO NOT TOUCH, this stops the window from freezing when searching on OpenStreetMap
        SwingWorker<Location[], Exception> worker = new SwingWorker<Location[], Exception>(){
            @Override
            protected Location[] doInBackground() throws Exception{
                Location p;
                try{
                    p = searchLocation(pickup);
                }
                catch(InvalidLocationException e){
                    throw new InvalidLocationException("Pickup location, " + pickup + ", is invalid.");
                }

                Location d;
                try{
                    d = searchLocation(dropoff);
                }
                catch(InvalidLocationException e){
                    throw new InvalidLocationException("Dropoff location, " + dropoff + ", is invalid.");
                }

                routePoints = getRoadRoute(p, d);
                return new Location[]{p, d};
            }

            @Override
            protected void done(){
                btnBook.setText("BOOK");
                try{
                    Location[] results = get();
                    pickupLocation = results[0];
                    dropoffLocation = results[1];

                    currentRide = currentUser.bookRide(pickupLocation, dropoffLocation, isCar);

                    double roadDistanceKm = calculateRouteDistanceKm(routePoints);
                    if(roadDistanceKm > 0){
                        currentRide.setDistanceKm(roadDistanceKm);
                    }

                    lblEstDistanceVal.setText(String.format("%.2f km", currentRide.getDistanceKm()));
                    lblEstFareVal.setText(String.format("Php %.2f", currentRide.getFareAmount()));

                    btnCancelRide.setVisible(true);
                    btnCancelRide.setEnabled(true);

                    GeoPosition p1Geo = new GeoPosition(pickupLocation.getLatitude(), pickupLocation.getLongitude());
                    GeoPosition p2Geo = new GeoPosition(dropoffLocation.getLatitude(), dropoffLocation.getLongitude());

                    if(mapViewer == null){
                        initMap();
                        pnlText.setVisible(false);
                        pnlStatus.setVisible(false);
                    }

                    if(routePoints != null && !routePoints.isEmpty()){
                        mapViewer.zoomToBestFit(new HashSet<>(routePoints), 0.7);
                    }
                    mapViewer.repaint();

                    JOptionPane.showMessageDialog(
                            MainpageUser.this,
                            "<html><b>Ride Booked!\n\n" +
                            "Distance: " + String.format("%.2f km", currentRide.getDistanceKm()) + "\n" +
                            "Estimated Fare: " + String.format("Php %.2f", currentRide.getFareAmount()) + "\n" +
                            "Status: " + currentRide.getStatus(),
                            "Book Ride",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    simulateDriverAccept(isCar ? "Car" : "Motorcycle");
                }
                catch(Exception e){
                    currentRide = null;
                    btnCancelRide.setVisible(false);
                    btnCancelRide.disable();
                    btnBook.setEnabled(true);
                    setBookingInputsEnabled(true);
                    e.printStackTrace();

                    Throwable cause = (e.getCause() != null ? e.getCause() : e);
                    JOptionPane.showMessageDialog(
                            MainpageUser.this,
                            "Booking failed: " + cause.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };
        worker.execute();
    }

    // Driver accepts after 10 seconds (FOR TESTING PURPOSES)
    private void simulateDriverAccept(String vehicle){
        Timer timer = new Timer(10000, e -> {
            if(currentRide == null || !currentRide.getStatus().equals("Pending")){
                return;
            }

            for(Driver d : drivers){
                if(d.isAvailable() && d.getVehicleType().equalsIgnoreCase(vehicle)){
                    d.acceptRide(currentRide);
                    currentRide.setStatus("Accepted");
                    lblActiveRideStatus.setText("Active Ride Status: " + currentRide.getStatus() + " — " + d.getName() + " (" + d.getPlateNumber() + ")");

                    // Pop-up saying that a Driver Accepted
                    JOptionPane.showMessageDialog(
                            this,
                            "<html><b>Driver Accepted!\n\n" +
                            "Driver: " + d.getName() + "\n" +
                            "Vehicle: " + d.getVehicleType() + " (" + d.getPlateNumber() + ")\n" +
                            "Status: " + currentRide.getStatus(),
                            "Driver Found",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    simulateTrip(d);
                    return;
                }
            }
            currentRide = null;
            lblActiveRideStatus.setText("Active Ride Status: No available " + vehicle + " driver found.");
            btnCancelRide.setVisible(false);
            btnCancelRide.disable();
            btnBook.setEnabled(true);
            setBookingInputsEnabled(true);
        });
        timer.setRepeats(false);
        timer.start();
    }

    // Initializes and draws the map
    public void initMap(){
        TileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org");
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setUserAgent("RideHailingSystem/1.0");

        mapViewer = new JXMapViewer();
        mapViewer.setTileFactory(tileFactory);
        mapViewer.setZoom(5);
        mapViewer.setAddressLocation(new GeoPosition(10.3157,123.8854));

        // Allows for mouse movement i.e. left/right clicks and scroll wheel
        MouseInputListener mia = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));

        mapViewer.setOverlayPainter((g, map, w, h) -> {
            if(pickupLocation == null || dropoffLocation == null){
                return;
            }

            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GeoPosition p1Geo = new GeoPosition(pickupLocation.getLatitude(), pickupLocation.getLongitude());
            GeoPosition p2Geo = new GeoPosition(dropoffLocation.getLatitude(), dropoffLocation.getLongitude());

            Point2D p1 = map.convertGeoPositionToPoint(p1Geo);
            Point2D p2 = map.convertGeoPositionToPoint(p2Geo);

            int x1 = (int)p1.getX();
            int y1 = (int)p1.getY();
            int x2 = (int)p2.getX();
            int y2 = (int)p2.getY();

            // Route
            g2.setColor(new Color(0, 200, 255)); // Blue
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if(routePoints != null && routePoints.size() > 1){
                java.awt.geom.Path2D roadPath = new java.awt.geom.Path2D.Double();
                for(int i = 0; i < routePoints.size(); i++){
                    Point2D pt = map.convertGeoPositionToPoint(routePoints.get(i));
                    if(i == 0){
                        roadPath.moveTo(pt.getX(), pt.getY());
                    }
                    else{
                        roadPath.lineTo(pt.getX(), pt.getY());
                    }
                }
                g2.draw(roadPath);
            }

            // Pickup Point
            g2.setColor(new Color(0, 255, 130)); // Green
            g2.fillOval(x1 - 8, y1 - 8, 16, 16);
            g2.setColor(Color.WHITE);
            g2.drawOval(x1 - 8, y1 - 8, 16, 16);
            drawPinLabel(g2, "Pickup: " + pickupLocation.getAddress(), x1 + 12, y1 + 4);

            // Dropoff Point
            g2.setColor(new Color(255, 50, 0)); // Red
            g2.fillOval(x2 - 8, y2 - 8, 16, 16);
            g2.setColor(Color.WHITE);
            g2.drawOval(x2 - 8, y2 - 8, 16, 16);
            drawPinLabel(g2, "Dropoff: " + dropoffLocation.getAddress(), x2 + 12, y2 + 4);

            // Driver Icon, wowie!
            if(driverPosition != null && driverIcon != null){
                Point2D pt = map.convertGeoPositionToPoint(driverPosition);
                Graphics2D gIcon = (Graphics2D)g2.create();
                gIcon.translate(pt.getX(), pt.getY());
                gIcon.rotate(driverAngle);
                gIcon.drawImage(driverIcon, -18, -18, 36, 40, null);
                gIcon.dispose();
            }

            g2.dispose();
        });
        pnlMap.setLayout(new BorderLayout());
        pnlMap.add(mapViewer, BorderLayout.CENTER);
        pnlMap.revalidate();
        pnlMap.repaint();
        fitMapToLocations();
    }

    // Draws the pins for Pickup and Dropoff
    private void drawPinLabel(Graphics2D g2, String text, int x, int y){
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int pad = 4;
        g2.setColor(new Color(30, 34, 40, 210)); // RGBA
        g2.fillRoundRect(x - pad, y - fm.getAscent() - pad + 2, fm.stringWidth(text) + pad * 2, fm.getHeight() + pad, 6, 6);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
    }

    // Fits locations on the map
    private void fitMapToLocations(){
        if(mapViewer == null || pickupLocation == null || dropoffLocation == null){
            return;
        }
        SwingUtilities.invokeLater(() -> {
            HashSet<GeoPosition> positions = new HashSet<>();
            positions.add(new GeoPosition(pickupLocation.getLatitude(), pickupLocation.getLongitude()));
            positions.add(new GeoPosition(dropoffLocation.getLatitude(), dropoffLocation.getLongitude()));
            if(routePoints != null && !routePoints.isEmpty()){
                positions.addAll(routePoints);
            }
            mapViewer.zoomToBestFit(positions, 0.7);
            mapViewer.repaint();
        });
    }

    // Shows the vehicle and it moving
    private void startVehicle(){
        if(routePoints == null || routePoints.isEmpty() || currentRide == null){
            return;
        }

        boolean isCar = currentRide instanceof CarRide;
        String icon = (isCar ? "resources/car.png" : "resources/motorcycle.png");
        URL url = MainpageUser.class.getClassLoader().getResource(icon);
        driverIcon = new ImageIcon(url).getImage();

        driverPosition = routePoints.get(0);
        final int[] stepIdx = {0};

        int totalDuration = currentRide.getTripDuration();
        int delayMs = Math.max(30, totalDuration / Math.max(1, routePoints.size()));

        vehicleMoveTimer = new Timer(delayMs, e -> {
            if(currentRide == null || !"In Progress".equals(currentRide.getStatus()) || stepIdx[0] >= routePoints.size()){
                ((Timer)e.getSource()).stop();
                return;
            }

            // Gets the angle of where the vehicle should face
            int idx = stepIdx[0]++;
            driverPosition = routePoints.get(idx);
            if(idx+1 < routePoints.size()){
                Point2D currPt = mapViewer.convertGeoPositionToPoint(driverPosition);
                Point2D nextPt = mapViewer.convertGeoPositionToPoint(routePoints.get(idx+1));
                double dx = nextPt.getX() - currPt.getX();
                double dy = nextPt.getY() - currPt.getY();

                if(dx != 0 || dy != 0){
                    driverAngle = Math.atan2(dy, dx) + (Math.PI / 2.0);
                }
            }

            mapViewer.repaint();
        });
        vehicleMoveTimer.start();
    }

    // Simulates the trip
    private void simulateTrip(Driver driver){
        activeTripTimer = new Timer(3000, e ->{
            if(currentRide == null || !"Accepted".equals(currentRide.getStatus())){
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "The driver has arrived at pickup point.",
                    "Driver's here",
                    JOptionPane.INFORMATION_MESSAGE
            );

            currentRide.startRide();
            lblActiveRideStatus.setText("Active Ride Status: " + currentRide.getStatus() + " — " + currentRide.getDriver().getName() + " (" + currentRide.getDriver().getPlateNumber() + ")");
            btnCancelRide.setEnabled(false); // No cancelling midtrip >:^(
            btnBook.setEnabled(false);
            startVehicle();

            activeTripTimer = new Timer(currentRide.getTripDuration(), ev ->{
                if(currentRide == null || !"In Progress".equals(currentRide.getStatus())){
                    return;
                }

                // Stops all timers
                if(activeTripTimer != null){
                    activeTripTimer.stop();
                    activeTripTimer = null;
                }
                if(vehicleMoveTimer != null){
                    vehicleMoveTimer.stop();
                    vehicleMoveTimer = null;
                }

                if(routePoints != null && !routePoints.isEmpty()){
                    driverPosition = routePoints.get(routePoints.size() - 1);
                    mapViewer.repaint();
                }

                currentRide.setStatus("Completed");
                driver.setAvailable(true);
                driver.setActiveRide(null);

                lblActiveRideStatus.setText("Active Ride Status: " + currentRide.getStatus() + " — " + currentRide.getDriver().getName() + " (" + currentRide.getDriver().getPlateNumber() + ")");
                processRidePayment();
                btnBook.setEnabled(true);
            });
            activeTripTimer.setRepeats(false);
            activeTripTimer.start();
        });
        activeTripTimer.setRepeats(false);
        activeTripTimer.start();
    }

    // Checks locations.csv, if not there searches on OpenStreetMap and adds result to locations.csv
    private Location searchLocation(String query) throws InvalidLocationException{
        String clean = query.trim();
        String lower = clean.toLowerCase();

        File file = new File(LOCATIONS_FILE);
        if(file.exists()) {
            try(BufferedReader br = new BufferedReader(new FileReader(file))){
                String line;

                while((line = br.readLine()) != null){
                    if(line.trim().isEmpty()){
                        continue;
                    }

                    String[] entries = line.split(",");
                    if(entries.length == 3) {
                        String savedName = entries[0].trim().toLowerCase();
                        if(lower.equals(savedName) || lower.contains(savedName)){
                            double lat = Double.parseDouble(entries[1].trim());
                            double lon = Double.parseDouble(entries[2].trim());
                            return new Location(clean, lon, lat);
                        }
                    }
                }
            }
            catch(IOException | NumberFormatException e){
                e.printStackTrace();
            }
        }

        Location fetched = geocodeFromOSM(clean);
        saveLocationToFile(clean, fetched.getLatitude(), fetched.getLongitude());
        return fetched;
    }

    // Adds the location in Locations.csv
    private void saveLocationToFile(String name, double lat, double lon){
        String safeName = name.replace(",", " ").trim().toLowerCase();

        try(BufferedWriter bw = new BufferedWriter(new FileWriter(LOCATIONS_FILE, true))){
            bw.write(safeName + "," + lat + "," + lon);
            bw.newLine();
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    // Searches on OpenStreetMap (needs internet)
    private Location geocodeFromOSM(String query) throws InvalidLocationException{
        try{
            String search = (query.toLowerCase().contains("cebu") ? query : query + ", Cebu, Philippines");
            String encoded = URLEncoder.encode(search, StandardCharsets.UTF_8);
            String urlStr = "https://nominatim.openstreetmap.org/search?q=" + encoded + "&format=json&limit=1";

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "RideHailingSystem/1.0");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if(conn.getResponseCode() == 200){
                try(BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))){
                    StringBuilder response = new StringBuilder();
                    String line;

                    while((line = br.readLine()) != null) {
                        response.append(line);
                    }

                    String json = response.toString();
                    double lat = extractJsonDouble(json, "\"lat\":\"");
                    double lon = extractJsonDouble(json, "\"lon\":\"");
                    return new Location(query, lon, lat);
                }
            }
        }
        catch(InvalidLocationException e){
            throw e;
        }
        catch(Exception e){
            throw new InvalidLocationException("Could not find coordinates for \"" + query + "\".");
        }
        throw new InvalidLocationException("Location \"" + query + "\" was not found on the map.");
    }

    // Extracts information from the json created by searching from OpenStreetMap
    private double extractJsonDouble(String json, String key) throws InvalidLocationException{
        int startIdx = json.indexOf(key);

        if(startIdx == -1){
            throw new InvalidLocationException("Coordinates not found.");
        }

        startIdx += key.length();
        int endIdx = json.indexOf("\"", startIdx);

        try{
            return Double.parseDouble(json.substring(startIdx, endIdx));
        }
        catch(NumberFormatException e){
            throw new InvalidLocationException("Malformed coordinate data.");
        }
    }

    // Make the route follow roads
    public static List<GeoPosition> getRoadRoute(Location start, Location end) throws InvalidLocationException{
        String routeKey = String.format(
                "%.5f,%.5f->%.5f,%.5f",
                start.getLatitude(),
                start.getLongitude(),
                end.getLatitude(),
                end.getLongitude()
        );

        // Checks the file
        List<GeoPosition> cached = loadRouteFromFile(routeKey);
        if(!cached.isEmpty()){
            return cached;
        }

        // Uses OSRM to check the roads (needs internet)
        List<GeoPosition> points = new ArrayList<>();
        try{
            String urlStr = String.format(
                    java.util.Locale.US,
                    "https://router.project-osrm.org/route/v1/driving/%f,%f;%f,%f?overview=full&geometries=geojson",
                    start.getLongitude(),
                    start.getLatitude(),
                    end.getLongitude(),
                    end.getLatitude()
            );

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "RideHailingSystem/1.0");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            if(conn.getResponseCode() == 200){
                try(BufferedReader br = new BufferedReader((new InputStreamReader(conn.getInputStream())))){
                    StringBuilder response = new StringBuilder();
                    String line;

                    while((line = br.readLine()) != null){
                        response.append(line);
                    }
                    String json = response.toString();

                    String marker = "\"coordinates\":[[";
                    int startIdx = json.indexOf(marker);
                    if(startIdx != -1){
                        startIdx += marker.length();
                        int endIdx = json.indexOf("]]", startIdx);
                        String coords = json.substring(startIdx, endIdx);

                        for(String pair : coords.split("\\],\\[")){
                            String[] entries = pair.split(",");
                            double lon = Double.parseDouble(entries[0]);
                            double lat = Double.parseDouble(entries[1]);
                            points.add(new GeoPosition(lat, lon));
                        }
                    }
                }
            }
        }
        catch(Exception e){
            System.out.println("Unavailable to access OSRM.");
        }

        if(points.size() > 1){
            saveRouteToFile(routeKey, points);
            return points;
        }

        points.add(new GeoPosition(start.getLatitude(), start.getLongitude()));
        points.add(new GeoPosition(end.getLatitude(), end.getLongitude()));

        return points;
    }

    // Loads the route from routes.csv
    private static List<GeoPosition> loadRouteFromFile(String routeKey){
        List<GeoPosition> points = new ArrayList<>();

        File file = new File(ROUTES_FILE);
        if(file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))){
                String line;

                while((line = br.readLine()) != null){
                    if(line.trim().isEmpty()){
                        continue;
                    }

                    String[] entries = line.split("\\|");
                    if(entries.length == 2 && entries[0].equals(routeKey)){
                       for(String coord : entries[1].split(";")){
                           String[] latLon = coord.split(",");
                           points.add(new GeoPosition(
                                   Double.parseDouble(latLon[0]),
                                   Double.parseDouble(latLon[1])
                           ));
                       }
                       break;
                    }
                }
            }
            catch(Exception e){
                e.printStackTrace();
            }
        }
        return points;
    }

    // Saves routes to routes.csv
    private static void saveRouteToFile(String routeKey, List<GeoPosition> points){
        File file = new File(ROUTES_FILE);

        StringBuilder sb = new StringBuilder(routeKey).append("|");
        for(int i = 0; i < points.size(); i++){
            GeoPosition gp = points.get(i);
            sb.append(gp.getLatitude()).append(",").append(gp.getLongitude());
            if(i < points.size() - 1){
                sb.append(";");
            }
        }

        try(BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))){
            bw.write(sb.toString());
            bw.newLine();
        }
        catch(IOException e){
            e.printStackTrace();
        }
    }

    // Processes payment for the ride
    private void processRidePayment(){
        if(currentRide == null){
            return;
        }

        double fare = currentRide.getFareAmount();
        String selectedMethod = (rbtnCard.isSelected() ? "card" : rbtnEwallet.isSelected() ? "e-wallet" : "cash");
        Payment payment = null;

        while(payment == null){
            try{
                String details = null;

                if("Card".equalsIgnoreCase(selectedMethod)){
                    details = JOptionPane.showInputDialog(
                            this,
                            "Total Fare: " + String.format("Php %.2f", fare) +
                            "\nEnter Card Number (at least 4 digits):",
                            "Card Payment",
                            JOptionPane.QUESTION_MESSAGE
                    );
                    if(details == null){
                        continue;
                    }
                }
                else if("E-Wallet".equalsIgnoreCase(selectedMethod)){
                    details = (String)JOptionPane.showInputDialog(
                            this,
                            "Total Fare: " + String.format("Php %.2f", fare) +
                            "\nEnter E-Wallet Number (09#########):",
                            "E-Wallet Payment",
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            null,
                            currentUser.getContactNum()
                    );
                    if(details == null){
                        continue;
                    }
                }

                payment = PaymentFactory.createPayment(selectedMethod, fare, details);
                if(payment.processPayment()){
                    currentRide.setStatus(payment.getStatus());
                    JOptionPane.showMessageDialog(
                            this,
                            "<html><b>Payment Successful!\n\n" +
                            "Method: " + payment.getPaymentMethodName() + "\n" +
                            "Amount Paid: " + String.format("Php %.2f", payment.getAmount()) + "\n" +
                            "Status: " + payment.getStatus(),
                            "Payment Receipt",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    resetUI();
                }
            }
            catch(InvalidPaymentException e){
                payment = null;
                JOptionPane.showMessageDialog(
                        this,
                        "Payment Error: " + e.getMessage(),
                        "Invalid Payment",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // Helper functions to calculate the distance using the road distance
    public static double calculateRouteDistanceKm(List<GeoPosition> points) throws InvalidLocationException{
        double totalKm = 0.0;

        if(points == null || points.size() < 2){
            return totalKm;
        }

        for(int i = 0; i < points.size() - 1; i++){
            GeoPosition p1 = points.get(i);
            GeoPosition p2 = points.get(i+1);

            Location loc1 = new Location("waypoint", p1.getLongitude(), p1.getLatitude());
            Location loc2 = new Location("waypoint", p2.getLongitude(), p2.getLatitude());

            totalKm += loc1.getDistanceTo(loc2);
        }

        return totalKm;
    }

    // Resets all UI elements
    private void resetUI(){
        if(activeTripTimer != null){
            activeTripTimer.stop();
            activeTripTimer = null;
        }
        if(vehicleMoveTimer != null){
            vehicleMoveTimer.stop();
            vehicleMoveTimer = null;
        }

        currentRide = null;
        pickupLocation = null;
        dropoffLocation = null;
        driverPosition = null;
        driverIcon = null;

        tfPickUpLoc.setText("");
        tfDropOffLoc.setText("");
        lblEstDistanceVal.setText("0.00 km");
        lblEstFareVal.setText("Php 0.00");
        lblActiveRideStatus.setText("Active Ride Status");
        rbtnCar.setSelected(true);
        rbtnCash.setSelected(true);
        setBookingInputsEnabled(true);

        pnlText.setVisible(true);
        pnlStatus.setVisible(true);
        btnCancelRide.setVisible(false);
        btnCancelRide.setEnabled(false);

        routePoints.clear();
        if(mapViewer != null){
            mapViewer.repaint();
            pnlMap.remove(mapViewer);
            mapViewer = null;
        }

        pnlMap.revalidate();
        pnlMap.repaint();
        btnBook.setEnabled(true);
        btnBook.setText("BOOK");
    }

    // Enables/disables textfields and radiobuttons (makes my life easier)
    private void setBookingInputsEnabled(boolean enabled){
        tfPickUpLoc.setEnabled(enabled);
        tfDropOffLoc.setEnabled(enabled);
        rbtnCar.setEnabled(enabled);
        rbtnMotorcycle.setEnabled(enabled);
        rbtnCash.setEnabled(enabled);
        rbtnCard.setEnabled(enabled);
        rbtnEwallet.setEnabled(enabled);
    }

    //----------------Main----------------//
    public static void main(String[] args) throws InvalidLocationException {
        FlatDarkLaf.registerCustomDefaultsSource("resources");
        FlatDarkLaf.setup();
        new MainpageUser();
    }
}