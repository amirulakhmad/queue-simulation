import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Queue;

public class QueueSimulation extends JFrame {
    
    // Queue menggunakan LinkedList (sama seperti deque di Python)
    private Queue<Customer> queue;
    private int counter;
    
    // Komponen GUI
    private JTextField nameEntry;
    private JList<String> queueList;
    private DefaultListModel<String> listModel;
    private JLabel calledLabel;
    private JLabel statusLabel;
    
    // Class Customer (mirip dengan dictionary di Python)
    private static class Customer {
        int number;
        String name;
        
        Customer(int number, String name) {
            this.number = number;
            this.name = name;
        }
    }
    
    public QueueSimulation() {
        // Inisialisasi Queue
        queue = new LinkedList<>();
        counter = 0;
        
        // Setup Frame
        setTitle("Sistem Antrian Bank");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(240, 240, 240));
        
        createWidgets();
        setLocationRelativeTo(null);
    }
    
    // Fitur panggilan suara (mirip dengan speak() di Python)
    private void speak(String text) {
        new Thread(() -> {
            try {
                String os = System.getProperty("os.name").toLowerCase();
                
                if (os.contains("win")) {
                    // Windows: PowerShell TTS
                    String command = "powershell -Command \"Add-Type -AssemblyName System.Speech; " +
                                   "$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
                                   "$synth.Speak('" + text + "');\"";
                    Runtime.getRuntime().exec(command);
                } else if (os.contains("mac")) {
                    // Mac: say command
                    Runtime.getRuntime().exec(new String[]{"say", text});
                } else if (os.contains("linux")) {
                    // Linux: espeak
                    Runtime.getRuntime().exec(new String[]{"espeak", text});
                }
                System.out.println("[SUARA] " + text);
            } catch (Exception e) {
                System.out.println("[SUARA GAGAL] " + text);
            }
        }).start();
    }
    
    private void createWidgets() {
        // Main panel (mirip dengan main_frame di Python)
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // Top frame - Ambil Antrian (mirip dengan top_frame di Python)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Ambil Antrian"));
        topPanel.setBackground(new Color(240, 240, 240));
        
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.setBackground(new Color(240, 240, 240));
        
        JLabel nameLabel = new JLabel("Nama:");
        nameEntry = new JTextField(30);
        JButton takeButton = new JButton("Ambil Antrian");
        JButton callButton = new JButton("Panggil Antrian");
        JButton showButton = new JButton("Tampilkan Antrian");
        
        inputPanel.add(nameLabel);
        inputPanel.add(nameEntry);
        inputPanel.add(takeButton);
        inputPanel.add(callButton);
        inputPanel.add(showButton);
        
        topPanel.add(inputPanel, BorderLayout.CENTER);
        
        // Call frame - Antrian Dipanggil (mirip dengan call_frame di Python)
        JPanel callPanel = new JPanel();
        callPanel.setBorder(BorderFactory.createTitledBorder("Antrian Dipanggil"));
        callPanel.setBackground(new Color(240, 240, 240));
        callPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        
        calledLabel = new JLabel("-");
        calledLabel.setFont(new Font("Arial", Font.BOLD, 14));
        callPanel.add(calledLabel);
        
        // List frame - Daftar Antrian (mirip dengan list_frame di Python)
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Daftar Antrian"));
        listPanel.setBackground(new Color(240, 240, 240));
        
        listModel = new DefaultListModel<>();
        queueList = new JList<>(listModel);
        queueList.setFont(new Font("Monospaced", Font.PLAIN, 11));
        
        JScrollPane scrollPane = new JScrollPane(queueList);
        listPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Status bar (mirip dengan status_label di Python)
        statusLabel = new JLabel("Jumlah antrian: 0");
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        // Add all to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(callPanel, BorderLayout.CENTER);
        mainPanel.add(listPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        
        // Event handlers (mirip dengan command di Python)
        takeButton.addActionListener(e -> takeQueue());
        callButton.addActionListener(e -> callQueue());
        showButton.addActionListener(e -> showQueue());
        nameEntry.addActionListener(e -> takeQueue());
    }
    
    // Fitur ambil antrian (mirip dengan take_queue() di Python)
    private void takeQueue() {
        String name = nameEntry.getText().trim();
        
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Masukkan nama terlebih dahulu!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Generate nomor antrian otomatis
        counter++;
        Customer customer = new Customer(counter, name);
        queue.offer(customer);
        
        // Tampilkan data dalam antrian
        showQueue();
        
        // Clear input
        nameEntry.setText("");
        
        JOptionPane.showMessageDialog(this,
            "Antrian berhasil diambil!\nNomor: " + customer.number + "\nNama: " + customer.name,
            "Sukses",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Fitur panggil antrian (mirip dengan call_queue() di Python)
    private void callQueue() {
        if (queue.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Tidak ada antrian!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Ambil antrian pertama (mirip dengan popleft() di Python)
        Customer customer = queue.poll();
        
        // Menampilkan nomor dan nama yang dipanggil
        calledLabel.setText("Nomor " + customer.number + " - " + customer.name);
        
        // Panggilan suara
        String voiceText = "Nomor antrian " + customer.number + ", " + customer.name + ", silakan menuju loket";
        speak(voiceText);
        
        // Tampilkan data antrian yang tersisa
        showQueue();
        
        JOptionPane.showMessageDialog(this,
            "Panggilan Antrian:\nNomor: " + customer.number + "\nNama: " + customer.name,
            "Panggil Antrian",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Fitur tampilkan antrian (mirip dengan show_queue() di Python)
    private void showQueue() {
        // Clear listbox
        listModel.clear();
        
        // Tampilkan semua antrian
        if (queue.isEmpty()) {
            listModel.addElement("Tidak ada antrian");
        } else {
            for (Customer customer : queue) {
                listModel.addElement("Nomor: " + customer.number + " | Nama: " + customer.name);
            }
        }
        
        // Update status bar
        statusLabel.setText("Jumlah antrian: " + queue.size());
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new QueueSimulation().setVisible(true);
        });
    }
}