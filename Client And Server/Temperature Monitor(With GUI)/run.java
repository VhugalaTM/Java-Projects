import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class TemperatureServer extends JFrame {
    private JTextArea logArea;
    private JLabel statusLabel;
    private ServerSocket serverSocket;
    private ExecutorService clientThreadPool;
    private boolean isRunning = false;

    public TemperatureServer() {
        initializeGUI();
        clientThreadPool = Executors.newCachedThreadPool();
    }

    private void initializeGUI() {
        setTitle("Temperature Monitoring Server");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Temperature Monitoring Station", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Log area
        logArea = new JTextArea(15, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton startButton = new JButton("Start Server");
        startButton.addActionListener(e -> startServer());
        
        JButton stopButton = new JButton("Stop Server");
        stopButton.addActionListener(e -> stopServer());
        
        JButton clearButton = new JButton("Clear Log");
        clearButton.addActionListener(e -> logArea.setText(""));
        
        controlPanel.add(startButton);
        controlPanel.add(stopButton);
        controlPanel.add(clearButton);

        // Status panel
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusLabel = new JLabel("Server Status: Stopped");
        statusPanel.add(statusLabel);

        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        mainPanel.add(statusPanel, BorderLayout.NORTH);

        add(mainPanel);
    }

    private void startServer() {
        if (isRunning) {
            logMessage("Server is already running.");
            return;
        }

        try {
            serverSocket = new ServerSocket(5000);
            isRunning = true;
            statusLabel.setText("Server Status: Running on port 5000");
            logMessage("Server started on port 5000");

            // Start accepting clients in a separate thread
            new Thread(this::acceptClients).start();

        } catch (IOException e) {
            logMessage("Error starting server: " + e.getMessage());
        }
    }

    private void stopServer() {
        if (!isRunning) {
            logMessage("Server is not running.");
            return;
        }

        try {
            isRunning = false;
            serverSocket.close();
            clientThreadPool.shutdown();
            statusLabel.setText("Server Status: Stopped");
            logMessage("Server stopped.");
        } catch (IOException e) {
            logMessage("Error stopping server: " + e.getMessage());
        }
    }

    private void acceptClients() {
        while (isRunning) {
            try {
                Socket clientSocket = serverSocket.accept();
                clientThreadPool.execute(new ClientHandler(clientSocket));
            } catch (IOException e) {
                if (isRunning) {
                    logMessage("Error accepting client: " + e.getMessage());
                }
            }
        }
    }

    private class ClientHandler implements Runnable {
        private Socket clientSocket;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }

        public void run() {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(clientSocket.getInputStream()))) {

                String temperature = reader.readLine();
                String clientAddress = clientSocket.getInetAddress().getHostAddress();
                
                SwingUtilities.invokeLater(() -> {
                    String message = String.format("[%s] %s - Temperature: %s°C", 
                            getCurrentTime(), clientAddress, temperature);
                    logMessage(message);
                });

            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> 
                    logMessage("Error reading from client: " + e.getMessage()));
            } finally {
                try {
                    clientSocket.close();
                } catch (IOException e) {
                    // Ignore close errors
                }
            }
        }
    }

    private void logMessage(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("HH:mm:ss").format(new Date());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            TemperatureServer server = new TemperatureServer();
            server.setVisible(true);
        });
    }
}