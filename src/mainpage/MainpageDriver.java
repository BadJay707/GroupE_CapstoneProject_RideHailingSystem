package mainpage;

import shared.*;

import javax.swing.*;
import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;

import java.net.URL;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatClientProperties;

public class MainpageDriver extends JFrame {
    // Instance Variables
    private JXMapViewer mapViewer;
    private Driver currentDriver;
    private Ride selectedRide;
    private Ride currentRide;
    private Location pickupLocation;
    private Location dropoffLocation;
    private List<Ride> availableRides = new ArrayList<>();
    private List<JPanel> rideCards = new ArrayList<>();
    private List<GeoPosition> routePoints = new ArrayList<>();
    private GeoPosition driverPosition = null;
    private Image driverIcon = null;
    private double driverAngle = 0.0;
    private Timer activeTripTimer = null;
    private Timer vehicleMoveTimer = null;
    private static final String LOCATIONS_FILE = "src/data/locations.csv";

    // JFrame Variables
    private JPanel pnlMain;
    private JLabel lblRequestARide;
    private JPanel pnlRequestARide;
    private JPanel pnlRide;
    private JLabel lblActiveRideStatus;
    private JPanel pnlMap;
    private JSeparator underline2;
    private JSeparator underline1;
    private JButton btnAcceptRide;
    private JLabel lblBigText;
    private JLabel lblSmallText;
    private JPanel pnlText;
    private JPanel pnlStatus;
    private JLabel lblStatus;
    private JLabel lblLogo;
    private JPanel pnlUser;
    private JLabel lblUserName;
    private JScrollPane spAvailableRides;
    private JPanel pnlRideList;
    private JButton btnBecomeUser;

    public MainpageDriver() throws InvalidLocationException{
        this(new Driver("admin", "admin@example.com", "09123456789", "Car", "ADM-1111"));
    }

    public MainpageDriver(Driver driver) throws InvalidLocationException{
        // Hard coding the images, the form doesn't register them :(
        URL appIconUrl = getClass().getClassLoader().getResource("resources/logo.png");
        setIconImage(new ImageIcon(appIconUrl).getImage());
        URL logoUrl = MainpageUser.class.getClassLoader().getResource("resources/logo.png");
        lblLogo.setIcon(new ImageIcon(new ImageIcon(logoUrl).getImage().getScaledInstance(80, 55, Image.SCALE_SMOOTH)));
        URL userUrl = MainpageUser.class.getClassLoader().getResource("resources/user.png");
        lblUserName.setIcon(new ImageIcon(new ImageIcon(userUrl).getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH)));

        // Make panels and buttons round, spectacular
        pnlRequestARide.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlRound");
        pnlRide.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlRound");
        pnlMap.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlMap");
        pnlStatus.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlStatus");
        btnAcceptRide.putClientProperty("FlatLaf.style", "arc: 17; font: bold 16 'Inter'");

        // Accept Ride button things
        btnAcceptRide.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAcceptRide.setVisible(true);
        btnAcceptRide.setEnabled(false);

        // You are driver
        currentDriver = driver;
        lblUserName.setText(currentDriver.getName() + " (" + currentDriver.getPlateNumber() + ")");

        // Scrollable configurable box list, hardcoding it cuz it's not working in .form
        pnlRideList.setLayout(new BoxLayout(pnlRideList, BoxLayout.Y_AXIS));
        pnlRideList.setOpaque(false);
        pnlRideList.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 6));

        spAvailableRides.setBorder(BorderFactory.createEmptyBorder());
        spAvailableRides.setOpaque(false);
        spAvailableRides.getViewport().setOpaque(false);
        spAvailableRides.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        spAvailableRides.getVerticalScrollBar().setUnitIncrement(16);

        loadSampleRides();
        renderRideCards();

        setContentPane(pnlMain);
        setTitle("Spritztour - Driver's View");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);

        // Button Functionalities
        btnAcceptRide.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){ acceptRide(); }
        });
        btnBecomeUser.addActionListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e){
                try{
                    User user = new User(currentDriver.getName(), currentDriver.getEmail(), currentDriver.getContactNum());
                    new MainpageUser(user);
                    dispose();
                }
                catch(Exception ex){
                    JOptionPane.showMessageDialog(
                            MainpageDriver.this,
                            "Could not register as user: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
    }

    //----------------Methods----------------//

    // Loads example users and picks a random location
    private void loadSampleRides() throws InvalidLocationException{
        boolean isCar = "Car".equalsIgnoreCase(currentDriver.getVehicleType());

        List<User> users = List.of(
                new User("Jac", "jac@gmail.com", "09000000000"),
                new User("King", "king@gmail.com", "09000000001"),
                new User("Alfonso", "alfonso@gmail.com", "09000000002"),
                new User("Roseller", "roseller@gmail.com", "09111111111"),
                new User("John Harold", "johnharold@gmail.com", "09222222222"),
                new User("Naimullah", "naimullah@gmail.com", "09333333333"),
                new User("Bobbee", "bobbee@gmail.com", "09444444444"),
                new User("Justin", "justin@gmail.com", "09555555555"),
                new User("Conor", "blonor@gmail.com", "09666666666"),
                new User("Kaden", "kaden@gmail.com", "09777777777"),
                new User("Yikes", "yikes@gmail.com", "09888888888")
        );

        List<Location> saveLocations = loadLocations(LOCATIONS_FILE);
        if(saveLocations.size() < 2){
            throw new InvalidLocationException("At least 2 locations are required.");
        }

        availableRides.clear();

        Random rand = new Random();
        for(User user : users){
            int pickupIdx = rand.nextInt(saveLocations.size());
            int dropoffIdx;
            do{
                dropoffIdx = rand.nextInt(saveLocations.size());
            }
            while(dropoffIdx == pickupIdx);

            Location pickup = saveLocations.get(pickupIdx);
            Location dropoff = saveLocations.get(dropoffIdx);
            availableRides.add(user.bookRide(pickup, dropoff, isCar));
        }
    }

    // Initializes and draws the map
    public void initMap(){
        TileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org");
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setUserAgent("RideHailingSystem/1.0");

        mapViewer = new JXMapViewer();
        mapViewer.setTileFactory(tileFactory);
        mapViewer.setZoom(5);
        mapViewer.setAddressLocation(new GeoPosition(10.3157, 123.8854));

        MouseInputListener mia = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));

        mapViewer.setOverlayPainter((g, map, w, h) -> {
            if(pickupLocation == null || dropoffLocation == null){
                return;
            }

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Point2D p1 = map.convertGeoPositionToPoint(new GeoPosition(pickupLocation.getLatitude(), pickupLocation.getLongitude()));
            Point2D p2 = map.convertGeoPositionToPoint(new GeoPosition(dropoffLocation.getLatitude(), dropoffLocation.getLongitude()));

            int x1 = (int)p1.getX();
            int y1 = (int)p1.getY();
            int x2 = (int)p2.getX();
            int y2 = (int)p2.getY();

            g2.setColor(new Color(0, 200, 255));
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
            g2.setColor(new Color(0, 255, 130));
            g2.fillOval(x1 - 8, y1 - 8, 16, 16);
            g2.setColor(Color.WHITE);
            g2.drawOval(x1 - 8, y1 - 8, 16, 16);
            drawPinLabel(g2, "Pickup: " + pickupLocation.getAddress(), x1 + 12, y1 + 4);

            // Dropoff Point
            g2.setColor(new Color(255, 50, 0));
            g2.fillOval(x2 - 8, y2 - 8, 16, 16);
            g2.setColor(Color.WHITE);
            g2.drawOval(x2 - 8, y2 - 8, 16, 16);
            drawPinLabel(g2, "Dropoff: " + dropoffLocation.getAddress(), x2 + 12, y2 + 4);

            // Driver Icon, amazing!
            if(driverPosition != null && driverIcon != null){
                Point2D pt = map.convertGeoPositionToPoint(driverPosition);
                Graphics2D gIcon = (Graphics2D) g2.create();
                gIcon.translate(pt.getX(), pt.getY());
                gIcon.rotate(driverAngle);
                gIcon.drawImage(driverIcon, -18, -20, 36, 40, null);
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
        URL url = MainpageDriver.class.getClassLoader().getResource(icon);
        driverIcon = new ImageIcon(url).getImage();

        driverPosition = routePoints.get(0);
        final int[] stepIdx = {0};
        int delay = Math.max(15, currentRide.getTripDuration() / routePoints.size());

        vehicleMoveTimer = new Timer(delay, e -> {
            if(currentRide == null || !"In Progress".equals(currentRide.getStatus()) || stepIdx[0] >= routePoints.size()){
                ((Timer)e.getSource()).stop();
                return;
            }

            // Gets the angle of where the vehicle should face
            int idx = stepIdx[0]++;
            driverPosition = routePoints.get(idx);
            if(idx + 1 < routePoints.size()){
                Point2D currPt = mapViewer.convertGeoPositionToPoint(driverPosition);
                Point2D nextPt = mapViewer.convertGeoPositionToPoint(routePoints.get(idx + 1));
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

    // Loads locations found in locations.csv
    private List<Location> loadLocations(String filepath){
        List<Location> locations = new ArrayList<>();
        File file = new File(filepath);

        if(!file.exists()){
            return locations;
        }

        try(BufferedReader br = new BufferedReader(new FileReader(file))){
            String line;

            while((line = br.readLine()) != null){
                if(line.trim().isEmpty()){
                    continue;
                }

                String[] entries = line.split(",");
                if(entries.length == 3){
                    try{
                        String name = entries[0].trim().toLowerCase();
                        double lat = Double.parseDouble(entries[1].trim());
                        double lon = Double.parseDouble(entries[2].trim());
                        locations.add(new Location(name, lon, lat));
                    }
                    catch(Exception e){}
                }
            }
        }
        catch(IOException e){
            e.printStackTrace();
        }
        return locations;
    }

    // Renders the ride cards square thingy
    private void renderRideCards(){
        pnlRideList.removeAll();
        rideCards.clear();

        for(Ride ride : availableRides){
            JPanel card = createRideCard(ride);
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            rideCards.add(card);
            pnlRideList.add(card);
            pnlRideList.add(Box.createVerticalStrut(10));
        }

        pnlRideList.revalidate();
        pnlRideList.repaint();
    }

    // Creates the ride cards, so cool
    private JPanel createRideCard(Ride ride){
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setPreferredSize(new Dimension(280, 115));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleCardUnselected(card);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel lblPassenger = new JLabel(ride.getPassenger().getName());
        lblPassenger.putClientProperty("FlatLaf.style", "font: bold 15 'Inter'");

        JLabel lblFare = new JLabel(String.format("Php %.2f", ride.getFareAmount()));
        lblFare.putClientProperty("FlatLaf.style", "font: bold 15 'Inter'");

        topRow.add(lblPassenger, BorderLayout.WEST);
        topRow.add(lblFare, BorderLayout.EAST);

        JLabel lblRoute = new JLabel("<html><b>Pickup:</b> " + ride.getPickUpLoc().getAddress() + "<br><b>Dropoff:</b> " + ride.getDropOffLoc().getAddress() + "</html>");
        lblRoute.putClientProperty("FlatLaf.style", "font: 13 'Inter'");

        JLabel lblDist = new JLabel(String.format("Est. Distance: %.2f km", ride.getDistanceKm()));
        lblDist.setForeground(Color.LIGHT_GRAY);
        lblDist.putClientProperty("FlatLaf.style", "font: 12 'Inter'");

        card.add(topRow, BorderLayout.NORTH);
        card.add(lblRoute, BorderLayout.CENTER);
        card.add(lblDist, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(currentRide != null){
                    return;
                }
                previewRideOnMap(ride, card);
            }
        });

        return card;
    }

    // Preview the ride when clicked
    private void previewRideOnMap(Ride ride, JPanel clickedCard){
        if(selectedRide == ride){ // prevents double clicks and making dupes
            return;
        }
        selectedRide = ride;
        pickupLocation = ride.getPickUpLoc();
        dropoffLocation = ride.getDropOffLoc();
        driverPosition = null;
        routePoints.clear();

        for(JPanel c : rideCards){
            styleCardUnselected(c);
        }
        styleCardSelected(clickedCard);

        if(mapViewer == null) {
            initMap();
        }
        pnlText.setVisible(false);
        pnlStatus.setVisible(false);
        mapViewer.setVisible(true);
        fitMapToLocations();

        btnAcceptRide.setEnabled(false);
        btnAcceptRide.setText("LOADING ROUTE...");

        SwingWorker<List<GeoPosition>, Void> worker = new SwingWorker<List<GeoPosition>, Void>(){
            @Override
            protected List<GeoPosition> doInBackground() throws Exception{
                return MainpageUser.getRoadRoute(pickupLocation, dropoffLocation);
            }

            @Override
            protected void done(){
                if(selectedRide != ride){
                    return;
                }

                btnAcceptRide.setText("ACCEPT RIDE");
                btnAcceptRide.setEnabled(true);

                try{
                    routePoints = get();
                    double roadKm = MainpageUser.calculateRouteDistanceKm(routePoints);
                    if(roadKm > 0){
                        selectedRide.setDistanceKm(roadKm);
                    }
                    if(mapViewer == null){
                        initMap();
                        pnlText.setVisible(false);
                        pnlStatus.setVisible(false);
                    }
                    fitMapToLocations();
                }
                catch(Exception e){
                    e.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    // Helper for accepting rides
    private void acceptRide(){
        if(selectedRide == null || currentRide != null){
            return;
        }

        currentRide = selectedRide;
        currentDriver.acceptRide(currentRide);
        currentRide.setStatus("Accepted");
        lblActiveRideStatus.setText("Active Ride Status: Heading to Pickup - Passenger: " + currentRide.getPassenger().getName());
        btnAcceptRide.setEnabled(false);

        Timer startDelayTimer = new Timer(5000, e -> {
            JOptionPane.showMessageDialog(
                    this,
                    "You have picked up " + currentRide.getPassenger().getName() + ".",
                    "Picked up Passenger",
                    JOptionPane.INFORMATION_MESSAGE
            );

            fitMapToLocations();
            currentRide.startRide();
            currentRide.setStatus("In Progress");

            lblActiveRideStatus.setText("Active Ride Status: In Progress — Passenger: " + currentRide.getPassenger().getName());
            btnAcceptRide.setEnabled(false);
            btnAcceptRide.setText("TRIP IN PROGRESS...");
            startVehicle();

            activeTripTimer = new Timer(currentRide.getTripDuration(), ex -> completeCurrentTrip());
            activeTripTimer.setRepeats(false);
            activeTripTimer.start();
        });
        startDelayTimer.setRepeats(false);
        startDelayTimer.start();
    }

    // Complete the current trip
    private void completeCurrentTrip(){
        if(currentRide == null){
            return;
        }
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
            if(mapViewer != null){
                mapViewer.repaint();
            }
        }

        currentRide.setStatus("Completed");
        currentDriver.setAvailable(true);
        currentDriver.setActiveRide(null);

        JOptionPane.showMessageDialog(
                this,
                "<html><b>Trip Completed!\n\n" +
                        "Passenger: " + currentRide.getPassenger().getName() + "\n" +
                        "Earnings Collected: " + String.format("Php %.2f", currentRide.getFareAmount()),
                "Trip Summary",
                JOptionPane.INFORMATION_MESSAGE
        );

        availableRides.remove(currentRide);
        resetUI();
    }

    // Resets all UI Elements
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
        selectedRide = null;
        pickupLocation = null;
        dropoffLocation = null;
        driverPosition = null;
        driverIcon = null;
        driverAngle = 0.0;

        lblActiveRideStatus.setText("Active Ride Status");
        btnAcceptRide.setText("ACCEPT RIDE");
        btnAcceptRide.setEnabled(false);

        pnlText.setVisible(true);
        pnlStatus.setVisible(true);

        routePoints.clear();
        if(mapViewer != null){
            mapViewer.repaint();
            pnlMap.remove(mapViewer);
            mapViewer = null;
        }

        pnlMap.revalidate();
        pnlMap.repaint();
        renderRideCards();
    }

    // Change style for when the card is not selected
    private void styleCardUnselected(JPanel card){
        card.putClientProperty("FlatLaf.style", "arc: 17; background: #272C30");
    }

    // Change style for when the card is selected
    private void styleCardSelected(JPanel card){
        card.putClientProperty("FlatLaf.style", "arc: 17; background: #323846");
    }

    //----------------Main----------------//
    public static void main(String[] args) throws InvalidLocationException{
        FlatDarkLaf.registerCustomDefaultsSource("resources");
        FlatDarkLaf.setup();
        new MainpageDriver();
    }
}