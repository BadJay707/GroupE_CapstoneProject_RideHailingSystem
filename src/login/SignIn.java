package login;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import mainpage.MainpageUser;
import shared.InvalidLocationException;

import javax.swing.*;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;

public class SignIn extends JFrame{
    private JPanel pnlSignUp;
    private JButton btnSignUp;
    private JLabel lblHeader;
    private JPanel pnlName;
    private JLabel lblPickUpLoc;
    private JTextField tfName;
    private JPanel pnlContactNumber;
    private JLabel lblContactNumber;
    private JTextField tfContactNumber;
    private JLabel lblSignUptoStart;
    private JSeparator underline1;
    private JPanel pnlEmail;
    private JLabel lblEmail;
    private JTextField tfEmail;
    private JPanel pnlPassword;
    private JLabel lblPassword;
    private JTextField tfPassword;
    private JPanel pnlConfirmPass;
    private JTextField tfConfirmPass;
    private JLabel lblLogo;
    private JPanel pnlMain;
    private JButton btnLogin;

    private static final String USERS_FILE = "src/data/users.csv";

    public SignIn(){
        // Hard coding the images, the form doesn't register them :(
        URL appIconUrl = getClass().getClassLoader().getResource("resources/logo.png");
        setIconImage(new ImageIcon(appIconUrl).getImage());
        URL logoUrl = MainpageUser.class.getClassLoader().getResource("resources/logo.png");
        lblLogo.setIcon(new ImageIcon(new ImageIcon(logoUrl).getImage().getScaledInstance(80, 55, Image.SCALE_SMOOTH)));

        // Make panels, text fields, and buttons round. So cool
        pnlSignUp.putClientProperty(FlatClientProperties.STYLE_CLASS, "pnlRound");
        tfName.putClientProperty("FlatLaf.style", "arc: 17");
        tfContactNumber.putClientProperty("FlatLaf.style", "arc: 17");
        tfEmail.putClientProperty("FlatLaf.style", "arc: 17");
        tfPassword.putClientProperty("FlatLaf.style", "arc: 17");
        tfConfirmPass.putClientProperty("FlatLaf.style", "arc: 17");
        btnSignUp.putClientProperty("FlatLaf.style", "arc: 17; font: bold 16 'Inter'");

        // Changes cursor when hovering over thing
        btnSignUp.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Placeholder text for textfields
        tfName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter name");
        tfContactNumber.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter contact number");
        tfEmail.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "youremail@example.com");
        tfPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Enter password");
        tfConfirmPass.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Reenter password");

        ensureUserFile();
        setContentPane(pnlMain);
        setTitle("Spitztour - Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);

        // Button functionalities
        btnSignUp.addActionListener(e -> {
            String name = tfName.getText().trim();
            String contactNumber = tfContactNumber.getText().trim();
            String email = tfEmail.getText().trim();
            String password = tfPassword.getText();
            String confirmPassword = tfConfirmPass.getText();

            // Restrictions
            if(email.isEmpty() || name.isEmpty() || contactNumber.isEmpty() || password.isEmpty()){
                JOptionPane.showMessageDialog(
                        this,
                        "Please fill in all fields.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            if(contactNumber == null || !contactNumber.matches("^09\\d{9}$")){
                JOptionPane.showMessageDialog(
                        this,
                        "Contact number is incorrect, the format is 09#########",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            if(email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")){
                JOptionPane.showMessageDialog(
                        this,
                        "Email is incorrect, the format is thisisanexample@gmail.com",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            if(password == null || password.length() < 8){
                JOptionPane.showMessageDialog(
                        this,
                        "Password is incorrect, it must be at least 8 characters.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Password is not the same as password
            if(!password.equals(confirmPassword)){
                JOptionPane.showMessageDialog(
                        this,
                        "Passwords do not match.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            saveUserToFile(name, contactNumber, email, password);
            JOptionPane.showMessageDialog(
                    this,
                    "Sign up successful! Please log in.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
            openLoginForm();
        });
        btnLogin.addActionListener(e -> openLoginForm());
    }

    //----------------Methods----------------//

    // Switch the login form
    private void openLoginForm(){
        new Login();
        dispose();
    }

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

    // Saves user in users.csv
    private void saveUserToFile(String name, String contactNumber, String email, String password){
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            bw.write(email + "," + name + "," + contactNumber + "," + password);
            bw.newLine();
        }
        catch(IOException e){
            System.err.println("Error saving user data: " + e.getMessage());
        }
    }

    //----------------Main----------------//
    public static void main(String[] args) throws InvalidLocationException {
        FlatDarkLaf.registerCustomDefaultsSource("resources");
        FlatDarkLaf.setup();
        new SignIn();
    }
}
