package Client;

import Server.BankService;
import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.text.DecimalFormat;

public class BankClientGUI extends JFrame {
    private BankService service;
    private String account;
    private JTextField txtAmount, txtFrom, txtTo, txtMessage;
    private JTextArea txtLog;

    // Dùng DecimalFormat để định dạng số tiền
    private final DecimalFormat moneyFormat = new DecimalFormat("#,### VND");

    public BankClientGUI() {
        setTitle("eBanking - Giao dịch tài khoản");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // ===== Kết nối server =====
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            service = (BankService) registry.lookup("BankService");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Không kết nối được server!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        account = JOptionPane.showInputDialog("Nhập số tài khoản:");
        try {
            if (!service.login(account)) {
                JOptionPane.showMessageDialog(this, "Tài khoản không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            service.registerCallback(account, new BankCallbackImpl());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ===== Panel nhập liệu =====
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblAmount = new JLabel("Số tiền:");
        JLabel lblFrom = new JLabel("Tài khoản gởi:");
        JLabel lblTo = new JLabel("Tài khoản nhận:");
        JLabel lblMsg = new JLabel("Nội dung chuyển:");

        txtAmount = new JTextField(15);
        txtFrom = new JTextField(15);
        txtFrom.setText(account);
        txtFrom.setEditable(false);
        txtTo = new JTextField(15);
        txtMessage = new JTextField(15);

        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(lblAmount, gbc);
        gbc.gridx = 1; gbc.gridy = 0; inputPanel.add(txtAmount, gbc);

        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(lblFrom, gbc);
        gbc.gridx = 1; gbc.gridy = 1; inputPanel.add(txtFrom, gbc);

        gbc.gridx = 0; gbc.gridy = 2; inputPanel.add(lblTo, gbc);
        gbc.gridx = 1; gbc.gridy = 2; inputPanel.add(txtTo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; inputPanel.add(lblMsg, gbc);
        gbc.gridx = 1; gbc.gridy = 3; inputPanel.add(txtMessage, gbc);

        // ===== Nút chức năng =====
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        JButton btnCheck = new JButton("Vấn tin");
        JButton btnDeposit = new JButton("Nạp tiền");
        JButton btnWithdraw = new JButton("Rút tiền");
        JButton btnTransfer = new JButton("Chuyển khoản");

        buttonPanel.add(btnCheck);
        buttonPanel.add(btnDeposit);
        buttonPanel.add(btnWithdraw);
        buttonPanel.add(btnTransfer);

        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 4; gbc.fill = GridBagConstraints.VERTICAL;
        inputPanel.add(buttonPanel, gbc);

        // ===== Khu vực log =====
        txtLog = new JTextArea(8, 40);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtLog.setBorder(BorderFactory.createTitledBorder("Lịch sử giao dịch"));
        JScrollPane scrollPane = new JScrollPane(txtLog);

        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ===== Sự kiện =====
        btnCheck.addActionListener(e -> checkBalance());
        btnDeposit.addActionListener(e -> deposit());
        btnWithdraw.addActionListener(e -> withdraw());
        btnTransfer.addActionListener(e -> transfer());

        setVisible(true);
    }

    // ======= Các hàm xử lý =======

    private void checkBalance() {
        try {
            double bal = service.getBalance(account);
            txtLog.append("Số dư hiện tại: " + moneyFormat.format(bal) + "\n");
        } catch (Exception e) {
            txtLog.append("Lỗi khi vấn tin tài khoản!\n");
        }
    }

    private void deposit() {
        try {
            double amt = Double.parseDouble(txtAmount.getText());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(this, "Số tiền phải > 0");
                return;
            }
            if (service.deposit(account, amt)) {
                double newBal = service.getBalance(account);
                txtLog.append("Đã nạp " + moneyFormat.format(amt)
                        + " | Số dư hiện tại: " + moneyFormat.format(newBal) + "\n");
                txtAmount.setText(""); // ✅ Xóa text sau khi nạp
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền hợp lệ!");
        } catch (Exception e) {
            txtLog.append("Lỗi khi nạp tiền!\n");
        }
    }

    private void withdraw() {
        try {
            double amt = Double.parseDouble(txtAmount.getText());
            if (amt <= 0) {
                JOptionPane.showMessageDialog(this, "Số tiền phải > 0");
                return;
            }
            if (service.withdraw(account, amt)) {
                double newBal = service.getBalance(account);
                txtLog.append("Đã rút " + moneyFormat.format(amt)
                        + " | Số dư hiện tại: " + moneyFormat.format(newBal) + "\n");
                txtAmount.setText(""); // ✅ Xóa text sau khi rút
            } else {
                JOptionPane.showMessageDialog(this, "Số dư không đủ!");
            }
        } catch (Exception e) {
            txtLog.append("Lỗi khi rút tiền!\n");
        }
    }

    private void transfer() {
        try {
            double amt = Double.parseDouble(txtAmount.getText());
            String to = txtTo.getText().trim();
            String msg = txtMessage.getText().trim();

            if (to.isEmpty() || amt <= 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin!");
                return;
            }

            if (service.transfer(account, to, amt)) {
                double newBal = service.getBalance(account);
                txtLog.append("Đã chuyển " + moneyFormat.format(amt)
                        + " cho " + to + " | Nội dung: " + msg
                        + " | Số dư còn lại: " + moneyFormat.format(newBal) + "\n");
                txtAmount.setText(""); // ✅ Xóa text sau khi chuyển
                txtTo.setText("");
                txtMessage.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Không thể chuyển khoản!");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền hợp lệ!");
        } catch (Exception e) {
            txtLog.append("Lỗi khi chuyển khoản!\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BankClientGUI::new);
    }
}
