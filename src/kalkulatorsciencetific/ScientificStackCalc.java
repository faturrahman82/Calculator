/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package kalkulatorsciencetific;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Scanner;
import java.util.Set;

/**
 *
 * @author ASUS Laptop
 */
public class ScientificStackCalc {

    // ======= UTIL: jenis token =======
    private static final Set<String> BIN_OP = Set.of("+","-","*","/","^");
    private static final Set<String> UNARY_FUNC = Set.of("sin","cos","tan","sqrt","log","ln");
    private static boolean isNumber(String t){ return t.matches("-?\\d+(\\.\\d+)?"); }
    private static boolean isBinOp(String t){ return BIN_OP.contains(t); }
    private static boolean isUnaryFunc(String t){ return UNARY_FUNC.contains(t); }
    private static boolean isUnaryPostfix(String t){ return "!".equals(t); }
    private static boolean isOperatorOrFunction(String t){ return isBinOp(t) || isUnaryFunc(t) || isUnaryPostfix(t) || "(".equals(t) || ")".equals(t); }

    // precedence for infix->postfix (shunting-yard)
    private static int prec(String op){
        if (isUnaryPostfix(op)) return 4;      // highest (postfix !)
        if ("^".equals(op)) return 3;          // right-assoc
        if ("*".equals(op) || "/".equals(op)) return 2;
        if ("+".equals(op) || "-".equals(op)) return 1;
        return 0;
    }
    private static boolean isRightAssoc(String op){ return "^".equals(op); }

    // ======= DETECT TYPE =======
    private static String detectType(String[] tok){
        if (tok.length==0) return "INFIX";
        // if starts with operator/function (including '!')
        if (isBinOp(tok[0]) || isUnaryFunc(tok[0]) || isUnaryPostfix(tok[0])) return "PREFIX";
        // if ends with operator/function (incl. '!' which is postfix)
        if (isBinOp(tok[tok.length-1]) || isUnaryFunc(tok[tok.length-1]) || isUnaryPostfix(tok[tok.length-1])) return "POSTFIX";
        return "INFIX";
    }

    // ======= INFIX -> POSTFIX (supports (), unary funcs, postfix '!') =======
    private static String infixToPostfix(String[] tok){
        StringBuilder out = new StringBuilder();
        Deque<String> stack = new ArrayDeque<>();

        for (String t : tok){
            if (t.isBlank()) continue;

            if ( isNumber(t) ){
                out.append(t).append(' ');
            }
            else if ( isUnaryFunc(t) ){
                stack.push(t); // functions go to stack
            }
            else if ("(".equals(t)){
                stack.push(t);
            }
            else if (")".equals(t)){
                while(!stack.isEmpty() && !"(".equals(stack.peek())){
                    out.append(stack.pop()).append(' ');
                }
                if (!stack.isEmpty() && "(".equals(stack.peek())) stack.pop(); // pop '('
                // if a function is on top, pop it too
                if (!stack.isEmpty() && isUnaryFunc(stack.peek())){
                    out.append(stack.pop()).append(' ');
                }
            }
            else if ( isUnaryPostfix(t) ){
                // postfix operator applies to previous value immediately
                out.append("! ").append(' '); // extra space guard
            }
            else if ( isBinOp(t) ){
                while(!stack.isEmpty() &&
                      ( isUnaryFunc(stack.peek()) // funcs have highest when exiting ) or before pushing ops
                        || isBinOp(stack.peek())
                        || isUnaryPostfix(stack.peek()) )
                ){
                    String top = stack.peek();
                    if (isUnaryFunc(top)){
                        out.append(stack.pop()).append(' ');
                    } else if (isUnaryPostfix(top)){
                        out.append(stack.pop()).append(' ');
                    } else { // binary op
                        int pTop = prec(top), pCur = prec(t);
                        if ( ( !isRightAssoc(t) && pTop >= pCur ) || ( isRightAssoc(t) && pTop > pCur ) ){
                            out.append(stack.pop()).append(' ');
                        } else break;
                    }
                }
                stack.push(t);
            }
            else{
                throw new IllegalArgumentException("Token tidak dikenali: " + t);
            }
        }
        while(!stack.isEmpty()){
            String x = stack.pop();
            if ("(".equals(x) || ")".equals(x)) throw new IllegalArgumentException("Kurung tidak seimbang.");
            out.append(x).append(' ');
        }
        return out.toString().trim().replaceAll("\\s+"," ");
    }

    // ======= POSTFIX -> INFIX (reconstruct with parentheses) =======
    private static String postfixToInfix(String[] tok){
        Deque<String> st = new ArrayDeque<>();
        for (String t : tok){
            if (isNumber(t)){
                st.push(t);
            } else if (isUnaryFunc(t)){
                String a = st.pop();
                st.push("( " + t + " " + a + " )");
            } else if (isUnaryPostfix(t)){
                String a = st.pop();
                st.push("( " + a + " ! )");
            } else if (isBinOp(t)){
                String b = st.pop(), a = st.pop();
                st.push("( " + a + " " + t + " " + b + " )");
            } else {
                throw new IllegalArgumentException("Token tidak dikenali: " + t);
            }
        }
        return st.pop();
    }

    // ======= PREFIX -> INFIX =======
    private static String prefixToInfix(String[] tok){
        Deque<String> st = new ArrayDeque<>();
        for (int i = tok.length-1; i>=0; i--){
            String t = tok[i];
            if (isNumber(t)){
                st.push(t);
            } else if (isUnaryFunc(t)){
                String a = st.pop();
                st.push("( " + t + " " + a + " )");
            } else if (isUnaryPostfix(t)){
                String a = st.pop();
                st.push("( " + a + " ! )");
            } else if (isBinOp(t)){
                String a = st.pop(), b = st.pop();
                st.push("( " + a + " " + t + " " + b + " )");
            } else {
                throw new IllegalArgumentException("Token tidak dikenali: " + t);
            }
        }
        return st.pop();
    }

    // ======= POSTFIX -> PREFIX =======
    private static String postfixToPrefix(String[] tok){
        Deque<String> st = new ArrayDeque<>();
        for (String t : tok){
            if (isNumber(t)){
                st.push(t);
            } else if (isUnaryFunc(t)){
                String a = st.pop();
                st.push(t + " " + a);
            } else if (isUnaryPostfix(t)){
                String a = st.pop();
                st.push("! " + a);
            } else if (isBinOp(t)){
                String b = st.pop(), a = st.pop();
                st.push(t + " " + a + " " + b);
            } else {
                throw new IllegalArgumentException("Token tidak dikenali: " + t);
            }
        }
        return st.pop();
    }

    // ======= PREFIX -> POSTFIX =======
    private static String prefixToPostfix(String[] tok){
        Deque<String> st = new ArrayDeque<>();
        for (int i = tok.length-1; i>=0; i--){
            String t = tok[i];
            if (isNumber(t)){
                st.push(t);
            } else if (isUnaryFunc(t)){
                String a = st.pop();
                st.push(a + " " + t);
            } else if (isUnaryPostfix(t)){
                String a = st.pop();
                st.push(a + " !");
            } else if (isBinOp(t)){
                String a = st.pop(), b = st.pop();
                st.push(a + " " + b + " " + t);
            } else {
                throw new IllegalArgumentException("Token tidak dikenali: " + t);
            }
        }
        return st.pop();
    }

    // ======= EVALUASI POSTFIX (degree for trig) =======
    private static double evalPostfix(String[] tok){
        Deque<Double> st = new ArrayDeque<>();
        for (String t : tok){
            if (isNumber(t)){
                st.push(Double.parseDouble(t));
            } else if (isUnaryFunc(t)){
                double a = st.pop();
                switch (t){
                    case "sin": st.push(Math.sin(Math.toRadians(a))); break;
                    case "cos": st.push(Math.cos(Math.toRadians(a))); break;
                    case "tan": st.push(Math.tan(Math.toRadians(a))); break;
                    case "sqrt":
                        if (a < 0) throw new ArithmeticException("sqrt dari bilangan negatif.");
                        st.push(Math.sqrt(a)); break;
                    case "log":
                        if (a <= 0) throw new ArithmeticException("log basis 10 butuh a>0.");
                        st.push(Math.log10(a)); break;
                    case "ln":
                        if (a <= 0) throw new ArithmeticException("ln butuh a>0.");
                        st.push(Math.log(a)); break;
                }
            } else if (isUnaryPostfix(t)){
                double a = st.pop();
                if (a < 0 || Math.abs(a - Math.rint(a)) > 1e-9)
                    throw new ArithmeticException("Faktorial hanya untuk integer >= 0.");
                long n = (long)Math.rint(a);
                st.push((double)fact(n));
            } else if (isBinOp(t)){
                double b = st.pop(), a = st.pop();
                switch (t){
                    case "+": st.push(a + b); break;
                    case "-": st.push(a - b); break;
                    case "*": st.push(a * b); break;
                    case "/": st.push(a / b); break;
                    case "^": st.push(Math.pow(a, b)); break;
                }
            } else if ("(".equals(t) || ")".equals(t)){
                // parentheses should not appear in postfix; ignore safeguard
            } else {
                throw new IllegalArgumentException("Token tidak dikenali: " + t);
            }
        }
        return st.pop();
    }

    private static long fact(long n){
        long r = 1;
        for (long i=2;i<=n;i++) r *= i;
        return r;
    }

    // ======= MAIN =======
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Scientific Stack Calculator (INFIX / POSTFIX / PREFIX) ===");
        System.out.println("Token HARUS dipisah spasi.");
        System.out.println("Dukung: + - * / ^  !  sin cos tan sqrt log ln   (trig pakai degree)");
        System.out.println("Contoh:");
        System.out.println("  Infix   : sin ( 30 ) * 2");
        System.out.println("  Postfix : 30 sin 2 *");
        System.out.println("  Prefix  : * sin 30 2");
        System.out.print("Input: ");
        String input = sc.nextLine().trim();
        String[] tok = input.split("\\s+");

        try{
            String type = detectType(tok);
            String infix, postfix, prefix;
            double value;

            switch (type){
                case "INFIX":
                    infix = String.join(" ", tok);
                    postfix = infixToPostfix(tok);
                    prefix  = postfixToPrefix(postfix.split(" "));
                    value   = evalPostfix(postfix.split(" "));
                    break;
                case "POSTFIX":
                    postfix = String.join(" ", tok);
                    infix   = postfixToInfix(tok);
                    prefix  = postfixToPrefix(tok);
                    value   = evalPostfix(tok);
                    break;
                default: // PREFIX
                    prefix  = String.join(" ", tok);
                    String pf = prefixToPostfix(tok);
                    postfix = pf;
                    infix   = postfixToInfix(postfix.split(" "));
                    value   = evalPostfix(postfix.split(" "));
                    break;
            }

            System.out.println("Terdeteksi : " + type);
            System.out.println("Infix   : " + infix);
            System.out.println("Postfix : " + postfix);
            System.out.println("Prefix  : " + prefix);
            System.out.println("Hasil   : " + value);
        } catch (Exception e){
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}