/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package kalkulatorsciencetific;
import java.util.Stack;

/**
 *
 * @author ASUS Laptop
 */
import java.util.Scanner;
import java.util.Stack;

public class PostfixCalculator {

    public static double evaluatePostfix(String expression) {
        Stack<Double> stack = new Stack<>();

        for (String token : expression.split(" ")) {
            if (token.matches("-?\\d+(\\.\\d+)?")) { // Jika angka (bisa desimal)
                stack.push(Double.parseDouble(token));
            } else { // Operator
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/": stack.push(a / b); break;
                    default:
                        System.out.println("Operator tidak dikenal: " + token);
                        return 0;
                }
            }
        }
        return stack.pop();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Kalkulator Postfix ===");
        System.out.println("Masukkan ekspresi postfix (pisahkan dengan spasi)");
        System.out.println("Contoh: 2 3 * 5 +");
        System.out.print("Input: ");
        
        String expr = scanner.nextLine();
        
        double hasil = evaluatePostfix(expr);
        System.out.println("Hasil: " + hasil);

        scanner.close();
    }
}
