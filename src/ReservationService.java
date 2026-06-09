import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private final List<Student> students = new ArrayList<>();
    private final List<Equipment> equipmentList = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final DiscountPolicy discountPolicy;
    private int reservationCounter = 1;

    public ReservationService(DiscountPolicy discountPolicy) {
        this.discountPolicy = discountPolicy;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public void addEquipment(Equipment equipment) {
        equipmentList.add(equipment);
    }

    public List<Student> getStudents() {
        return students;
    }

    public List<Equipment> getEquipmentList() {
        return equipmentList;
    }

    private Student findStudent(String studentId) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(studentId)) {
                return s;
            }
        }
        return null;
    }

    private Equipment findEquipment(String equipmentId) {
        for (Equipment e : equipmentList) {
            if (e.getId().equalsIgnoreCase(equipmentId)) {
                return e;
            }
        }
        return null;
    }

    private Reservation findReservation(String reservationId) {
        for (Reservation r : reservations) {
            if (r.getId().equalsIgnoreCase(reservationId)) {
                return r;
            }
        }
        return null;
    }

    public List<Equipment> findAvailableEquipment() {
        List<Equipment> available = new ArrayList<>();
        for (Equipment e : equipmentList) {
            if (e.isAvailable()) {
                available.add(e);
            }
        }
        return available;
    }

    public Reservation createReservation(String studentId, String equipmentId, int days) throws ReservationException {
        Student student = findStudent(studentId);
        if (student == null) {
            throw new ReservationException("student " + studentId + " nie istnieje.");
        }
        Equipment equipment = findEquipment(equipmentId);
        if (equipment == null) {
            throw new ReservationException("sprzet " + equipmentId + " nie istnieje.");
        }
        if (!equipment.isAvailable()) {
            throw new ReservationException("sprzet " + equipmentId + " nie jest dostepny.");
        }
        if (days < 1 || days > 14) {
            throw new ReservationException("liczba dni musi byc z zakresu od 1 do 14.");
        }

        String id = String.format("R%03d", reservationCounter);
        reservationCounter++;

        Reservation reservation = new Reservation(id, student, equipment, days);
        equipment.setAvailable(false);
        reservations.add(reservation);
        return reservation;
    }

    public int returnEquipment(String reservationId) throws ReservationException {
        Reservation reservation = findReservation(reservationId);
        if (reservation == null) {
            throw new ReservationException("rezerwacja " + reservationId + " nie istnieje.");
        }
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new ReservationException("rezerwacja " + reservationId + " nie jest aktywna.");
        }

        reservation.setStatus(ReservationStatus.RETURNED);
        reservation.getEquipment().setAvailable(true);

        double cost = reservation.calculateTotalCost(discountPolicy);
        int points = (int) (cost / 10);
        reservation.getStudent().addLoyaltyPoints(points);
        return points;
    }

    public double costOf(Reservation reservation) {
        return reservation.calculateTotalCost(discountPolicy);
    }

    public List<Reservation> getActiveReservations() {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.ACTIVE) {
                result.add(r);
            }
        }
        return result;
    }

    public List<Reservation> getFinishedReservations() {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.RETURNED) {
                result.add(r);
            }
        }
        return result;
    }

    public void printReport() {
        System.out.println("=== RAPORT ===");

        List<Reservation> finished = getFinishedReservations();
        if (finished.isEmpty()) {
            System.out.println("Brak zakonczonych rezerwacji.");
        } else {
            System.out.println("Zakonczone rezerwacje:");
            double revenue = 0;
            for (Reservation r : finished) {
                double cost = costOf(r);
                revenue += cost;
                System.out.println(" - " + r.getDisplayText()
                        + String.format(" | koszt: %.2f PLN", cost));
            }
            System.out.printf("Laczny przychod: %.2f PLN\n", revenue);
        }

        Student top = getTopStudent();
        if (top != null) {
            System.out.println("Student z najwieksza liczba punktow: "
                    + top.getFullName() + " (" + top.getLoyaltyPoints() + " pkt)");
        }
    }

    public Student getTopStudent() {
        Student top = null;
        for (Student s : students) {
            if (top == null || s.getLoyaltyPoints() > top.getLoyaltyPoints()) {
                top = s;
            }
        }
        return top;
    }
}
