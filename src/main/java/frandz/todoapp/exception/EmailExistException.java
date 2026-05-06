package frandz.todoapp.exception;

public class EmailExistException extends Exception{

    public EmailExistException(String message){
        super(message);
    }
}
