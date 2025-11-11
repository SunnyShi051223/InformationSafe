import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.*;
import java.security.spec.AlgorithmParameterSpec;

/**
 * 文件加密解密类，负责文件的加密和解密操作
 */
public class FileCrypto {
    
    private static final String AES_TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final String AES_ALGORITHM = "AES";
    private static final int IV_LENGTH = 16; // AES块大小
    
    /**
     * 使用AES算法加密文件
     * @param inputFile 输入文件路径
     * @param outputFile 输出文件路径
     * @param key 加密密钥
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws NoSuchPaddingException
     * @throws InvalidKeyException
     * @throws InvalidAlgorithmParameterException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     */
    public static void encryptFileAES(String inputFile, String outputFile, SecretKey key) 
            throws IOException, NoSuchAlgorithmException, NoSuchPaddingException, 
                   InvalidKeyException, InvalidAlgorithmParameterException, 
                   IllegalBlockSizeException, BadPaddingException {
        
        // 创建加密器
        Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
        
        // 生成随机IV
        byte[] iv = new byte[IV_LENGTH];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        
        // 初始化加密器
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        
        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile);
             CipherOutputStream cos = new CipherOutputStream(fos, cipher)) {
            
            // 先写入IV
            fos.write(iv);
            
            // 加密文件内容
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                cos.write(buffer, 0, bytesRead);
            }
        }
    }
    
    /**
     * 使用AES算法解密文件
     * @param inputFile 输入文件路径
     * @param outputFile 输出文件路径
     * @param key 解密密钥
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws NoSuchPaddingException
     * @throws InvalidKeyException
     * @throws InvalidAlgorithmParameterException
     * @throws IllegalBlockSizeException
     * @throws BadPaddingException
     */
    public static void decryptFileAES(String inputFile, String outputFile, SecretKey key) 
            throws IOException, NoSuchAlgorithmException, NoSuchPaddingException, 
                   InvalidKeyException, InvalidAlgorithmParameterException, 
                   IllegalBlockSizeException, BadPaddingException {
        
        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {
            
            // 读取IV
            byte[] iv = new byte[IV_LENGTH];
            fis.read(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            
            // 创建解密器
            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
            
            // 解密文件内容
            try (CipherInputStream cis = new CipherInputStream(fis, cipher)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = cis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
        }
    }
    
    /**
     * 使用RSA公钥加密AES密钥
     * @param aesKey AES密钥
     * @param publicKey RSA公钥
     * @return 加密后的AES密钥
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws BadPaddingException
     * @throws IllegalBlockSizeException
     */
    public static byte[] encryptAESKeyWithRSA(SecretKey aesKey, PublicKey publicKey) 
            throws NoSuchPaddingException, NoSuchAlgorithmException, 
                   InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return cipher.doFinal(aesKey.getEncoded());
    }
    
    /**
     * 使用RSA私钥解密AES密钥
     * @param encryptedAESKey 加密的AES密钥
     * @param privateKey RSA私钥
     * @return 解密后的AES密钥
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws BadPaddingException
     * @throws IllegalBlockSizeException
     */
    public static SecretKey decryptAESKeyWithRSA(byte[] encryptedAESKey, PrivateKey privateKey) 
            throws NoSuchPaddingException, NoSuchAlgorithmException, 
                   InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] decryptedKeyBytes = cipher.doFinal(encryptedAESKey);
        
        return new SecretKeySpec(decryptedKeyBytes, AES_ALGORITHM);
    }
}