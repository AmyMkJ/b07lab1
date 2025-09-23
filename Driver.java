public class Driver {
    public static void main(String [] args) {
        Polynomial p = new Polynomial();
        System.out.println(p.evaluate(3));
        
        double [] c1 = {6,0,0,5};
        Polynomial p1 = new Polynomial(c1);
        
        double [] c2 = {0,-2,0,0,-9};
        Polynomial p2 = new Polynomial(c2);
        
        Polynomial s = p1.add(p2);
        System.out.println("s(0.1) = " + s.evaluate(0.1));
        
        if(s.hasRoot(1))
            System.out.println("1 is a root of s");
        else
            System.out.println("1 is not a root of s");

        Polynomial product = p1.multiply(p2);
        System.out.println("p1 * p2 = " + product.toString());
        System.out.println("Product at x=2: " + product.evaluate(2));
        try {
            p1.saveToFile("p1.txt");
            System.out.println("Saved p1 to p1.txt");
            
            Polynomial p1FromFile = new Polynomial(new java.io.File("p1.txt"));
            System.out.println("Loaded from file: " + p1FromFile.toString());
            
            if (p1.toString().equals(p1FromFile.toString())) {
                System.out.println("File I/O test: PASSED");
            } else {
                System.out.println("File I/O test: FAILED");
            }
            
            try (java.io.PrintWriter writer = new java.io.PrintWriter("complex.txt")) {
                writer.println("5-3x2+7x8");
            }
            
            Polynomial complex = new Polynomial(new java.io.File("complex.txt"));
            System.out.println("Complex polynomial from file: " + complex.toString());
            System.out.println("Complex polynomial at x=1: " + complex.evaluate(1));
            
        } catch (java.io.IOException e) {
            System.out.println("File operation error: " + e.getMessage());
        }

        double [] c3 = {1,1};
        double [] c4 = {1,2};
        Polynomial p3 = new Polynomial(c3);
        Polynomial p4 = new Polynomial(c4);
        Polynomial product2 = p3.multiply(p4);
        System.out.println("(1+x)(1+2x) = " + product2.toString());
        
        // Test zero polynomial
        double [] zeros = {0,0,0};
        Polynomial zeroPoly = new Polynomial(zeros);
        System.out.println("Zero polynomial: " + zeroPoly.toString());
    
        
        // Test negative coefficients
        double [] negative = {-1,2,-3};
        Polynomial negativePoly = new Polynomial(negative);
        System.out.println("Negative coefficients: " + negativePoly.toString());
    }
}