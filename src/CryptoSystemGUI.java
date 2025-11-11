import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.security.NoSuchAlgorithmException;

/**
 * 加密系统的图形用户界面
 */
public class CryptoSystemGUI extends JFrame {
    
    private JTextField inputFileField;
    private JTextField outputFileField;
    private JTextField keyFileField;
    private JTextArea logArea;
    private JScrollPane scrollPane;
    private JButton browseInputButton;
    private JButton browseOutputButton;
    private JButton browseKeyButton;
    private JButton generateKeyButton;
    private JButton encryptButton;
    private JButton decryptButton;
    private JButton verifyButton;
    private JComboBox<String> algorithmComboBox;
    
    public CryptoSystemGUI() {
        setTitle("文件加密系统");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        initComponents();
        layoutComponents();
    }
    
    private void initComponents() {
        // 初始化组件
        inputFileField = new JTextField(30);
        outputFileField = new JTextField(30);
        keyFileField = new JTextField(30);
        logArea = new JTextArea(10, 40);
        logArea.setEditable(false);
        scrollPane = new JScrollPane(logArea);
        
        browseInputButton = new JButton("浏览...");
        browseOutputButton = new JButton("浏览...");
        browseKeyButton = new JButton("浏览...");
        generateKeyButton = new JButton("生成密钥");
        encryptButton = new JButton("加密文件");
        decryptButton = new JButton("解密文件");
        verifyButton = new JButton("验证文件完整性");
        
        algorithmComboBox = new JComboBox<>(new String[]{"AES", "AES+RSA"});
        
        // 添加事件监听器
        browseInputButton.addActionListener(new BrowseFileListener(inputFileField, "选择要加密/解密的文件"));
        browseOutputButton.addActionListener(new BrowseFileListener(outputFileField, "选择输出文件路径"));
        browseKeyButton.addActionListener(new BrowseFileListener(keyFileField, "选择密钥文件"));
        
        generateKeyButton.addActionListener(e -> generateKey());
        encryptButton.addActionListener(e -> encryptFile());
        decryptButton.addActionListener(e -> decryptFile());
        verifyButton.addActionListener(e -> verifyFile());
    }
    
    private void layoutComponents() {
        // 顶部面板 - 文件选择
        JPanel filePanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        filePanel.add(new JLabel("输入文件:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        filePanel.add(inputFileField, gbc);
        
        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        filePanel.add(browseInputButton, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 1;
        filePanel.add(new JLabel("输出文件:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        filePanel.add(outputFileField, gbc);
        
        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        filePanel.add(browseOutputButton, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        filePanel.add(new JLabel("密钥文件:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        filePanel.add(keyFileField, gbc);
        
        gbc.gridx = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        filePanel.add(browseKeyButton, gbc);
        
        // 中间面板 - 操作按钮
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(new JLabel("加密算法:"));
        buttonPanel.add(algorithmComboBox);
        buttonPanel.add(generateKeyButton);
        buttonPanel.add(encryptButton);
        buttonPanel.add(decryptButton);
        buttonPanel.add(verifyButton);
        
        // 底部面板 - 日志区域
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.add(new JLabel("操作日志:"), BorderLayout.NORTH);
        logPanel.add(scrollPane, BorderLayout.CENTER);
        
        // 添加到主窗口
        add(filePanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(logPanel, BorderLayout.SOUTH);
    }
    
    private void logMessage(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }
    
    private void generateKey() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("保存密钥文件");
            fileChooser.setFileFilter(new FileNameExtensionFilter("密钥文件 (*.key)", "key"));
            
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String keyFile = fileChooser.getSelectedFile().getAbsolutePath();
                if (!keyFile.endsWith(".key")) {
                    keyFile += ".key";
                }
                
                String algorithm = (String) algorithmComboBox.getSelectedItem();
                
                if (algorithm.equals("AES")) {
                    // 生成AES密钥
                    javax.crypto.SecretKey key = KeyManager.generateAESKey();
                    KeyManager.saveSecretKey(key, keyFile);
                    logMessage("AES密钥已生成并保存到: " + keyFile);
                } else if (algorithm.equals("AES+RSA")) {
                    // 生成RSA密钥对和AES密钥
                    java.security.KeyPair rsaKeyPair = KeyManager.generateRSAKeyPair();
                    javax.crypto.SecretKey aesKey = KeyManager.generateAESKey();
                    
                    // 保存密钥
                    String publicKeyFile = keyFile.replace(".key", "_public.key");
                    String privateKeyFile = keyFile.replace(".key", "_private.key");
                    String aesKeyFile = keyFile.replace(".key", "_aes.key");
                    
                    KeyManager.savePublicKey(rsaKeyPair.getPublic(), publicKeyFile);
                    KeyManager.savePrivateKey(rsaKeyPair.getPrivate(), privateKeyFile);
                    KeyManager.saveSecretKey(aesKey, aesKeyFile);
                    
                    logMessage("RSA公钥已保存到: " + publicKeyFile);
                    logMessage("RSA私钥已保存到: " + privateKeyFile);
                    logMessage("AES密钥已保存到: " + aesKeyFile);
                }
                
                keyFileField.setText(keyFile);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "生成密钥时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            logMessage("生成密钥失败: " + ex.getMessage());
        }
    }
    
    private void encryptFile() {
        try {
            String inputFile = inputFileField.getText();
            String outputFile = outputFileField.getText();
            String keyFile = keyFileField.getText();
            String algorithm = (String) algorithmComboBox.getSelectedItem();
            
            if (inputFile.isEmpty() || outputFile.isEmpty() || keyFile.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请选择输入文件、输出文件和密钥文件", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (algorithm.equals("AES")) {
                // 使用AES加密
                javax.crypto.SecretKey key = KeyManager.loadSecretKey(keyFile, "AES");
                FileCrypto.encryptFileAES(inputFile, outputFile, key);
                
                // 计算并保存文件哈希值
                String hash = FileIntegrity.calculateFileHash(outputFile);
                String hashFile = outputFile + ".hash";
                FileIntegrity.saveHashToFile(hash, hashFile);
                
                logMessage("文件已使用AES加密并保存到: " + outputFile);
                logMessage("文件哈希值已保存到: " + hashFile);
            } else if (algorithm.equals("AES+RSA")) {
                // 使用AES+RSA加密
                String publicKeyFile = keyFile.replace(".key", "_public.key");
                String aesKeyFile = keyFile.replace(".key", "_aes.key");
                
                java.security.PublicKey publicKey = KeyManager.loadPublicKey(publicKeyFile, "RSA");
                javax.crypto.SecretKey aesKey = KeyManager.loadSecretKey(aesKeyFile, "AES");
                
                // 使用RSA加密AES密钥
                byte[] encryptedAESKey = FileCrypto.encryptAESKeyWithRSA(aesKey, publicKey);
                
                // 保存加密的AES密钥
                String encryptedKeyFile = outputFile + ".enckey";
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(encryptedKeyFile)) {
                    fos.write(encryptedAESKey);
                }
                
                // 使用AES加密文件
                FileCrypto.encryptFileAES(inputFile, outputFile, aesKey);
                
                // 计算并保存文件哈希值
                String hash = FileIntegrity.calculateFileHash(outputFile);
                String hashFile = outputFile + ".hash";
                FileIntegrity.saveHashToFile(hash, hashFile);
                
                logMessage("文件已使用AES加密并保存到: " + outputFile);
                logMessage("AES密钥已使用RSA加密并保存到: " + encryptedKeyFile);
                logMessage("文件哈希值已保存到: " + hashFile);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加密文件时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            logMessage("加密文件失败: " + ex.getMessage());
        }
    }
    
    private void decryptFile() {
        try {
            String inputFile = inputFileField.getText();
            String outputFile = outputFileField.getText();
            String keyFile = keyFileField.getText();
            String algorithm = (String) algorithmComboBox.getSelectedItem();
            
            if (inputFile.isEmpty() || outputFile.isEmpty() || keyFile.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请选择输入文件、输出文件和密钥文件", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (algorithm.equals("AES")) {
                // 使用AES解密
                javax.crypto.SecretKey key = KeyManager.loadSecretKey(keyFile, "AES");
                FileCrypto.decryptFileAES(inputFile, outputFile, key);
                
                logMessage("文件已使用AES解密并保存到: " + outputFile);
            } else if (algorithm.equals("AES+RSA")) {
                // 使用AES+RSA解密
                String privateKeyFile = keyFile.replace(".key", "_private.key");
                String encryptedKeyFile = inputFile + ".enckey";
                
                java.security.PrivateKey privateKey = KeyManager.loadPrivateKey(privateKeyFile, "RSA");
                
                // 读取加密的AES密钥
                byte[] encryptedAESKey;
                try (java.io.FileInputStream fis = new java.io.FileInputStream(encryptedKeyFile)) {
                    encryptedAESKey = new byte[fis.available()];
                    fis.read(encryptedAESKey);
                }
                
                // 使用RSA解密AES密钥
                javax.crypto.SecretKey aesKey = FileCrypto.decryptAESKeyWithRSA(encryptedAESKey, privateKey);
                
                // 使用AES解密文件
                FileCrypto.decryptFileAES(inputFile, outputFile, aesKey);
                
                logMessage("文件已使用AES解密并保存到: " + outputFile);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "解密文件时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            logMessage("解密文件失败: " + ex.getMessage());
        }
    }
    
    private void verifyFile() {
        try {
            String inputFile = inputFileField.getText();
            
            if (inputFile.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请选择要验证的文件", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 查找哈希文件
            String hashFile = inputFile + ".hash";
            File file = new File(hashFile);
            
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "找不到对应的哈希文件: " + hashFile, "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // 加载预期哈希值
            String expectedHash = FileIntegrity.loadHashFromFile(hashFile);
            
            // 计算实际哈希值
            String actualHash = FileIntegrity.calculateFileHash(inputFile);
            
            // 比较哈希值
            if (expectedHash.equals(actualHash)) {
                logMessage("文件完整性验证成功: 文件未被篡改");
                JOptionPane.showMessageDialog(this, "文件完整性验证成功: 文件未被篡改", "验证结果", JOptionPane.INFORMATION_MESSAGE);
            } else {
                logMessage("文件完整性验证失败: 文件已被篡改");
                logMessage("预期哈希值: " + expectedHash);
                logMessage("实际哈希值: " + actualHash);
                JOptionPane.showMessageDialog(this, "文件完整性验证失败: 文件已被篡改", "验证结果", JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "验证文件时出错: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            logMessage("验证文件失败: " + ex.getMessage());
        }
    }
    
    private class BrowseFileListener implements ActionListener {
        private JTextField textField;
        private String dialogTitle;
        private boolean isSaveDialog = false;
        
        public BrowseFileListener(JTextField textField, String dialogTitle) {
            this.textField = textField;
            this.dialogTitle = dialogTitle;
        }
        
        public BrowseFileListener(JTextField textField, String dialogTitle, boolean isSaveDialog) {
            this.textField = textField;
            this.dialogTitle = dialogTitle;
            this.isSaveDialog = isSaveDialog;
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle(dialogTitle);
            
            int result;
            if (isSaveDialog) {
                result = fileChooser.showSaveDialog(CryptoSystemGUI.this);
            } else {
                result = fileChooser.showOpenDialog(CryptoSystemGUI.this);
            }
            
            if (result == JFileChooser.APPROVE_OPTION) {
                textField.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // 设置系统外观
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            CryptoSystemGUI gui = new CryptoSystemGUI();
            gui.setVisible(true);
        });
    }
}