package ci553.happyshop.client.picker;

import javafx.application.Application;
import javafx.stage.Stage;

// This class is a standalone JavaFX application that launches the Picker client
public class PickerClient extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    // Starts the Picker Client application by initializing the model, view, and controller components
    @Override
    public void start(Stage window) {
        PickerModel pickerModel = new PickerModel();
        PickerView pickerView = new PickerView();
        PickerController pickerController = new PickerController();

        pickerView.pickerController = pickerController;
        pickerController.pickerModel = pickerModel;
        pickerModel.pickerView = pickerView;

        pickerModel.registerWithOrderHub();
        pickerView.start(window);
    }
}
