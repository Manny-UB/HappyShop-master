package ci553.happyshop.client.customer;

import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WindowBounds;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class RemoveProductNotifier {

    // Tracking the window of cusView
    public CustomerView cusView;

    private static int WIDTH = UIStyle.removeProNotifierWinWidth;
    private static int HEIGHT = UIStyle.removeProNotifierWinHeight;

    // Window for ProductRemovalNotifier
    private Stage window;
    // Scene for ProductRemovalNotifier
    private Scene scene;
    // TextArea to display removal products messages
    private TextArea taRemoveMsg;

    // Create the Scene (only once)
    private void createScene() {
        Label laTitle = new Label("\u26A0 Some changes have been made to your trolley.");
        laTitle.setStyle(UIStyle.alertTitleLabelStyle);

        taRemoveMsg = new TextArea();
        taRemoveMsg.setEditable(false);
        taRemoveMsg.setWrapText(true);
        taRemoveMsg.setPrefHeight(80);
        taRemoveMsg.setStyle(UIStyle.alertContentTextAreaStyle);

        Label laCustomerAction = new Label(customerActionBuilder());
        laCustomerAction.setWrapText(true);
        laCustomerAction.setStyle(UIStyle.alertContentUserActionStyle);

        Button btnOk = new Button("Ok");
        btnOk.setStyle(UIStyle.alertBtnStyle);
        btnOk.setOnAction(e -> {
            window.close();
        });

        // HBox: Customer action Label + OK button
        HBox hbCustomerAction = new HBox(20, laCustomerAction, btnOk);
        hbCustomerAction.setAlignment(Pos.CENTER_LEFT);

        // Top level GridPane layout
        GridPane pane = new GridPane();
        pane.setHgap(5);
        pane.setVgap(5);

        pane.add(laTitle, 0, 0);
        pane.add(taRemoveMsg, 0, 1);
        pane.add(hbCustomerAction, 0, 2);
        pane.setStyle(UIStyle.rootStyleGray);

        scene = new Scene(pane, WIDTH, HEIGHT);
    }

    // Build the customer action message to be displayed in the notifier
    private String customerActionBuilder(){
        StringBuilder actions = new StringBuilder(" \u26A1 You can now: \n");
        actions.append("\u2022 Checkout your trolley as it is \n");
        actions.append("\u2022 Re-add the removed products (up to the available quantity) \n");
        actions.append("\u2022 Or cancel your trolley if you no longer wish to proceed.\n");
        actions.append("Thank you for understanding! \n");

        return  actions.toString();
    }

    // Create the window if not exists
    // Also recreate a window if the user closed it with messages in it
    private void createWindow() {
        if (scene == null) {
            createScene();  //create scene if not exists
        }

        window = new Stage();
        window.initModality(Modality.NONE);
        window.setTitle("🛒Products removal notifier");
        window.setScene(scene);

        // Get bounds of betterCustomer window which triggers the ProductRemovalNotifier
        // so that we can put the ProductRemovalNotifier at a suitable position
        WindowBounds bounds = cusView.getWindowBounds();
        // Position to the right of warehouse window
        window.setX(bounds.x + bounds.width -WIDTH -10);
        window.setY(bounds.y + bounds.height / 2 + 40);
        window.show();
    }

    // Show remove product message
    public void showRemovalMsg(String removalMsg) {
        if (window ==null ||!window.isShowing() ) {
            // Create window if not closed by the user
            createWindow();
        }

        // Updates the error message
        taRemoveMsg.setText(removalMsg);
        // Brings the window to the front if it's already open
        window.toFront();
    }

    // Close the notifier window if it's open
    public void closeNotifierWindow() {
        if (window != null && window.isShowing()) {
            window.close();
        }
    }
}
