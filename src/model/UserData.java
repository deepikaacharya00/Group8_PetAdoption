package model;

public class UserData {
    private String username;
    private String fullname;
    private String email;
    private String password;

    public UserData() {
    }

    public UserData(String username, String fullname, String email, String password) {
        this.username = username;
        this.fullname = fullname;
        this.email = email;
        this.password = password;
    }

    public void setUsername(String username) {
        this.username = username;
    }
    public String getUsername() {
        return username; 
    }
    public void setFullname(String fullname) {
        this.fullname = fullname;
    }
    public String getFullname() { 
        return fullname;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getEmail() {
        return email; 
    }
    public void setPassword (String password) {
        this.password = password;
    }
    public String getPassword() {
        return password; 
    }
}
    
