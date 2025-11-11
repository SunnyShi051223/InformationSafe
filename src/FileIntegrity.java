import java.io.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 文件完整性验证类，负责计算和验证文件的哈希值
 */
public class FileIntegrity {
    
    /**
     * 计算文件的SHA-256哈希值
     * @param filePath 文件路径
     * @return 文件的SHA-256哈希值
     * @throws NoSuchAlgorithmException
     * @throws IOException
     */
    public static String calculateFileHash(String filePath) throws NoSuchAlgorithmException, IOException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        
        try (FileInputStream fis = new FileInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        
        byte[] hashBytes = digest.digest();
        return Conversion.byteArrayToHexString(hashBytes);
    }
    
    /**
     * 验证文件的完整性
     * @param filePath 文件路径
     * @param expectedHash 预期的哈希值
     * @return 如果文件完整返回true，否则返回false
     * @throws NoSuchAlgorithmException
     * @throws IOException
     */
    public static boolean verifyFileIntegrity(String filePath, String expectedHash) 
            throws NoSuchAlgorithmException, IOException {
        String actualHash = calculateFileHash(filePath);
        return actualHash.equals(expectedHash);
    }
    
    /**
     * 保存文件哈希值到文件
     * @param hash 哈希值
     * @param hashFile 哈希文件路径
     * @throws IOException
     */
    public static void saveHashToFile(String hash, String hashFile) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(hashFile))) {
            writer.println(hash);
        }
    }
    
    /**
     * 从文件加载哈希值
     * @param hashFile 哈希文件路径
     * @return 哈希值
     * @throws IOException
     */
    public static String loadHashFromFile(String hashFile) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(hashFile))) {
            return reader.readLine();
        }
    }
    
    /**
     * 生成包含文件内容和哈希值的完整文件
     * @param contentFile 原始内容文件路径
     * @param outputFile 输出文件路径
     * @throws NoSuchAlgorithmException
     * @throws IOException
     */
    public static void createFileWithHash(String contentFile, String outputFile) 
            throws NoSuchAlgorithmException, IOException {
        
        // 计算原始文件的哈希值
        String fileHash = calculateFileHash(contentFile);
        
        try (FileOutputStream fos = new FileOutputStream(outputFile);
             FileInputStream fis = new FileInputStream(contentFile)) {
            
            // 先写入哈希值长度和哈希值
            byte[] hashBytes = fileHash.getBytes();
            fos.write(hashBytes.length);
            fos.write(hashBytes);
            
            // 然后写入原始文件内容
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }
    
    /**
     * 从包含哈希值的文件中提取内容并验证完整性
     * @param inputFile 输入文件路径
     * @param outputFile 输出文件路径
     * @return 如果文件完整返回true，否则返回false
     * @throws NoSuchAlgorithmException
     * @throws IOException
     */
    public static boolean extractAndVerifyFile(String inputFile, String outputFile) 
            throws NoSuchAlgorithmException, IOException {
        
        try (FileInputStream fis = new FileInputStream(inputFile)) {
            
            // 读取哈希值长度
            int hashLength = fis.read();
            
            // 读取哈希值
            byte[] hashBytes = new byte[hashLength];
            fis.read(hashBytes);
            String expectedHash = new String(hashBytes);
            
            // 读取文件内容并保存到临时文件
            File tempFile = File.createTempFile("temp", ".tmp");
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                }
            }
            
            // 计算临时文件的哈希值
            String actualHash = calculateFileHash(tempFile.getAbsolutePath());
            
            // 验证哈希值
            boolean isIntact = actualHash.equals(expectedHash);
            
            if (isIntact) {
                // 如果文件完整，将内容复制到输出文件
                try (FileInputStream tempFis = new FileInputStream(tempFile);
                     FileOutputStream fos = new FileOutputStream(outputFile)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = tempFis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
            }
            
            // 删除临时文件
            tempFile.delete();
            
            return isIntact;
        }
    }
}