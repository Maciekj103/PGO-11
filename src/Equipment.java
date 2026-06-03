public abstract class Equipment implements Displayable {
    private String id;
    private String name;
    private double baseDailyPrice;
    private boolean available;

    public double calculateDailyPrice() {
        return 0;
    }
}
