// This is the first file that starts our project.
public class ApplicationLauncher {

    // Main method runs when we start the program.
    public static void main(String[] args) {

        // Apply the shared font and color defaults before opening any window.
        UiTheme.installGlobalDefaults();

        // This opens the main menu window.
        new MainMenu();
    }
}
