package library.command;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Invoker in the Command pattern. Executes {@link LibraryCommand} instances
 * and maintains an ordered history of executed commands and their outcomes.
 */
public class CommandInvoker {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final List<LibraryCommand> history = new ArrayList<>();
    private final List<String> executionLog = new ArrayList<>();

    /**
     * Executes the given command, recording it in {@link #getHistory()} on
     * success and logging both successes and failures in {@link #getExecutionLog()}.
     */
    public void execute(LibraryCommand command) {
        Objects.requireNonNull(command, "command");
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        try {
            command.execute();
            history.add(command);
            executionLog.add(timestamp + " | OK     | " + command.getDescription());
        } catch (RuntimeException ex) {
            executionLog.add(timestamp + " | FAILED | " + command.getDescription() + " -> " + ex.getMessage());
            throw ex;
        }
    }

    /** Successfully executed commands in chronological order, read-only. */
    public List<LibraryCommand> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /** Timestamped log of all command execution attempts (succeeded and failed), read-only. */
    public List<String> getExecutionLog() {
        return Collections.unmodifiableList(executionLog);
    }

    public int getHistoryCount() {
        return history.size();
    }

    public void clearHistory() {
        history.clear();
        executionLog.clear();
    }
}
