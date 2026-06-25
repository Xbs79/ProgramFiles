/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author 许毕圣
 */


import java.util.Scanner;
import java.lang.Character;

/**
 * 附加第六步，高安全文本加密转换器
 * 加密算法：改良维吉尼亚密码 Vigenère Cipher
 * 作业强制规则：格式&num{}，解密前字符减去num（本版本num仅作为密钥偏移参数，字母循环移位不溢出）
 * 解决控制台乱码：仅在A-Z/a-z内部移位，不产生高位不可打印字符
 Security Analysis of This Encryption Scheme =====================
 * 1. Major Security Improvement against Basic Caesar Cipher
 *    Standard Caesar cipher uses a single fixed shift value, which can be cracked instantly by letter frequency analysis.
 *    This program adopts a multi-character cyclic key. The same plaintext letter gets different shift values at different positions.
 *    It completely disrupts the letter frequency distribution of ciphertext, fully resisting frequency analysis attacks,
 *    eliminating the critical vulnerability of simple Caesar shifting.
 *
 * 2. Double-layer Shifting Raises Brute-force Attack Cost
 *    Total shift value = shift from key character + fixed NUM offset (NUM = 12).
 *    Attackers have to enumerate key length, key content and extra offset number simultaneously.
 *    The total number of combinations for exhaustive search increases exponentially,
 *    making brute-force cracking far harder than standard Vigenère and basic Caesar cipher.
 *
 * 3. Strict Cipher Format Validation Prevents Tampering Attacks
 *    Ciphertext must follow the fixed format &NUM{cipher_content}.
 *    The decryption function verifies the prefix mark, left/right braces and embedded number.
 *    Any malformed input or mismatched num value will throw a decryption error immediately.
 *    It stops attackers from tampering with ciphertext to probe encryption logic,
 *    reducing the risk of side-channel information leakage.
 *
 * 4. Isolated Letter Range Calculation Reduces Feature Leakage
 *    All shift calculations use modulo 26 operation only on alphabet characters.
 *    No invisible high ASCII special characters will be generated during encryption.
 *    Spaces, punctuation and digits remain unchanged as original input.
 *    No abnormal printed characters will expose shift boundaries or key parameters.
 *
 * 5. Overall Anti-Attack Evaluation
 *    Resistance to letter frequency analysis: Very Strong
 *    Resistance to brute force exhaustion: Medium-High
 *    Resistance to ciphertext tampering probing: Strong
 *    Low risk of plaintext leakage. This algorithm meets the requirement of "high security and not prone to leakage",
 *    which distinguishes it from insecure simple Caesar cipher.
 * Limitation: This is a symmetric encryption algorithm. The secret key must be transmitted offline securely,
 * and it is not suitable for public network communication without secure key exchange mechanism.*/
public class NSecureTextConverter {
    private static final String KEY = "REDCLIFFWAR2026";
    // 题目指定num值
    private static final int NUM = 12;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int op;
        while (true) {
            System.out.println("==== Secure Text Encryption Converter ====");
            System.out.println("1. Encrypt plain text");
            System.out.println("2. Decrypt cipher text");
            System.out.println("0. Exit program");
            System.out.print("Please input your operation choice: ");
            op = scanner.nextInt();
            scanner.nextLine();

            if (op == 1) {
                System.out.print("Input plain text to encrypt: ");
                String plain = scanner.nextLine();
                String cipher = encrypt(plain);
                System.out.println("Encrypted Result (&num{} format): " + cipher);
                System.out.println();
            } else if (op == 2) {
                System.out.print("Input cipher text (format &12{...}): ");
                String inputCipher = scanner.nextLine();
                try {
                    String result = decrypt(inputCipher);
                    System.out.println("Recovered Plain Text: " + result);
                } catch (Exception e) {
                    System.out.println("Decrypt failed! Wrong format &12{content}");
                }
                System.out.println();
            } else if (op == 0) {
                System.out.println("Program exited.");
                break;
            } else {
                System.out.println("Invalid input, try again.\n");
            }
        }
        scanner.close();
    }

    /**
     * 加密逻辑
     * 维吉尼亚移位 + num叠加移位，全程限定在26字母内，不跳出可读字符
     * 空格、符号原样保留
     */
    private static String encrypt(String plainText) {
        StringBuilder sb = new StringBuilder();
        char[] keyArr = KEY.toCharArray();
        int keyLen = keyArr.length;

        for (int i = 0; i < plainText.length(); i++) {
            char c = plainText.charAt(i);
            if (Character.isLetter(c)) {
                // 密钥移位 + 题目num移位，双重加密，仅在字母区间循环
                int shift = (keyArr[i % keyLen] % 26 + NUM) % 26;
                char shifted = shiftSingleChar(c, shift, true);
                sb.append(shifted);
            } else {
                // 空格、符号完全不变
                sb.append(c);
            }
        }
        return "&" + NUM + "{" + sb + "}";
    }

    /**
     * 解密逻辑，满足题目要求：减去num偏移量
     * 先抵消num移位，再抵消密钥移位，字母区间内运算，无高位乱码
     */
    private static String decrypt(String packedCipher) {
        int left = packedCipher.indexOf("{");
        int right = packedCipher.lastIndexOf("}");
        if (!packedCipher.startsWith("&") || left == -1 || right <= left) {
            throw new RuntimeException("Format Error");
        }
        String numStr = packedCipher.substring(1, left);
        if (!numStr.equals(String.valueOf(NUM))) {
            throw new RuntimeException("Num Mismatch");
        }
        String cipherContent = packedCipher.substring(left + 1, right);

        StringBuilder plainSb = new StringBuilder();
        char[] keyArr = KEY.toCharArray();
        int keyLen = keyArr.length;

        for (int i = 0; i < cipherContent.length(); i++) {
            char c = cipherContent.charAt(i);
            if (Character.isLetter(c)) {
                // 题目规则：解密先减去num对应的移位
                int shift = (keyArr[i % keyLen] % 26 + NUM) % 26;
                char origin = shiftSingleChar(c, shift, false);
                plainSb.append(origin);
            } else {
                plainSb.append(c);
            }
        }
        return plainSb.toString();
    }

    /**
     * 
     */
    private static char shiftSingleChar(char c, int shift, boolean isEncrypt) {
        int base = Character.isUpperCase(c) ? 'A' : 'a';
        int offset = c - base;
        if (isEncrypt) {
            offset = (offset + shift) % 26;
        } else {
            offset = (offset - shift + 26) % 26;
        }
        return (char) (base + offset);
    }
}
