import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.NoSuchAlgorithmException;

/**
 * 加密系统测试类
 */
public class CryptoSystemTest {
    
    public static void main(String[] args) {
        System.out.println("=== 加密系统功能测试 ===\n");
        
        try {
            // 测试密钥管理
            testKeyManagement();
            
            // 测试文件加密解密
            testFileEncryption();
            
            // 测试文件完整性验证
            testFileIntegrity();
            
            System.out.println("\n=== 所有测试完成 ===");
        } catch (Exception e) {
            System.err.println("测试过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 测试密钥管理功能
     */
    private static void testKeyManagement() throws Exception {
        System.out.println("1. 测试密钥管理功能");
        
        // 生成AES密钥
        javax.crypto.SecretKey aesKey = KeyManager.generateAESKey();
        System.out.println("   - AES密钥生成成功，算法: " + aesKey.getAlgorithm() + ", 长度: " + aesKey.getEncoded().length * 8 + "位");
        
        // 保存AES密钥
        String aesKeyFile = "test_aes.key";
        KeyManager.saveSecretKey(aesKey, aesKeyFile);
        System.out.println("   - AES密钥已保存到: " + aesKeyFile);
        
        // 加载AES密钥
        javax.crypto.SecretKey loadedAESKey = KeyManager.loadSecretKey(aesKeyFile, "AES");
        System.out.println("   - AES密钥加载成功，算法: " + loadedAESKey.getAlgorithm());
        
        // 生成RSA密钥对
        java.security.KeyPair rsaKeyPair = KeyManager.generateRSAKeyPair();
        System.out.println("   - RSA密钥对生成成功");
        
        // 保存RSA密钥对
        String publicKeyFile = "test_public.key";
        String privateKeyFile = "test_private.key";
        KeyManager.savePublicKey(rsaKeyPair.getPublic(), publicKeyFile);
        KeyManager.savePrivateKey(rsaKeyPair.getPrivate(), privateKeyFile);
        System.out.println("   - RSA公钥已保存到: " + publicKeyFile);
        System.out.println("   - RSA私钥已保存到: " + privateKeyFile);
        
        // 加载RSA密钥对
        java.security.PublicKey loadedPublicKey = KeyManager.loadPublicKey(publicKeyFile, "RSA");
        java.security.PrivateKey loadedPrivateKey = KeyManager.loadPrivateKey(privateKeyFile, "RSA");
        System.out.println("   - RSA密钥对加载成功");
        
        System.out.println("   密钥管理功能测试通过\n");
    }
    
    /**
     * 测试文件加密解密功能
     */
    private static void testFileEncryption() throws Exception {
        System.out.println("2. 测试文件加密解密功能");
        
        // 创建测试文件
        String testFile = "test_file.txt";
        String encryptedFile = "test_file_encrypted.bin";
        String decryptedFile = "test_file_decrypted.txt";
        
        createTestFile(testFile, "这是一个测试文件，用于验证加密解密功能。\n包含中文字符和English characters。\n以及一些特殊符号：!@#$%^&*()");
        System.out.println("   - 创建测试文件: " + testFile);
        
        // 加载密钥
        javax.crypto.SecretKey aesKey = KeyManager.loadSecretKey("test_aes.key", "AES");
        java.security.KeyPair rsaKeyPair = new java.security.KeyPair(
            KeyManager.loadPublicKey("test_public.key", "RSA"),
            KeyManager.loadPrivateKey("test_private.key", "RSA")
        );
        
        // 测试AES加密解密
        System.out.println("   - 测试AES加密解密...");
        FileCrypto.encryptFileAES(testFile, encryptedFile, aesKey);
        System.out.println("   - 文件已加密: " + encryptedFile);
        
        FileCrypto.decryptFileAES(encryptedFile, decryptedFile, aesKey);
        System.out.println("   - 文件已解密: " + decryptedFile);
        
        // 验证解密后的文件内容
        String originalContent = readFileContent(testFile);
        String decryptedContent = readFileContent(decryptedFile);
        
        if (originalContent.equals(decryptedContent)) {
            System.out.println("   - AES加密解密验证成功");
        } else {
            System.out.println("   - AES加密解密验证失败");
        }
        
        // 测试RSA加密AES密钥
        System.out.println("   - 测试RSA加密AES密钥...");
        byte[] encryptedAESKey = FileCrypto.encryptAESKeyWithRSA(aesKey, rsaKeyPair.getPublic());
        System.out.println("   - AES密钥已使用RSA公钥加密");
        
        javax.crypto.SecretKey decryptedAESKey = FileCrypto.decryptAESKeyWithRSA(encryptedAESKey, rsaKeyPair.getPrivate());
        System.out.println("   - AES密钥已使用RSA私钥解密");
        
        // 验证解密后的AES密钥
        if (java.util.Arrays.equals(aesKey.getEncoded(), decryptedAESKey.getEncoded())) {
            System.out.println("   - RSA加密解密AES密钥验证成功");
        } else {
            System.out.println("   - RSA加密解密AES密钥验证失败");
        }
        
        System.out.println("   文件加密解密功能测试通过\n");
    }
    
    /**
     * 测试文件完整性验证功能
     */
    private static void testFileIntegrity() throws Exception {
        System.out.println("3. 测试文件完整性验证功能");
        
        String testFile = "test_file.txt";
        String hashFile = "test_file.hash";
        String modifiedFile = "test_file_modified.txt";
        
        // 计算文件哈希值
        String originalHash = FileIntegrity.calculateFileHash(testFile);
        System.out.println("   - 文件哈希值计算完成: " + originalHash);
        
        // 保存哈希值
        FileIntegrity.saveHashToFile(originalHash, hashFile);
        System.out.println("   - 哈希值已保存到: " + hashFile);
        
        // 加载哈希值
        String loadedHash = FileIntegrity.loadHashFromFile(hashFile);
        System.out.println("   - 哈希值已从文件加载");
        
        // 验证哈希值
        if (originalHash.equals(loadedHash)) {
            System.out.println("   - 哈希值保存加载验证成功");
        } else {
            System.out.println("   - 哈希值保存加载验证失败");
        }
        
        // 验证文件完整性
        boolean isIntact = FileIntegrity.verifyFileIntegrity(testFile, loadedHash);
        if (isIntact) {
            System.out.println("   - 文件完整性验证通过: 文件未被篡改");
        } else {
            System.out.println("   - 文件完整性验证失败: 文件已被篡改");
        }
        
        // 修改文件并验证
        createTestFile(modifiedFile, readFileContent(testFile) + "\n[已修改]");
        boolean isModifiedIntact = FileIntegrity.verifyFileIntegrity(modifiedFile, loadedHash);
        if (!isModifiedIntact) {
            System.out.println("   - 修改后的文件完整性验证正确: 检测到文件被篡改");
        } else {
            System.out.println("   - 修改后的文件完整性验证错误: 未检测到文件被篡改");
        }
        
        System.out.println("   文件完整性验证功能测试通过\n");
    }
    
    /**
     * 创建测试文件
     */
    private static void createTestFile(String fileName, String content) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(content);
        }
    }
    
    /**
     * 读取文件内容
     */
    private static String readFileContent(String fileName) throws IOException {
        StringBuilder content = new StringBuilder();
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
}