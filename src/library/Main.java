package library;

import library.command.CommandInvoker;
import library.controller.DemoRunner;
import library.controller.LibraryController;
import library.observer.AuditLogObserver;
import library.observer.EventManager;
import library.observer.MemberNotificationObserver;
import library.repository.Catalog;
import library.repository.MemberRegistry;
import library.repository.SampleDataLoader;
import library.service.LibraryService;
import library.view.ConsoleView;

/**
 * Application entry point for Scenario A — Library Services.
 * Wires the Model, Observers, CommandInvoker, View, and Controller together.
 *
 * <p>Pass {@code --demo} as a program argument to run the scripted
 * demonstration directly without interactive prompts.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Model: Repositories & Seed Data
        Catalog catalog = new Catalog();
        MemberRegistry memberRegistry = new MemberRegistry();
        SampleDataLoader.loadSampleData(catalog, memberRegistry);

        // 2. Observer: EventManager + independent observers
        EventManager eventManager = new EventManager();
        MemberNotificationObserver notificationObserver = new MemberNotificationObserver();
        AuditLogObserver auditLogObserver = new AuditLogObserver();
        eventManager.subscribe(notificationObserver);
        eventManager.subscribe(auditLogObserver);

        // 3. Service & Command Invoker
        LibraryService service = new LibraryService(catalog, memberRegistry, eventManager);
        CommandInvoker invoker = new CommandInvoker();

        // 4. MVC: View & Controller
        ConsoleView view = new ConsoleView();
        DemoRunner demoRunner = new DemoRunner(
                service, invoker, view, notificationObserver, auditLogObserver);
        LibraryController controller = new LibraryController(
                service, invoker, view, notificationObserver, auditLogObserver, demoRunner);

        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            view.showWelcomeBanner();
            demoRunner.run();
        } else {
            controller.start();
        }
    }
}
