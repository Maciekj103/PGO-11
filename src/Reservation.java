public class Reservation implements Displayable {
    private String id;
    private Student student;
    private Equipment equipment;
    private int days;
    private String status;
                                    //(DiscountPolicy)
    public double calculateTotalCost(){
        return 0.0;
    }
}//id, student, equipment, days, status, calculateTotalCost(DiscountPolicy)