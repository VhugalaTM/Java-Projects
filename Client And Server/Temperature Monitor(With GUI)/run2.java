import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;
import java.net.Socket;

class TemperatureSensorClient extends JFrame {
    private JTextField temperatureField;
    private JTextField serverIpField;
    private JTextField serverPortField;
    private JLabel statusLabel;

    public TemperatureSensorClient() {
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("Temperature Sensor Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Temperature Sensor", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Input panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));

        inputPanel.add(new JLabel("Server IP:"));
        serverIpField = new JTextField("127.0.0.1");
        inputPanel.add(serverIpField);

        inputPanel.add(new JLabel("Server Port:"));
        serverPortField = new JTextField("5000");
        inputPanel.add(serverPortField);

        inputPanel.add(new JLabel("Temperature (°C):"));
        temperatureField = new JTextField();
        inputPanel.add(temperatureField);

        mainPanel.add(inputPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton sendButton = new JButton("Send Temperature");
        sendButton.addActionListener(e -> sendTemperature());
        buttonPanel.add(sendButton);

        // Status label
        statusLabel = new JLabel("Ready to send temperature...", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(statusLabel, BorderLayout.NORTH);

        add(mainPanel);
    }

    private void sendTemperature() {
        String temperature = temperatureField.getText().trim();
        String serverIp = serverIpField.getText().trim();
        String portText = serverPortField.getText().trim();

        // Input validation
        if (temperature.isEmpty()) {
            statusLabel.setText("Please enter a temperature value.");
            return;
        }

        if (serverIp.isEmpty()) {
            statusLabel.setText("Please enter server IP address.");
            return;
        }

        if (portText.isEmpty()) {
            statusLabel.setText("Please enter server port.");
            return;
        }

        try {
            // Validate temperature format
            Float.parseFloat(temperature);
            
            int port = Integer.parseInt(portText);
            
            // Send temperature in a separate thread to avoid blocking the UI
            new Thread(() -> {
                try (Socket socket = new Socket(serverIp, port);
                     PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

                    writer.println(temperature);
                    
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("Temperature sent successfully!");
                        temperatureField.setText("");
                    });

                } catch (Exception e) {
                    SwingUtilities.invokeLater(() -> 
                        statusLabel.setText("Error: " + e.getMessage()));
                }
            }).start();

            statusLabel.setText("Sending temperature...");

        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid temperature or port format.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            TemperatureSensorClient client = new TemperatureSensorClient();
            client.setVisible(true);
        });
    }
}