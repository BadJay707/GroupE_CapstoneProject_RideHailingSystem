package login;

import mainpage.MainpageUser;
import shared.*;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import shared.InvalidLocationException;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.URL;

public class Login extends JFrame{
    private JPanel pnlSignUp;
    private JButton btnLogin;
    private JLabel lblHeader;
    private JPanel pnlName;
    private JLabel lblPickUpLoc;
    private JTextField tfEmail;
    private JLabel lblSignUptoStart;
    private JSeparator underline1;
    private JButton btnSignUp;
    private JPanel pnlPassword;
    private JLabel lblPassword;
    private JPasswordField tfPassword;
    private JLabel lblLogo;
    private JPanel pnlMain;

    private static final String USERS_FILE = "src/data/users.csv";

    public Login(){
        // Hard coding the images, the form doesn't register them :(
        URL appIconUrl = getClass().getClassLoader().getResource("resources/logo.png");
        setIconImage(new ImageIcon(appIconUrl).getImage());
        URL logoUrl = MainpageUser.class.getClassLoader().getResource("resources/logo.png");
        lblLogo.setIcon(new ImageIcon(new ImageIcon(logoUrl).getImage().getScaledInstance(80, 55, Image.SCALE_SMOOTH)));

        // Make panels, text fields, and buttons round. Amazing
        pnlSignUp.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlRound");
        tfEmail.putClientProperty("FlatLaf.style", "arc: 17");
        tfPassword.putClientProperty("FlatLaf.style", "arc: 17");
        btnSignUp.putClientProperty("FlatLaf.style", "arc: 17; font: bold 16 'Inter'");

        // Changes cursor when hovering over thing
        btnSignUp.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Placeholder text for textfields
        tfEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "youremail@example.com");
        tfPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter password");

        ensureUserFile();
        setContentPane(pnlMain);
        setTitle("Spritztour - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);

        // Button functionalities
        btnLogin.addActionListener(e -> {
            String email = tfEmail.getText().trim();
            String password = new String(tfPassword.getPassword());

            User user = authenticateUser(email, password);

            if(user != null){
                JOptionPane.showMessageDialog(
                        this,
                        "Login Successful! Welcome, " + user.getName() + ".",
                        "Status",
                        JOptionPane.INFORMATION_MESSAGE
                );

                try{
                    new MainpageUser(user);
                    dispose();
                }
                catch(InvalidLocationException ex){
                    throw new RuntimeException(ex);
                }
            }
            else{
                JOptionPane.showMessageDialog(
                        this,
                        "Login Failed! Invalid email or password.",
                        "Status",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        btnSignUp.addActionListener(e -> {
            new SignIn();
            dispose();
        });
    }

    //----------------Methods----------------//

    // Ensures that the user file exists
    private void ensureUserFile(){
        File file = new File(USERS_FILE);
        if(file.getParentFile() != null){
            file.getParentFile().mkdirs();
        }
        if(!file.exists()){
            try(BufferedWriter bw = new BufferedWriter(new FileWriter(file))){
                bw.write("email,name,contact,password");
                bw.newLine();
                bw.write("admin@example.com,admin,09123456789,admin");
                bw.newLine();
            }
            catch(IOException e){
                System.err.println("Error creating users.csv: " + e.getMessage());
            }
        }
    }
    // Checks if the inputted matches with a user in users.csv
    private User authenticateUser(String inputEmail, String inputPassword){
        try(BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))){
            String line;
            while((line = br.readLine()) != null){
                if(line.trim().isEmpty()){
                    continue;
                }
                String[] entries = line.split(",", 4);

                if(entries.length == 4){
                    String storedEmail = entries[0].trim();
                    String storedName = entries[1].trim();
                    String storedContact = entries[2].trim();
                    String storedPassword = entries[3];

                    if(storedEmail.equalsIgnoreCase(inputEmail) && storedPassword.equals(inputPassword)){
                        return new User(storedName, storedEmail, storedContact);
                    }
                }
            }
        }
        catch(IOException e) {
            System.err.println("Error reading user file: " + e.getMessage());
        }
        return null;
    }

    //----------------Main----------------//
    public static void main(String[] args) throws InvalidLocationException {
        FlatDarkLaf.registerCustomDefaultsSource("resources");
        FlatDarkLaf.setup();
        new Login();
    }
}
