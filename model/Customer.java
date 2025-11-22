package model;
import java.util.regex.Pattern;

public class Customer {
    private final String firstName;
    private final String lastName;
    private final String email;
    private static final String EMAIL_REGEX = "^(.+)@(.+)\\.(com|org|net|co)$";

    public Customer(String firstName, String lastName, String email){
        if (!Pattern.matches(EMAIL_REGEX, email)) {
            throw new IllegalArgumentException("Invalid Email format!");
        }
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public String getFirstName(){
        return firstName;
    }
    public String getlastName(){
        return lastName;
    }
    public String getEmail(){
        return email;
    }

    @Override
    public String toString(){
        return "Customer: "+firstName+" "+lastName+" ("+email+")";
    }
}
