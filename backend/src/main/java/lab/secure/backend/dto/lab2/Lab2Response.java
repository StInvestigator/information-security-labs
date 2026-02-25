package lab.secure.backend.dto.lab2;

public class Lab2Response {
    public String hash;
    public String text;

    public Lab2Response(String hash, String text) {
        this.hash = hash;
        this.text = text;
    }
}