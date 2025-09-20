public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            ProductDatabase db = new ProductDatabase();
            OrderManager orderManager = new OrderManager();

            // If a remembered session exists, jump straight in.
            if (!LoginPage.tryAutoLogin(db, orderManager)) {
                new LoginPage(db, orderManager).setVisible(true);
            }
        });
    }
}
