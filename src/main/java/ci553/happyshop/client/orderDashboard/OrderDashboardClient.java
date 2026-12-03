package ci553.happyshop.client.orderDashboard;

import javafx.application.Application;
import javafx.stage.Stage;

// This class is a standalone JavaFX application that launches the OrderDashboard client
public class OrderDashboardClient extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage window) {
        OrderDashboard orderDashboard = new OrderDashboard();
        orderDashboard.registerWithOrderHub();
    }
}
