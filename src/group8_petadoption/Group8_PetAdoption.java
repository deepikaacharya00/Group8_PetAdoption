/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package group8_petadoption;

import controller.SignupController;
import view.Signup;

/**
 *
 * @author dell
 */
public class Group8_PetAdoption {
    public static void main(String[] args) {
        Signup signupForm = new Signup();
        SignupController controller = new SignupController(signupForm);
        controller.open();
    }
}
