package cc.ku.ict.lms;

import cc.ku.ict.lms.config.DatabaseConfig;
import cc.ku.ict.lms.repository.DatabaseType;
import cc.ku.ict.lms.repository.ISubmissionRepository;
import cc.ku.ict.lms.repository.RepositoryFactory;
import cc.ku.ict.lms.service.SubmissionService;
import cc.ku.ict.lms.ui.ConsoleMenu;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseConfig config = DatabaseConfig.load();
        DatabaseType type = args.length > 0 ? DatabaseType.fromText(args[0]) : null;

        try {
            boolean switchDatabase = true;
            while (switchDatabase) {
                if (type == null) {
                    type = askDatabaseType(scanner);
                }
                switchDatabase = runWith(type, config, scanner);
                type = null;
            }
        } catch (NoSuchElementException e) {
            System.out.println();
        }
        System.out.println("Bye!");
    }

    private static boolean runWith(DatabaseType type, DatabaseConfig config, Scanner scanner) {
        try (ISubmissionRepository repository = RepositoryFactory.create(type, config)) {
            SubmissionService service = new SubmissionService(repository);
            ConsoleMenu menu = new ConsoleMenu(service, scanner, repository.getDatabaseName());
            return menu.run();
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid database settings: " + e.getMessage());
            return true;
        }
    }

    private static DatabaseType askDatabaseType(Scanner scanner) {
        while (true) {
            System.out.print("Select database (1 - PostgreSQL, 2 - MongoDB): ");
            try {
                return DatabaseType.fromText(scanner.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
