package ci553.happyshop.client.picker;

import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WinPosManager;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// The PickerView class represents the user interface for the order picker
// It contains two main views: one for displaying the order map and another for displaying order details
public class PickerView  {
    public PickerController pickerController;

    private final int WIDTH = UIStyle.pickerWinWidth;
    private final int HEIGHT = UIStyle.pickerWinHeight;

    private Scene scene;
    private VBox vbOrderMapRoot;
    private VBox vbOrderDetailRoot;

    //Three UI controls need updating when program going on
    private TextArea taOrderMap = new TextArea();
        // TextArea for displaying a list of orders and their states(orderId → state)
    private TextArea taOrderDetail = new TextArea();
        // TextArea for displaying detailed information about an order after it is assigned to this picker
    private Label laOrderDetailRootTitle;
        // Label used as the title for the Order Detail root
        // Reminds the picker not to close the window if the order hasn't been collected by the customer

    // Starts the PickerView by creating the order map and order detail roots,
    // setting up the scene, and displaying the window
    public void start(Stage window) {
        vbOrderMapRoot = createOrderMapRoot();
        vbOrderDetailRoot = createOrderDetailRoot();
        scene = new Scene(vbOrderMapRoot, WIDTH, HEIGHT);
        window.setScene(scene);
        window.setTitle("🛒 HappyShop Order Picker");
        WinPosManager.registerWindow(window,WIDTH,HEIGHT); //calculate position x and y for this window
        window.show();

        // Set the window close request to prevent closing if the order is not collected
        window.setOnCloseRequest(event -> {
            if (!taOrderDetail.getText().equals("")) {
                event.consume(); // Prevent window from closing
                laOrderDetailRootTitle.setText("Pls complete the order before closing.");
            }
        });
    }

    // Creates the root layout for displaying the order map, including a title label,
    // a text area for the order map, and a button to pick the next order
    private VBox createOrderMapRoot() {
        Label laOrderMapRootTitle = new Label("Orders Waiting for Processing");
        laOrderMapRootTitle.setStyle(UIStyle.labelTitleStyle);

        taOrderMap.setEditable(false);
        taOrderMap.setPrefSize(WIDTH, HEIGHT - 100);
        taOrderMap.setStyle(UIStyle.textFieldStyle);

        Button btnPickNextOrder = new Button("Pick Next Order");
        btnPickNextOrder.setOnAction(this::buttonClicked);
        btnPickNextOrder.setStyle(UIStyle.buttonStyle);

        VBox vbOrdersListRoot = new VBox(15, laOrderMapRootTitle, taOrderMap, btnPickNextOrder);
        vbOrdersListRoot.setAlignment(Pos.TOP_CENTER);
        vbOrdersListRoot.setStyle(UIStyle.rootStyleYellow);

        return vbOrdersListRoot;
    }

    // Creates the root layout for displaying the order details, including a title label,
    // a text area for the order details, and a button to mark the order as collected
    private VBox createOrderDetailRoot() {
        laOrderDetailRootTitle = new Label("Progressing Order Details");
        laOrderDetailRootTitle.setStyle(UIStyle.labelTitleStyle);

        taOrderDetail.setEditable(false);
        taOrderDetail.setPrefSize(WIDTH, HEIGHT - 100);
        taOrderDetail.setStyle(UIStyle.textFieldStyle);

        Button btnCollected = new Button("Customer Collected");
        btnCollected.setOnAction(this::buttonClicked);
        btnCollected.setStyle(UIStyle.buttonStyle);

        VBox vbOrderDetailsRoot = new VBox(15, laOrderDetailRootTitle, taOrderDetail, btnCollected);
        vbOrderDetailsRoot.setAlignment(Pos.TOP_CENTER);
        vbOrderDetailsRoot.setStyle(UIStyle.rootStyleBlue);

        return vbOrderDetailsRoot;
    }

    // Handles button click events for the "Pick Next Order" and "Customer Collected" buttons
    private void buttonClicked(ActionEvent event) {
        Button button = (Button) event.getSource();
        String btnText = button.getText();
        // Based on the button's text, performs the appropriate action and switches the displayed root.
        switch (btnText) {
            case "Pick Next Order":
                scene.setRoot(vbOrderDetailRoot); // switch to OrderDetailRoot
                pickerController.doPickNextOrder();
                break;
            case "Customer Collected":
                pickerController.doCollected();
                scene.setRoot(vbOrderMapRoot); // switch back to orderMapRoot
                break;
        }
    }

    // Just updates the order map and order detail text areas with the provided text
    void update(String orderMapText, String orderDetailText) {
        taOrderMap.setText(orderMapText);
        taOrderDetail.setText(orderDetailText);
        laOrderDetailRootTitle.setText("Progressing Order Details");
    }
}
