import java.util.Scanner;

/**
 * Contacts - a command line address book.
 *
 * Every method here is written at a single level of abstraction (SLAP): high level methods
 * describe *what* happens by calling lower level methods that know *how* it happens.
 */
public class Contacts0 {

    /* ==================== Display formatting ==================== */

    private static final String LINE_PREFIX = "|| ";
    private static final String LS = System.lineSeparator() + LINE_PREFIX;
    private static final String DIVIDER = "===================================================";

    /* ==================== User visible messages ==================== */

    private static final String MESSAGE_VERSION = "Contacts - Version 0.0";
    private static final String MESSAGE_WELCOME = "Welcome to Contacts!";
    private static final String MESSAGE_GOODBYE = "Exiting Contacts... Good bye!";
    private static final String MESSAGE_ENTER_COMMAND = "Enter command: ";
    private static final String MESSAGE_COMMAND_ENTERED = "[Command entered:%1$s]";
    private static final String MESSAGE_INVALID_COMMAND_FORMAT = "Invalid command format: %1$s " + LS + "%2$s";
    private static final String MESSAGE_PERSON_ADDED = "New person added: %1$s, Phone: %2$s, Email: %3$s";
    private static final String MESSAGE_CONTACTS_CLEARED = "Contacts have been cleared!";
    private static final String MESSAGE_PERSONS_FOUND = "%1$d persons found!";
    private static final String MESSAGE_DISPLAY_PERSON = "%1$s  Phone Number: %2$s  Email: %3$s";
    private static final String MESSAGE_DISPLAY_LIST_INDEX = "%1$d. ";

    private static final String MESSAGE_USAGE_DESCRIPTION = "%1$s: %2$s";
    private static final String MESSAGE_USAGE_PARAMETERS = "\tParameters: %1$s";
    private static final String MESSAGE_USAGE_EXAMPLE = "\tExample: %1$s";

    /* ==================== Command words and their usage info ==================== */

    private static final String COMMAND_ADD_WORD = "add";
    private static final String COMMAND_ADD_DESC = "Adds a person to contacts.";
    private static final String COMMAND_ADD_PARAMETERS = "NAME p/PHONE_NUMBER e/EMAIL";
    private static final String COMMAND_ADD_EXAMPLE = COMMAND_ADD_WORD + " John Doe p/98765432 e/johnd@gmail.com";

    private static final String COMMAND_FIND_WORD = "find";
    private static final String COMMAND_FIND_DESC = "Finds all persons whose names contain any of the specified "
            + "keywords (case-sensitive) and displays them as a list with index numbers.";
    private static final String COMMAND_FIND_PARAMETERS = "KEYWORD [MORE_KEYWORDS]";
    private static final String COMMAND_FIND_EXAMPLE = COMMAND_FIND_WORD + " alice bob charlie";

    private static final String COMMAND_LIST_WORD = "list";
    private static final String COMMAND_LIST_DESC = "Displays all persons as a list with index numbers.";
    private static final String COMMAND_LIST_EXAMPLE = COMMAND_LIST_WORD;

    private static final String COMMAND_CLEAR_WORD = "clear";
    private static final String COMMAND_CLEAR_DESC = "Clears all contacts.";
    private static final String COMMAND_CLEAR_EXAMPLE = COMMAND_CLEAR_WORD;

    private static final String COMMAND_EXIT_WORD = "exit";
    private static final String COMMAND_EXIT_DESC = "Exits the program.";
    private static final String COMMAND_EXIT_EXAMPLE = COMMAND_EXIT_WORD;

    private static final String COMMAND_HELP_WORD = "help";
    private static final String COMMAND_HELP_DESC = "Shows program usage instructions.";
    private static final String COMMAND_HELP_EXAMPLE = COMMAND_HELP_WORD;

    /* ==================== Person encoding ==================== */

    private static final String PERSON_DATA_PREFIX_PHONE = "p/";
    private static final String PERSON_DATA_PREFIX_EMAIL = "e/";
    private static final String EMAIL_REQUIRED_SYMBOL = "@";

    private static final int PERSON_DATA_COUNT = 3;
    private static final int PERSON_DATA_INDEX_NAME = 0;
    private static final int PERSON_DATA_INDEX_PHONE = 1;
    private static final int PERSON_DATA_INDEX_EMAIL = 2;

    /* ==================== Input parsing ==================== */

    private static final String COMMENT_LINE_MARKER = "#";
    private static final String WHITESPACE_REGEX = "\\s+";
    private static final int COMMAND_WORD_AND_ARGS_COUNT = 2;
    private static final int COMMAND_INDEX_WORD = 0;
    private static final int COMMAND_INDEX_ARGS = 1;

    /* ==================== Program state ==================== */

    private static final int MAX_PERSONS = 100;
    private static final Scanner SCANNER = new Scanner(System.in);

    /** Contacts stored as an array of [name, phone, email]. */
    private static String[][] contacts;
    private static int contactCount;

    public static void main(String[] args) {
        showWelcomeMessage();
        clearContacts();
        runCommandLoopUntilExitCommand();
    }

    /* ==================== Main command loop ==================== */

    private static void runCommandLoopUntilExitCommand() {
        while (true) {
            String userCommand = getUserInput();
            echoUserCommand(userCommand);
            String feedback = executeCommand(userCommand);
            showResultToUser(feedback);
        }
    }

    /**
     * Executes the given command and returns the feedback to show the user.
     */
    private static String executeCommand(String userCommand) {
        final String[] commandWordAndArgs = splitCommandWordAndArgs(userCommand);
        final String commandWord = commandWordAndArgs[COMMAND_INDEX_WORD];
        final String commandArgs = commandWordAndArgs[COMMAND_INDEX_ARGS];
        switch (commandWord) {
        case COMMAND_ADD_WORD:
            return executeAddPerson(commandArgs);
        case COMMAND_LIST_WORD:
            return executeListAllPersons();
        case COMMAND_CLEAR_WORD:
            return executeClearContacts();
        case COMMAND_HELP_WORD:
            return getUsageInfoForAllCommands();
        case COMMAND_EXIT_WORD:
            executeExitProgram();
            // Fallthrough: executeExitProgram() never returns.
        default:
            return getMessageForInvalidCommandInput(commandWord, getUsageInfoForUnknownCommand());
        }
    }

    /**
     * Splits raw user input into the command word and its arguments,
     * using an empty string for the arguments when none are given.
     */
    private static String[] splitCommandWordAndArgs(String userCommand) {
        final String[] split = userCommand.trim().split(WHITESPACE_REGEX, COMMAND_WORD_AND_ARGS_COUNT);
        if (split.length == COMMAND_WORD_AND_ARGS_COUNT) {
            return split;
        }
        return new String[]{split[COMMAND_INDEX_WORD], ""};
    }

    /* ==================== Command implementations ==================== */

    private static String executeAddPerson(String commandArgs) {
        final String[] person = decodePersonFromString(commandArgs);
        if (person == null) {
            return getMessageForInvalidCommandInput(COMMAND_ADD_WORD, getUsageInfoForAddCommand());
        }
        addPersonToContacts(person);
        return getMessageForSuccessfulAddPerson(person);
    }

    private static String executeListAllPersons() {
        showToUser(getAllPersonsAsString());
        return String.format(MESSAGE_PERSONS_FOUND, contactCount);
    }

    private static String executeClearContacts() {
        clearContacts();
        return MESSAGE_CONTACTS_CLEARED;
    }

    private static void executeExitProgram() {
        showToUser(MESSAGE_GOODBYE, DIVIDER, DIVIDER);
        System.exit(0);
    }

    /* ==================== Contacts storage ==================== */

    private static void clearContacts() {
        contacts = new String[MAX_PERSONS][PERSON_DATA_COUNT];
        contactCount = 0;
    }

    private static void addPersonToContacts(String[] person) {
        contacts[contactCount] = person;
        contactCount++;
    }

    /** Renders all stored contacts as an indexed, printable list. */
    private static String getAllPersonsAsString() {
        final StringBuilder messageAccumulator = new StringBuilder();
        for (int i = 0; i < contactCount; i++) {
            final int displayIndex = i + 1;
            messageAccumulator.append('\t')
                    .append(String.format(MESSAGE_DISPLAY_LIST_INDEX, displayIndex))
                    .append(getPersonAsString(contacts[i]))
                    .append(LS);
        }
        return messageAccumulator.toString();
    }

    private static String getPersonAsString(String[] person) {
        return String.format(MESSAGE_DISPLAY_PERSON,
                person[PERSON_DATA_INDEX_NAME],
                person[PERSON_DATA_INDEX_PHONE],
                person[PERSON_DATA_INDEX_EMAIL]);
    }

    /* ==================== Person decoding ==================== */

    /**
     * Decodes a person from the arguments of an add command.
     *
     * @return the decoded person, or null if the arguments are not a valid person
     */
    private static String[] decodePersonFromString(String encoded) {
        if (!isPersonDataExtractableFrom(encoded)) {
            return null;
        }
        final String[] person = new String[PERSON_DATA_COUNT];
        person[PERSON_DATA_INDEX_NAME] = extractNameFromPersonString(encoded);
        person[PERSON_DATA_INDEX_PHONE] = extractPhoneFromPersonString(encoded);
        person[PERSON_DATA_INDEX_EMAIL] = extractEmailFromPersonString(encoded);
        return isPersonDataValid(person) ? person : null;
    }

    /** Returns true if the string splits into exactly one non-empty value per person detail. */
    private static boolean isPersonDataExtractableFrom(String encoded) {
        final String matchAnyPersonDataPrefix = PERSON_DATA_PREFIX_PHONE + '|' + PERSON_DATA_PREFIX_EMAIL;
        final String[] splitArgs = encoded.trim().split(matchAnyPersonDataPrefix);
        if (splitArgs.length != PERSON_DATA_COUNT) {
            return false;
        }
        for (String arg : splitArgs) {
            if (arg.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** The name is the leading substring up to the first data prefix. */
    private static String extractNameFromPersonString(String encoded) {
        final int indexOfFirstPrefix = Math.min(indexOfEmailPrefix(encoded), indexOfPhonePrefix(encoded));
        return encoded.substring(0, indexOfFirstPrefix).trim();
    }

    private static String extractPhoneFromPersonString(String encoded) {
        return extractValueAfterPrefix(encoded, PERSON_DATA_PREFIX_PHONE,
                indexOfPhonePrefix(encoded), indexOfEmailPrefix(encoded));
    }

    private static String extractEmailFromPersonString(String encoded) {
        return extractValueAfterPrefix(encoded, PERSON_DATA_PREFIX_EMAIL,
                indexOfEmailPrefix(encoded), indexOfPhonePrefix(encoded));
    }

    /**
     * Extracts the value that follows {@code prefix}: it runs to the end of the string if this
     * detail is the last one, otherwise it stops where the other detail's prefix begins.
     */
    private static String extractValueAfterPrefix(String encoded, String prefix,
                                                  int indexOfPrefix, int indexOfOtherPrefix) {
        final int endOfValue = indexOfPrefix > indexOfOtherPrefix ? encoded.length() : indexOfOtherPrefix;
        return encoded.substring(indexOfPrefix, endOfValue).trim().replace(prefix, "");
    }

    private static int indexOfPhonePrefix(String encoded) {
        return encoded.indexOf(PERSON_DATA_PREFIX_PHONE);
    }

    private static int indexOfEmailPrefix(String encoded) {
        return encoded.indexOf(PERSON_DATA_PREFIX_EMAIL);
    }

    private static boolean isPersonDataValid(String[] person) {
        return !person[PERSON_DATA_INDEX_NAME].isEmpty()
                && !person[PERSON_DATA_INDEX_PHONE].isEmpty()
                && !person[PERSON_DATA_INDEX_EMAIL].isEmpty()
                && person[PERSON_DATA_INDEX_EMAIL].contains(EMAIL_REQUIRED_SYMBOL);
    }

    /* ==================== User interaction ==================== */

    private static void showWelcomeMessage() {
        showToUser(DIVIDER, DIVIDER, MESSAGE_VERSION, MESSAGE_WELCOME, DIVIDER);
    }

    /** Reads a command from the user, skipping blank lines and comment lines. */
    private static String getUserInput() {
        System.out.print(LINE_PREFIX + MESSAGE_ENTER_COMMAND);
        String inputLine = SCANNER.nextLine();
        while (isIgnorableInputLine(inputLine)) {
            inputLine = SCANNER.nextLine();
        }
        return inputLine;
    }

    private static boolean isIgnorableInputLine(String inputLine) {
        final String trimmedLine = inputLine.trim();
        return trimmedLine.isEmpty() || trimmedLine.startsWith(COMMENT_LINE_MARKER);
    }

    private static void echoUserCommand(String userCommand) {
        showToUser(String.format(MESSAGE_COMMAND_ENTERED, userCommand));
    }

    private static void showResultToUser(String feedback) {
        showToUser(feedback, DIVIDER);
    }

    private static void showToUser(String... messages) {
        for (String message : messages) {
            System.out.println(LINE_PREFIX + message);
        }
    }

    /* ==================== Usage info ==================== */

    private static String getMessageForInvalidCommandInput(String commandWord, String correctUsageInfo) {
        return String.format(MESSAGE_INVALID_COMMAND_FORMAT, commandWord, correctUsageInfo);
    }

    private static String getMessageForSuccessfulAddPerson(String[] person) {
        return String.format(MESSAGE_PERSON_ADDED,
                person[PERSON_DATA_INDEX_NAME],
                person[PERSON_DATA_INDEX_PHONE],
                person[PERSON_DATA_INDEX_EMAIL]);
    }

    /** Usage info shown by the help command. */
    private static String getUsageInfoForAllCommands() {
        return getUsageInfoForAddCommand() + LS
                + getUsageInfoForListCommand() + LS
                + getUsageInfoForClearCommand() + LS
                + getUsageInfoForExitCommand() + LS + LS
                + getUsageInfoForHelpCommand();
    }

    /**
     * Usage info shown when an unknown command is entered. It also documents find, and squeezes
     * the exit and help entries onto one line each, as the original program did.
     */
    private static String getUsageInfoForUnknownCommand() {
        return getUsageInfoForAddCommand() + LS
                + getUsageInfoForFindCommand() + LS
                + getUsageInfoForListCommand() + LS
                + getUsageInfoForClearCommand() + LS
                + getCompactUsageInfoFor(COMMAND_EXIT_WORD, COMMAND_EXIT_DESC, COMMAND_EXIT_EXAMPLE) + LS
                + getCompactUsageInfoFor(COMMAND_HELP_WORD, COMMAND_HELP_DESC, COMMAND_HELP_EXAMPLE);
    }

    private static String getUsageInfoForAddCommand() {
        return getUsageInfoFor(COMMAND_ADD_WORD, COMMAND_ADD_DESC, COMMAND_ADD_PARAMETERS, COMMAND_ADD_EXAMPLE) + LS;
    }

    private static String getUsageInfoForFindCommand() {
        return getUsageInfoFor(COMMAND_FIND_WORD, COMMAND_FIND_DESC, COMMAND_FIND_PARAMETERS, COMMAND_FIND_EXAMPLE) + LS;
    }

    private static String getUsageInfoForListCommand() {
        return getUsageInfoFor(COMMAND_LIST_WORD, COMMAND_LIST_DESC, null, COMMAND_LIST_EXAMPLE) + LS;
    }

    private static String getUsageInfoForClearCommand() {
        return getUsageInfoFor(COMMAND_CLEAR_WORD, COMMAND_CLEAR_DESC, null, COMMAND_CLEAR_EXAMPLE) + LS;
    }

    private static String getUsageInfoForExitCommand() {
        return getUsageInfoFor(COMMAND_EXIT_WORD, COMMAND_EXIT_DESC, null, COMMAND_EXIT_EXAMPLE);
    }

    private static String getUsageInfoForHelpCommand() {
        return getUsageInfoFor(COMMAND_HELP_WORD, COMMAND_HELP_DESC, null, COMMAND_HELP_EXAMPLE);
    }

    /** Builds a usage entry: description, optional parameters, then example, one per line. */
    private static String getUsageInfoFor(String commandWord, String description, String parameters, String example) {
        final StringBuilder usage = new StringBuilder();
        usage.append(String.format(MESSAGE_USAGE_DESCRIPTION, commandWord, description)).append(LS);
        if (parameters != null) {
            usage.append(String.format(MESSAGE_USAGE_PARAMETERS, parameters)).append(LS);
        }
        usage.append(String.format(MESSAGE_USAGE_EXAMPLE, example));
        return usage.toString();
    }

    /** Builds a usage entry with the description and example on the same line. */
    private static String getCompactUsageInfoFor(String commandWord, String description, String example) {
        return String.format(MESSAGE_USAGE_DESCRIPTION, commandWord, description)
                + String.format(MESSAGE_USAGE_EXAMPLE, example);
    }
}
