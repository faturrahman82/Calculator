/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package kalkulatorsciencetific;

/**
 *
 * @author ASUS Laptop
 */
import java.util.*;

public class UniversalCalculator {

    // ==== DETEKSI JENIS EKSPRESI ====
    public static String detectType(String[] tokens) {
        if (isOperator(tokens[0])) return "PREFIX";
        else if (isOperator(tokens[tokens.length - 1])) return "POSTFIX";
        else return "INFIX";
    }

    // ==== CEK OPERATOR ====
    public static boolean isOperator(String c) {
        return c.equals("+") || c.equals("-") || c.equals("*") || c.equals("/");
    }

    // ==== KONVERSI INFIX → POSTFIX ====
    public static String infixToPostfix(String[] tokens) {
        Stack<String> stack = new Stack<>();
        StringBuilder result = new StringBuilder();

        for (String token : tokens) {
            if (!isOperator(token)) {
                result.append(token).append(" ");
            } else {
                while (!stack.isEmpty() && precedence(stack.peek()) >= precedence(token)) {
                    result.append(stack.pop()).append(" ");
                }
                stack.push(token);
            }
        }

        while (!stack.isEmpty()) {
            result.append(stack.pop()).append(" ");
        }

        return result.toString().trim();
    }

    // ==== PRIORITAS OPERATOR ====
    public static int precedence(String op) {
        return (op.equals("+") || op.equals("-")) ? 1 : 2;
    }

    // ==== KONVERSI POSTFIX → INFIX ====
    public static String postfixToInfix(String[] tokens) {
        Stack<String> stack = new Stack<>();

        for (String token : tokens) {
            if (!isOperator(token)) {
                stack.push(token);
            } else {
                String b = stack.pop();
                String a = stack.pop();
                stack.push("(" + a + " " + token + " " + b + ")");
            }
        }

        return stack.pop();
    }

    // ==== KONVERSI PREFIX → INFIX ====
    public static String prefixToInfix(String[] tokens) {
        Stack<String> stack = new Stack<>();

        for (int i = tokens.length - 1; i >= 0; i--) {
            if (!isOperator(tokens[i])) {
                stack.push(tokens[i]);
            } else {
                String a = stack.pop();
                String b = stack.pop();
                stack.push("(" + a + " " + tokens[i] + " " + b + ")");
            }
        }

        return stack.pop();
    }

    // ==== EVALUASI POSTFIX ====
    public static double evaluatePostfix(String[] tokens) {
        Stack<Double> stack = new Stack<>();

        for (String token : tokens) {
            if (!isOperator(token)) {
                stack.push(Double.parseDouble(token));
            } else {
                double b = stack.pop();
                double a = stack.pop();
                switch (token) {
                    case "+": stack.push(a + b); break;
                    case "-": stack.push(a - b); break;
                    case "*": stack.push(a * b); break;
                    case "/": stack.push(a / b); break;
                }
            }
        }

        return stack.pop();
    }

    // ==== MAIN PROGRAM ====
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Kalkulator Universal (Infix / Postfix / Prefix) ===");
        System.out.print("Masukkan ekspresi (pisahkan dengan spasi): ");
        String input = scanner.nextLine();
        String[] tokens = input.trim().split("\\s+");

        String type = detectType(tokens);
        System.out.println("Terdeteksi sebagai: " + type);

        String infix = "", postfix = "", prefix = "";
        double hasil = 0.0;

        try {
            switch (type) {
                case "INFIX":
                    infix = input;
                    postfix = infixToPostfix(tokens);
                    hasil = evaluatePostfix(postfix.split(" "));
                    break;
                case "POSTFIX":
                    postfix = input;
                    infix = postfixToInfix(tokens);
                    hasil = evaluatePostfix(tokens);
                    break;
                case "PREFIX":
                    prefix = input;
                    infix = prefixToInfix(tokens);
                    postfix = infixToPostfix(infix.replace("(", "").replace(")", "").split(" "));
                    hasil = evaluatePostfix(postfix.split(" "));
                    break;
            }

            System.out.println("Infix   : " + infix);
            System.out.println("Postfix : " + postfix);
            System.out.println("Hasil   : " + hasil);

        } catch (Exception e) {
            System.out.println("❌ Error: ekspresi tidak valid!");
        }
    }
}

