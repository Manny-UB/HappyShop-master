package ci553.happyshop.client.customer;

import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.storageAccess.DatabaseRWCreator;
import javafx.application.Application;
import javafx.stage.Stage;

public class CustomerClient extends Application {

    static void main(String[] args) {
        launch(args);
    }

    // Starts the Customer Client application by initialising the database access, view, controller, and model components
    @Override
    public void start(Stage window) {
        DatabaseRW databaseRW = DatabaseRWCreator.createDatabaseRW();

        CustomerView cusView = new CustomerView();
        CustomerController cusController = new CustomerController();
        CustomerModel cusModel = new CustomerModel(databaseRW);

        cusView.cusController = cusController;
        cusController.cusModel = cusModel;
        cusModel.cusView = cusView;
        cusView.start(window);
    }
}
