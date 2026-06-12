package App;

import common.auth.MainLoginPageTest;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            MainLoginPageTest loginPage = new MainLoginPageTest();
        });
    }
}