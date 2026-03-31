package presentation;

import model.User;

public class MainMenu {
    private final AuthMenu authMenu = new AuthMenu();
    private final AdminMenu adminMenu = new AdminMenu();
    private final EmployeeMenu employeeMenu = new EmployeeMenu();
    private final SupportMenu supportMenu = new SupportMenu();

    public void start() {
        while (true) {
            User currentUser = authMenu.displayMenu();
            if (currentUser == null) {
                continue;
            }

            switch (currentUser.getRole()) {
                case ADMIN:
                    adminMenu.displayMenu(currentUser);
                    break;
                case EMPLOYEE:
                    employeeMenu.displayMenu(currentUser);
                    break;
                case SUPPORT:
                    supportMenu.displayMenu(currentUser);
                    break;
                default:
                    break;
            }
        }
    }

    public static void main(String[] args) {
        new MainMenu().start();
    }
}
