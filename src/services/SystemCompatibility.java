/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;
import java.nio.charset.Charset;
/**
 *
 * @author samsung
 */
public class SystemCompatibility {
    
    public static void checkSystemCompatibility() {
        System.out.println("=== SYSTEM COMPATIBILITY CHECK ===");
        
        // Check Java version
        String javaVersion = System.getProperty("java.version");
        System.out.println("Java Version: " + javaVersion);
        
        // Check default encoding
        String defaultEncoding = System.getProperty("file.encoding");
        System.out.println("Default Encoding: " + defaultEncoding);
        
        // Check default charset
        Charset defaultCharset = Charset.defaultCharset();
        System.out.println("Default Charset: " + defaultCharset);
        
        // Check available charsets
        System.out.println("Available Charsets: " + Charset.availableCharsets().keySet());
        
        // Check temp directory
        String tempDir = System.getProperty("java.io.tmpdir");
        System.out.println("Temp Directory: " + tempDir);
        
        // Check OS
        String osName = System.getProperty("os.name");
        String osArch = System.getProperty("os.arch");
        System.out.println("OS: " + osName + " (" + osArch + ")");
        
        // Test string encoding consistency
        testStringEncoding();
    }
    
    private static void testStringEncoding() {
        String testString = "Ighiour@2025@";
        
        try {
            byte[] utf8Bytes = testString.getBytes("UTF-8");
            byte[] defaultBytes = testString.getBytes();
            
            System.out.println("String encoding test:");
            System.out.println("Original: " + testString);
            System.out.println("UTF-8 bytes: " + java.util.Arrays.toString(utf8Bytes));
            System.out.println("Default bytes: " + java.util.Arrays.toString(defaultBytes));
            System.out.println("Arrays equal: " + java.util.Arrays.equals(utf8Bytes, defaultBytes));
            
        } catch (Exception e) {
            System.out.println("Encoding test error: " + e.getMessage());
        }
    }
}
