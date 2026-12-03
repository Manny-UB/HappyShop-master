package ci553.happyshop.client.warehouse;

import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WindowBounds;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

// - The alert simulator is a custom JavaFX window that displays error messages to the user
// - It is designed to be non-blocking, visually customisable, and efficient in its resource usage
// - It is used to provide immediate feedback for input validation errors and database operation failures without blocking the rest of the application
// - The window is created and shown only when needed, and the scene is created only once for efficiency
// - The window is closed when the user acknowledges the message, and it can be reused for subsequent alerts without recreating the scene
public class AlertSimulator {
    private static int WIDTH = UIStyle.AlertSimulatorWinWidth;
    private static int HEIGHT = UIStyle.AlertSimulatorWinHeight;

    public WarehouseView warehouseView;
    private  Stage window; // Window for AlertSimulator
    private  Scene scene; // Scene for AlertSimulator
    private TextArea taErrorMsg;// Label to display error messages

    // Create the Scene (only once)
    private  void createScene() {
        Label laTitle = new Label("\u26A0 Action cannot be completed"); // for emoji ⚠️
        laTitle.setStyle(UIStyle.alertTitleLabelStyle); //red

        taErrorMsg = new TextArea();
        taErrorMsg.setEditable(false);
        taErrorMsg.setWrapText(true);// text wraps if long
        taErrorMsg.setStyle(UIStyle.alertContentTextAreaStyle);

        VBox vbLaTaMsg = new VBox(3, laTitle, taErrorMsg); 
        vbLaTaMsg.setAlignment(Pos.CENTER_LEFT); // Wrap two labels in a VBox to align it left

        Button btnOk = new Button("Ok");
        btnOk.setStyle(UIStyle.alertBtnStyle);
        HBox hbBtnOk = new HBox(btnOk);
        hbBtnOk.setAlignment(Pos.CENTER); //aligned to right
        btnOk.setOnAction(e -> {
            window.close();
        });

        VBox vb = new VBox(2,vbLaTaMsg, hbBtnOk);
        vb.setAlignment(Pos.CENTER);
        vb.setStyle(UIStyle.rootStyleGray);
        scene = new Scene(vb, WIDTH,HEIGHT);
    }

    // Create the window if not exists
    // Also recreate a window if the user closed it with error message in it
    private  void createWindow() {
        if (scene == null) {
            createScene();  //create scene if not exists
        }

        window = new Stage();
        window.initModality(Modality.NONE);
        window.initStyle(StageStyle.UNDECORATED); // No title bar
        // window.setTitle("\uD83C\uDFEC input error message"); // for icon
        window.setScene(scene);

        // Get bounds of warehouse window which trigers the alertSimulator
        // so that we can put the alertSimulator on top of it and at a suitable position
        WindowBounds bounds = warehouseView.getWindowBounds();
        window.setX(bounds.x + bounds.width-10);
        window.setY(bounds.y + UIStyle.HistoryWinHeight+30);
        window.show();
    }

    // Show error message in the alert window
    public  void showErrorMsg(String errorMsg) {
        if (window ==null ||!window.isShowing() ) {
            createWindow(); // create window if not exists
        }

        // laErrorMsg.setText(errorMsg); // Update the error message
        taErrorMsg.setText(errorMsg); // Update the error message
        window.toFront(); // Bring the window to the front if it's already open
    }

    /**
     * Closes the alert window.
     *
     * The purpose of this method is to provide a way to close the alert window from outside the AlertSimulator class,
     * when it is no longer needed (e.g., after canceling or submitting an action while the alert window is still showing
     * from a previous error).
     */

    // Closes the alert window if it is currently open

    // The purpose of this method is to provide a way to close the alert window from outside the AlertSimulator class,
    // when it is no longer needed (e.g., after cancelling or submitting an action
    // while the alert window is still showing from a previous error)
    public  void closeAlertSimulatorWindow() {
        if (window != null && window.isShowing()) {
            window.close();
        }
    }
}
