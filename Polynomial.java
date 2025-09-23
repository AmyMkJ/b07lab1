import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Polynomial{
    double[] coefficients; 
    int[] exponents;   
    public Polynomial() {
        this.coefficients = new double[]{0};
        this.exponents = new int[]{0};
    }
    public Polynomial(double[] densecoefficients) {
        int nonZeroCount = 0;
        for (int i = 0 ; i < densecoefficients.length; i++){
            if (densecoefficients[i]!= 0){
                nonZeroCount++;
            }
        }

        this.coefficients = new double[nonZeroCount];
        this.exponents = new int[nonZeroCount];

        int index = 0;
        for (int i = 0; i < densecoefficients.length; i++){
            if (densecoefficients[i]!= 0){
                this.coefficients[index] = densecoefficients[i];
                this.exponents[index] = i;
                index++;
            }
        } 
        if (nonZeroCount == 0) {
            this.coefficients = new double[]{0};
            this.exponents = new int[]{0};
        }  
    }
    public Polynomial add(Polynomial other){
        if (this.coefficients.length == 0 && other.coefficients.length == 0) {
            return new Polynomial();
        }
        int maxExp = 0;
        for (int exp : this.exponents) {
            maxExp = Math.max(maxExp, exp);
        }
        for (int exp : other.exponents) {
            maxExp = Math.max(maxExp, exp);
        }
        double[] tempCoeffs = new double[maxExp + 1];

        for (int i = 0; i < this.coefficients.length; i++) {
            tempCoeffs[this.exponents[i]] += this.coefficients[i];
        }

        for (int i = 0; i < other.coefficients.length; i++){
            tempCoeffs[other.exponents[i]] += other.coefficients[i];
        }

        return new Polynomial(tempCoeffs);
    }

    public double evaluate (double x){
        double result = 0;
        for (int i =0; i < coefficients.length; i++){
            result += coefficients[i] * Math.pow(x, exponents[i]);
        }
        return result;
    }
    public boolean hasRoot(double x){
        return Math.abs(evaluate(x)) < 1e-10;
    }


    public Polynomial multiply(Polynomial other){
        if (this.coefficients.length == 0 || other.coefficients.length == 0) {
            return new Polynomial();
        }
        
        int maxExp = 0;
        for (int exp : this.exponents) {
            maxExp = Math.max(maxExp, exp);
        }
        for (int exp : other.exponents) {
            maxExp = Math.max(maxExp, exp);
        }

        double[] tempCoeffs = new double[maxExp * 2 + 1];

        for (int i = 0; i < this.exponents.length; i++){
            for (int j = 0; j < other.exponents.length; j++){
                int newExp = this.exponents[i] + other.exponents[j];
                double newCoeff = this.coefficients[i] * other.coefficients[j];
                tempCoeffs[newExp] += newCoeff;
            }
        }
        return new Polynomial(tempCoeffs);
    }

    public Polynomial(File file) throws IOException{
        try (Scanner scanner = new Scanner(file)) {
            String line = scanner.nextLine().trim();
            double[] tempCoeffs = parsePolynomialString(line);

            Polynomial temp = new Polynomial(tempCoeffs);  
            this.coefficients = temp.coefficients;
            this.exponents = temp.exponents;
        }
    }

    
    private double[] parsePolynomialString(String str)  {
        if (str.isEmpty()) {
            return new double[]{0};
        }
        String[] terms = str.split("(?=[+-])");

        if (terms.length == 0) {
            return new double[]{0};
        }

        int maxExp = 0;
        for (String term : terms) {
            if (term.isEmpty()) continue;
            int exp = getExponentFromTerm(term);
            maxExp = Math.max(maxExp, exp);
        }

        double[] denseCoeffs = new double[maxExp + 1]; 

        for (String term: terms){
            if (term.isEmpty()) continue;
            double coeff = parseCoefficient(term);
            int exp = getExponentFromTerm(term); 
            denseCoeffs[exp] += coeff;
        }
        return denseCoeffs;
    }

    private double parseCoefficient(String term){
        term = term.trim();
        if (term.isEmpty()) return 0;

        boolean isNegative = term.startsWith("-");
        if (term.startsWith("+") || term.startsWith("-")) {
            term = term.trim().substring(1);
        }

        if (term.isEmpty()) return 0;
        if (term.contains("x")){
            String coeffPart = term.split("x")[0];

            if (coeffPart.isEmpty()){
                return isNegative ? -1.0 : 1.0;
            }
            else{
                double coeff = Double.parseDouble(coeffPart);
                return isNegative ? -coeff : coeff;
            }
        }
        else{
            double coeff = Double.parseDouble(term);
            return isNegative ? -coeff : coeff;
        }
    }

    private int getExponentFromTerm(String term){
        term = term.trim();
        if (term.isEmpty()) return 0;

        if (term.startsWith("+") || term.startsWith("-")) {
            term = term.trim().substring(1);
        }

        if (!term.contains("x")) return 0;

        String[] parts = term.split("x", 2); 
        if (parts.length < 2 || parts[1].isEmpty()) return 1;
        String expStr = parts[1].replace("^", "").trim();

        if (expStr.isEmpty()) return 1;

        return Integer.parseInt(expStr); 

    }

    public void saveToFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.print(this.toString());
        }
    }

    @Override
    public String toString() {
        if (coefficients.length == 0) return "0";
        
        StringBuilder newstr = new StringBuilder();
        for (int i = 0; i < coefficients.length; i++) {
            double coeff = coefficients[i];
            int exp = exponents[i];
            
            if (i > 0 && coeff > 0) newstr.append("+");
            newstr.append(formatTerm(coeff, exp));
        }
        return newstr.toString();
    }

    private String formatTerm(double coeff, int exp) {
        return switch (exp) {
            case 0 -> String.valueOf(coeff);
            case 1 -> formatLinearTerm(coeff);
            default -> formatHigherTerm(coeff, exp);
        };
    }

    private String formatLinearTerm(double coeff) {
        if (coeff == 1) return "x";
        if (coeff == -1) return "-x";
        return coeff + "x";
    }

    private String formatHigherTerm(double coeff, int exp) {
        if (coeff == 1) return "x" + exp;
        if (coeff == -1) return "-x" + exp;
        return coeff + "x" + exp;
    }


}