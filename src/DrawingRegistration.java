import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DrawingRegistration {

    private String firstName;
    private String email;
    private LocalDateTime drawingSlot;
    private List<Integer> luckyNumbers; 

    public DrawingRegistration(String firstName, String email, LocalDateTime drawingSlot) {
        this.firstName = firstName;
        this.email = email;
        this.drawingSlot = drawingSlot;
        this.luckyNumbers = new ArrayList<>();
    }

    public void addLuckyNumber(int number) {
        luckyNumbers.add(number);
    }

    public String getFirstName() { return firstName; }
    public String getEmail() { return email; }
    public LocalDateTime getDrawingSlot() { return drawingSlot; }
    public List<Integer> getLuckyNumbers() { return luckyNumbers; }

    @Override
    public String toString() {
        return "DrawingRegistration{" +
                "firstName='" + firstName + '\'' +
                ", email='" + email + '\'' +
                ", drawingSlot=" + drawingSlot +
                ", luckyNumbers=" + luckyNumbers +
                '}';
    }
}