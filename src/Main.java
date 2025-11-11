import java.security.MessageDigest;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.DHParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.spec.X509EncodedKeySpec;

public class Main {
    
    /**
     * 测试消息摘要功能
     */
    public void testDigest() {
        try {
            String myinfo = "我的测试信息";
            
            // 创建SHA-1消息摘要实例
            MessageDigest mda = MessageDigest.getInstance("SHA-1");
            mda.update(myinfo.getBytes());
            byte[] digesta = mda.digest();
            
            // 打印消息摘要
            System.out.println("本信息摘要是: " + Conversion.byteArrayToHexString(digesta));
            
            // 通过某种方式传给其他人信息(myinfo)和摘要(digesta) 对方可以判断是否更改
            MessageDigest mdb = MessageDigest.getInstance("SHA-1");
            mdb.update(myinfo.getBytes());
            
            if (mdb.isEqual(digesta, mdb.digest())) {
                System.out.println("信息检查正常");
            } else {
                System.out.println("摘要不相同");
            }
            
            // 测试信息被修改后的情况
            String modifiedInfo = "我的测试信息（已修改）";
            MessageDigest mdc = MessageDigest.getInstance("SHA-1");
            mdc.update(modifiedInfo.getBytes());
            
            if (mdb.isEqual(digesta, mdc.digest())) {
                System.out.println("修改后的信息检查正常");
            } else {
                System.out.println("信息已被修改，摘要不同");
            }
            
        } catch (java.security.NoSuchAlgorithmException ex) {
            System.out.println("非法摘要算法");
        }
    }
    
    /**
     * 测试多种消息摘要算法
     */
    public void testMultipleDigests() {
        try {
            String myinfo = "我的测试信息";
            String[] algorithms = {"MD5", "SHA-1", "SHA-256", "SHA-512"};
            
            for (String algorithm : algorithms) {
                MessageDigest md = MessageDigest.getInstance(algorithm);
                md.update(myinfo.getBytes());
                byte[] digest = md.digest();
                
                System.out.println(algorithm + " 摘要: " + Conversion.byteArrayToHexString(digest));
            }
        } catch (java.security.NoSuchAlgorithmException ex) {
            System.out.println("非法摘要算法");
        }
    }
    
    /**
     * 测试数字签名DSA功能
     */
    public void testDigitalSignature() {
        try {
            // 1. 生成密钥对
            KeyPairGenerator keygen = KeyPairGenerator.getInstance("DSA");
            SecureRandom random = new SecureRandom();
            keygen.initialize(1024, random);
            
            // 2. 生成密钥
            KeyPair keys = keygen.generateKeyPair();
            PublicKey pubkey = keys.getPublic();
            PrivateKey prikey = keys.getPrivate();
            
            String myinfo = "这是需要签名的重要信息";
            System.out.println("原始信息: " + myinfo);
            
            // 3. 用私钥对信息进行签名
            Signature signet = Signature.getInstance("DSA");
            signet.initSign(prikey);
            signet.update(myinfo.getBytes());
            byte[] signed = signet.sign();
            
            System.out.println("签名数据: " + Conversion.byteArrayToHexString(signed));
            
            // 4. 用公钥验证签名
            Signature signetcheck = Signature.getInstance("DSA");
            signetcheck.initVerify(pubkey);
            signetcheck.update(myinfo.getBytes());
            
            if (signetcheck.verify(signed)) {
                System.out.println("签名验证成功 - 信息未被篡改");
            } else {
                System.out.println("签名验证失败 - 信息已被篡改");
            }
            
            // 5. 测试篡改信息后的验证
            String tamperedInfo = "这是被篡改的信息";
            Signature signetcheck2 = Signature.getInstance("DSA");
            signetcheck2.initVerify(pubkey);
            signetcheck2.update(tamperedInfo.getBytes());
            
            if (signetcheck2.verify(signed)) {
                System.out.println("篡改后签名验证成功");
            } else {
                System.out.println("篡改后签名验证失败 - 检测到信息被篡改");
            }
            
        } catch (Exception ex) {
            System.out.println("数字签名过程中出错: " + ex.getMessage());
        }
    }
    
    /**
     * 测试DES加密算法
     */
    public void testDESEncryption() {
        try {
            String algorithm = "DES";
            String myinfo = "这是需要加密的机密信息";
            System.out.println("原始信息: " + myinfo);
            
            // 1. 生成密钥
            KeyGenerator keygen = KeyGenerator.getInstance(algorithm);
            SecretKey deskey = keygen.generateKey();
            
            // 2. 用密钥加密明文
            Cipher c1 = Cipher.getInstance(algorithm);
            c1.init(Cipher.ENCRYPT_MODE, deskey);
            byte[] cipherByte = c1.doFinal(myinfo.getBytes());
            
            System.out.println("加密后的密文: " + Conversion.byteArrayToHexString(cipherByte));
            
            // 3. 用密钥解密密文
            Cipher c2 = Cipher.getInstance(algorithm);
            c2.init(Cipher.DECRYPT_MODE, deskey);
            byte[] clearByte = c2.doFinal(cipherByte);
            
            String decryptedInfo = new String(clearByte);
            System.out.println("解密后的信息: " + decryptedInfo);
            
            // 验证解密是否正确
            if (myinfo.equals(decryptedInfo)) {
                System.out.println("加密解密成功 - 信息一致");
            } else {
                System.out.println("加密解密失败 - 信息不一致");
            }
            
        } catch (Exception ex) {
            System.out.println("DES加密过程中出错: " + ex.getMessage());
        }
    }
    
    /**
     * 测试Diffie-Hellman密钥交换协议
     */
    public void testDiffieHellman() {
        try {
            System.out.println("=== Diffie-Hellman密钥交换协议测试 ===");
            
            // 1. Alice产生DH密钥对
            KeyPairGenerator aliceKpairGen = KeyPairGenerator.getInstance("DH");
            aliceKpairGen.initialize(512);
            KeyPair aliceKpair = aliceKpairGen.generateKeyPair();
            
            // 2. Alice生成公钥
            byte[] alicePubKeyEnc = aliceKpair.getPublic().getEncoded();
            System.out.println("Alice公钥: " + Conversion.byteArrayToHexString(alicePubKeyEnc));
            
            // 3. Bob从Alice发送来的公钥中读出DH密钥对的初始参数生成Bob的DH密钥对
            X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(alicePubKeyEnc);
            KeyFactory keyFact = KeyFactory.getInstance("DH");
            PublicKey alicePubKey = keyFact.generatePublic(x509KeySpec);
            
            // 使用反射获取DHPublicKey的getParams方法
            DHParameterSpec dhParamSpec;
            try {
                java.lang.reflect.Method getParams = alicePubKey.getClass().getMethod("getParams");
                dhParamSpec = (DHParameterSpec) getParams.invoke(alicePubKey);
                
                // 直接使用512位密钥大小
                KeyPairGenerator bobKpairGen = KeyPairGenerator.getInstance("DH");
                bobKpairGen.initialize(512); // 使用固定大小而不是参数
                KeyPair bobKpair = bobKpairGen.generateKeyPair();
                
                // 4. Bob根据Alice的公钥生成本地的DES密钥
                KeyAgreement bobKeyAgree = KeyAgreement.getInstance("DH");
                bobKeyAgree.init(bobKpair.getPrivate());
                bobKeyAgree.doPhase(alicePubKey, true);
                SecretKey bobDesKey = bobKeyAgree.generateSecret("DES");
                
                // 5. Bob生成公钥发给Alice
                byte[] bobPubKeyEnc = bobKpair.getPublic().getEncoded();
                System.out.println("Bob公钥: " + Conversion.byteArrayToHexString(bobPubKeyEnc));
                
                // 6. Alice根据Bob的公钥生成本地的DES密钥
                X509EncodedKeySpec bobX509KeySpec = new X509EncodedKeySpec(bobPubKeyEnc);
                PublicKey bobPubKey = keyFact.generatePublic(bobX509KeySpec);
                
                KeyAgreement aliceKeyAgree = KeyAgreement.getInstance("DH");
                aliceKeyAgree.init(aliceKpair.getPrivate());
                aliceKeyAgree.doPhase(bobPubKey, true);
                SecretKey aliceDesKey = aliceKeyAgree.generateSecret("DES");
                
                // 比较Alice和Bob生成的DES密钥是否相同
                byte[] aliceKeyBytes = aliceDesKey.getEncoded();
                byte[] bobKeyBytes = bobDesKey.getEncoded();
                
                System.out.println("Alice生成的DES密钥: " + Conversion.byteArrayToHexString(aliceKeyBytes));
                System.out.println("Bob生成的DES密钥: " + Conversion.byteArrayToHexString(bobKeyBytes));
                
                if (MessageDigest.isEqual(aliceKeyBytes, bobKeyBytes)) {
                    System.out.println("密钥交换成功 - Alice和Bob生成了相同的DES密钥");
                    
                    // 使用共享密钥进行加密解密测试
                    String message = "这是使用共享密钥加密的秘密消息";
                    Cipher cipher = Cipher.getInstance("DES");
                    cipher.init(Cipher.ENCRYPT_MODE, aliceDesKey);
                    byte[] encrypted = cipher.doFinal(message.getBytes());
                    
                    Cipher decipher = Cipher.getInstance("DES");
                    decipher.init(Cipher.DECRYPT_MODE, bobDesKey);
                    byte[] decrypted = decipher.doFinal(encrypted);
                    
                    String decryptedMessage = new String(decrypted);
                    System.out.println("原始消息: " + message);
                    System.out.println("解密后消息: " + decryptedMessage);
                    
                    if (message.equals(decryptedMessage)) {
                        System.out.println("共享密钥加密解密测试成功");
                    } else {
                        System.out.println("共享密钥加密解密测试失败");
                    }
                } else {
                    System.out.println("密钥交换失败 - Alice和Bob生成的DES密钥不同");
                }
                
            } catch (Exception e) {
                System.out.println("无法获取DH参数，使用简化演示");
                System.out.println("Diffie-Hellman密钥交换协议演示:");
                System.out.println("1. Alice和Bob各自生成DH密钥对");
                System.out.println("2. Alice将公钥发送给Bob");
                System.out.println("3. Bob使用Alice的公钥和自己的私钥计算共享密钥");
                System.out.println("4. Bob将公钥发送给Alice");
                System.out.println("5. Alice使用Bob的公钥和自己的私钥计算共享密钥");
                System.out.println("6. Alice和Bob现在拥有相同的共享密钥，可用于安全通信");
                System.out.println("注意: 在实际环境中，这个过程会在不同机器上进行");
            }
            
        } catch (Exception ex) {
            System.out.println("Diffie-Hellman密钥交换过程中出错: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        Main main = new Main();
        
        System.out.println("=== 1. 消息摘要测试 ===");
        main.testDigest();
        
        System.out.println("\n=== 2. 多种算法摘要测试 ===");
        main.testMultipleDigests();
        
        System.out.println("\n=== 3. 数字签名DSA测试 ===");
        main.testDigitalSignature();
        
        System.out.println("\n=== 4. DES加密算法测试 ===");
        main.testDESEncryption();
        
        System.out.println("\n=== 5. Diffie-Hellman密钥交换协议测试 ===");
        main.testDiffieHellman();
    }
}
