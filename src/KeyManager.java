import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * 密钥管理类，负责生成、存储和加载密钥
 */
public class KeyManager {
    
    /**
     * 生成AES对称密钥
     * @return 生成的AES密钥
     * @throws NoSuchAlgorithmException
     */
    public static SecretKey generateAESKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256); // 使用256位密钥
        return keyGenerator.generateKey();
    }
    
    /**
     * 生成RSA密钥对
     * @return 生成的RSA密钥对
     * @throws NoSuchAlgorithmException
     */
    public static KeyPair generateRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048); // 使用2048位密钥
        return keyPairGenerator.generateKeyPair();
    }
    
    /**
     * 保存对称密钥到文件
     * @param key 要保存的密钥
     * @param fileName 文件名
     * @throws IOException
     */
    public static void saveSecretKey(SecretKey key, String fileName) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            byte[] keyBytes = key.getEncoded();
            fos.write(keyBytes);
        }
    }
    
    /**
     * 从文件加载对称密钥
     * @param fileName 文件名
     * @param algorithm 算法名称
     * @return 加载的密钥
     * @throws IOException
     */
    public static SecretKey loadSecretKey(String fileName, String algorithm) throws IOException {
        try (FileInputStream fis = new FileInputStream(fileName)) {
            byte[] keyBytes = new byte[fis.available()];
            fis.read(keyBytes);
            return new SecretKeySpec(keyBytes, algorithm);
        }
    }
    
    /**
     * 保存公钥到文件
     * @param publicKey 要保存的公钥
     * @param fileName 文件名
     * @throws IOException
     */
    public static void savePublicKey(PublicKey publicKey, String fileName) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            byte[] keyBytes = publicKey.getEncoded();
            fos.write(keyBytes);
        }
    }
    
    /**
     * 从文件加载公钥
     * @param fileName 文件名
     * @param algorithm 算法名称
     * @return 加载的公钥
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeySpecException
     */
    public static PublicKey loadPublicKey(String fileName, String algorithm) 
            throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        try (FileInputStream fis = new FileInputStream(fileName)) {
            byte[] keyBytes = new byte[fis.available()];
            fis.read(keyBytes);
            
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
            return keyFactory.generatePublic(keySpec);
        }
    }
    
    /**
     * 保存私钥到文件
     * @param privateKey 要保存的私钥
     * @param fileName 文件名
     * @throws IOException
     */
    public static void savePrivateKey(PrivateKey privateKey, String fileName) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            byte[] keyBytes = privateKey.getEncoded();
            fos.write(keyBytes);
        }
    }
    
    /**
     * 从文件加载私钥
     * @param fileName 文件名
     * @param algorithm 算法名称
     * @return 加载的私钥
     * @throws IOException
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeySpecException
     */
    public static PrivateKey loadPrivateKey(String fileName, String algorithm) 
            throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        try (FileInputStream fis = new FileInputStream(fileName)) {
            byte[] keyBytes = new byte[fis.available()];
            fis.read(keyBytes);
            
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
            return keyFactory.generatePrivate(keySpec);
        }
    }
}