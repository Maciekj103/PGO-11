import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ReservationService service = new ReservationService(new LoyaltyDiscountPolicy());
        prepareSampleData(service);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> showStudents(service);
                case "2" -> showEquipment(service);
                case "3" -> createReservation(service, scanner);
                case "4" -> returnEquipment(service, scanner);
                case "5" -> showActiveReservations(service);
                case "6" -> service.printReport();
                case "0" -> {
                    running = false;
                    System.out.println("Do widzenia!");
                }
                default -> System.out.println("Nieznana opcja, sprobuj ponownie.");
            }
            System.out.println();
        }

        scanner.close();
    }

    private static void prepareSampleData(ReservationService service) {
        service.addStudent(new Student("S001", "Anna Kowalska", "12c", 120));
        service.addStudent(new Student("S002", "Marek Nowak", "12c", 40));
        service.addStudent(new Student("S003", "Julia Zielinska", "13a", 0));

        service.addEquipment(new LaptopSet("E001", "Lenovo ThinkPad Lab", 80, 32, true));
        service.addEquipment(new LaptopSet("E002", "Dell XPS Demo", 100, 16, false));
        service.addEquipment(new CameraKit("E003", "Sony Content Kit", 90, 3, true));
        service.addEquipment(new CameraKit("E004", "Canon Interview Kit", 70, 1, true));
    }

    private static void printMenu() {
        System.out.println("===== MediaLab - system rezerwacji =====");
        System.out.println("1. Wyswietl liste studentow");
        System.out.println("2. Wyswietl liste sprzetu");
        System.out.println("3. Utworz rezerwacje");
        System.out.println("4. Zwroc sprzet");
        System.out.println("5. Pokaz aktywne rezerwacje");
        System.out.println("6. Pokaz raport");
        System.out.println("0. Zakoncz");
        System.out.print("Wybor: ");
    }

    private static void showStudents(ReservationService service) {
        System.out.println("--- Studenci ---");
        for (Student s : service.getStudents()) {
            System.out.printf("%s | %s | grupa: %s | punkty: %d\n",
                    s.getId(), s.getFullName(), s.getGroupName(), s.getLoyaltyPoints());
        }
    }

    private static void showEquipment(ReservationService service) {
        System.out.println("--- Sprzet ---");
        List<Equipment> equipment = service.getEquipmentList();
        for (Equipment e : equipment) {
            System.out.println(e.getDisplayText());
        }
    }

    private static void createReservation(ReservationService service, Scanner scanner) {
        System.out.print("Podaj id studenta: ");
        String studentId = scanner.nextLine().trim();
        System.out.print("Podaj id sprzetu: ");
        String equipmentId = scanner.nextLine().trim();
        System.out.print("Podaj liczbe dni: ");
        String daysText = scanner.nextLine().trim();

        int days;
        try {
            days = Integer.parseInt(daysText);
        } catch (NumberFormatException ex) {
            System.out.println("Blad: liczba dni musi byc liczba calkowita.");
            return;
        }

        try {
            Reservation reservation = service.createReservation(studentId, equipmentId, days);
            double cost = service.costOf(reservation);
            System.out.println("Utworzono rezerwacje " + reservation.getId() + ".");
            System.out.println("Sprzet: " + reservation.getEquipment().getName());
            System.out.printf("Koszt: %.2f PLN\n", cost);
            System.out.println("Status: " + reservation.getStatus());
        } catch (ReservationException ex) {
            System.out.println("Blad: " + ex.getMessage());
        }
    }

    private static void returnEquipment(ReservationService service, Scanner scanner) {
        System.out.print("Podaj id rezerwacji: ");
        String reservationId = scanner.nextLine().trim();

        try {
            int points = service.returnEquipment(reservationId);
            System.out.println("Zwrocono sprzet. Student otrzymal " + points + " punkty lojalnosciowe.");
        } catch (ReservationException ex) {
            System.out.println("Blad: " + ex.getMessage());
        }
    }

    private static void showActiveReservations(ReservationService service) {
        System.out.println("--- Aktywne rezerwacje ---");
        List<Reservation> active = service.getActiveReservations();
        if (active.isEmpty()) {
            System.out.println("Brak aktywnych rezerwacji.");
            return;
        }
        for (Reservation r : active) {
            System.out.println(r.getDisplayText());
        }
    }
}
