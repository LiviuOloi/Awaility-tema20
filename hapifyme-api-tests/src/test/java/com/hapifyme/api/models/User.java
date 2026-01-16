package com.hapifyme.api.models;

public class User {

    public String user_id;
    public String username;
    public String email;
    public String password;
    public String confirmation_token;
    public String first_name;
    public String last_name;

    public String getFullName (){
        return first_name + " " + last_name;
    }

}
