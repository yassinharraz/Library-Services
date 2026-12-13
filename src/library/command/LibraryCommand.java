package library.command;

/**
 * Command interface in the Command pattern. Encapsulates a library
 * circulation request as an object so it can be executed, logged, and
 * tracked by {@link CommandInvoker}.
 */
public interface LibraryCommand {

    /** Executes the encapsulated circulation action. */
    void execute();

    /** Human-readable description of this command for logs and history. */
    String getDescription();
}
