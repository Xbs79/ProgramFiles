/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *第六步，间谍加密
 * @author 许毕圣
 */

import java.util.Scanner;

public class FDecryptor {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter shift value: ");
        int shift = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter encrypted text: ");
        String encryptStr = sc.nextLine();

        // Show original encrypted text
        System.out.println("\n========== Original Encrypted Text ==========");
        System.out.println(encryptStr);

        // Decryption process
        System.out.println("\n========== Decryption Process ==========");
        String plainStr = decrypt(encryptStr, shift);
        System.out.println("\nDecrypted Result: " + plainStr);

        // Encryption process
        System.out.println("\n========== Encryption Process ==========");
        String reEncryptStr = encrypt(plainStr, shift);
        System.out.println("Re-encrypted Result: " + reEncryptStr);

        sc.close();
    }

    private static String decrypt(String text, int shift) {
        StringBuilder res = new StringBuilder();
        int len = text.length();
        int i = 0;

        while (i < len) {
            char ch = text.charAt(i);
            System.out.printf("Current character [%c]: ", ch);

            switch (ch) {
                case '^':
                    i++;
                    if (i < len) {
                        char c = text.charAt(i);
                        char dc = caesarDec(c, shift);
                        if (dc >= 'a' && dc <= 'z') {
                            dc = (char) (dc - 32);
                        }
                        res.append(dc);
                        System.out.println("Convert to uppercase -> " + dc);
                    }
                    i++;
                    break;

                case '$':
                    res.append(' ');
                    System.out.println("Replace with space");
                    i++;
                    break;

                case '(':
                    System.out.println("Enter bracket area, content will be reversed later");
                    i++;
                    int start = res.length();
                    while (i < len && text.charAt(i) != ')') {
                        char c = text.charAt(i);
                        if (c == '^') {
                            i++;
                            if (i < len) {
                                char nc = text.charAt(i);
                                char dc = caesarDec(nc, shift);
                                if (dc >= 'a' && dc <= 'z') {
                                    dc = (char) (dc - 32);
                                }
                                res.append(dc);
                            }
                            i++;
                        } else if (c == '$') {
                            res.append(' ');
                            i++;
                        } else {
                            res.append(caesarDec(c, shift));
                            i++;
                        }
                    }
                    int end = res.length();
                    String sub = res.substring(start, end);
                    String rev = new StringBuilder(sub).reverse().toString();
                    res.replace(start, end, rev);
                    System.out.println("Reversed bracket content: " + rev);
                    i++;
                    break;

                default:
                    char dc = caesarDec(ch, shift);
                    res.append(dc);
                    System.out.println("Caesar decryption -> " + dc);
                    i++;
                    break;
            }
        }
        return res.toString();
    }

    private static String encrypt(String text, int shift) {
        StringBuilder res = new StringBuilder();
        for (char ch : text.toCharArray()) {
            char ec = caesarEnc(ch, shift);
            System.out.printf("Plain char [%c] -> Encrypted char [%c]\n", ch, ec);
            res.append(ec);
        }
        return res.toString();
    }

    // Caesar decryption
    private static char caesarDec(char ch, int shift) {
        if (ch >= 'a' && ch <= 'z') {
            int idx = (ch - 'a' - shift + 26) % 26;
            return (char) ('a' + idx);
        } else if (ch >= 'A' && ch <= 'Z') {
            int idx = (ch - 'A' - shift + 26) % 26;
            return (char) ('A' + idx);
        }
        return ch;
    }

    // Caesar encryption
    private static char caesarEnc(char ch, int shift) {
        if (ch >= 'a' && ch <= 'z') {
            int idx = (ch - 'a' + shift) % 26;
            return (char) ('a' + idx);
        } else if (ch >= 'A' && ch <= 'Z') {
            int idx = (ch - 'A' + shift) % 26;
            return (char) ('A' + idx);
        }
        return ch;
    }
}