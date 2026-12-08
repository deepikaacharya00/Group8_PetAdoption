package view;

public class Signup extends Rolebasedd {
    public Signup() {
        super();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new controller.SignupController(new Signup()).open());
    }
}