package ci553.happyshop.client.customer;

import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WinPosManager;
import ci553.happyshop.utility.WindowBounds;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

public class CustomerView  {
    public CustomerController cusController;

    private final int WIDTH = UIStyle.customerWinWidth;
    private final int HEIGHT = UIStyle.customerWinHeight;
    private final int COLUMN_WIDTH = WIDTH / 2 - 10;

    // Top-level layout manager
    private HBox hbRoot;
    // vbTrolleyPage and vbReceiptPage is created once and reused to avoid unnecessary recreation of the same layout
    private VBox vbTrolleyPage;
    private VBox vbReceiptPage;

    // For user input on the search page. Made accessible so it can be accessed or modified by CustomerModel
    TextField tfId;
    // Part of the product description for user input on the search page
    TextField tfKeyword;

    // Four UI controls needs updating when program going on
    private ImageView ivProduct; // Image area in searchPage
    private Label lbProductText; // Product text info in searchPage
    private TextArea taTrolley; // In trolley Page
    private TextArea taReceipt; // In receipt page

    // Holds a reference to this CustomerView window for future access and management
    // (e.g., positioning the removeProductNotifier when needed)
    private Stage viewWindow;

    // Starts the CustomerView by creating and displaying the main window with its components
    public void start(Stage window) {
        VBox vbSearchPage = createSearchPage();
        vbTrolleyPage = CreateTrolleyPage();
        vbReceiptPage = createReceiptPage();

        // Create a divider line
        Line line = new Line(0, 0, 0, HEIGHT);
        line.setStrokeWidth(4);
        line.setStroke(Color.PINK);
        VBox lineContainer = new VBox(line);
        lineContainer.setPrefWidth(4); // Give it some space
        lineContainer.setAlignment(Pos.CENTER);

        // Creates the root layout with the search page, divider line, and trolley page
        hbRoot = new HBox(10, vbSearchPage, lineContainer, vbTrolleyPage);
        hbRoot.setAlignment(Pos.CENTER);
        hbRoot.setStyle(UIStyle.rootStyleGreen);

        Scene scene = new Scene(hbRoot, WIDTH, HEIGHT);
        window.setScene(scene);
        window.setTitle("🛒 HappyShop Standard Customer Client");
        // Calculate position x and y for this window
        WinPosManager.registerWindow(window,WIDTH,HEIGHT);
        window.show();
        // Sets viewWindow to this window for future reference and management
        viewWindow=window;
    }

    // Creates the search page layout with input fields, buttons, and product display area
    private VBox createSearchPage() {
        // Create a title label for the search page
        Label laPageTitle = new Label("🔍 Browse & Search Products 🔍");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        // Create a label and text field for the product ID search
        Label laId = new Label("ID:" + " ".repeat(11));
        laId.setStyle(UIStyle.labelStyle);
        tfId = new TextField();
        tfId.setPromptText("eg. 0001");
        tfId.setStyle(UIStyle.customerTextFieldStyle);
        HBox hbId = new HBox(10, laId, tfId);

        // Create a label and text field for the keyword search
        Label laKeyword = new Label("Keyword:");
        laKeyword.setStyle(UIStyle.labelStyle);
        tfKeyword = new TextField();
        tfKeyword.setPromptText("Part of pro_desc (opt task)");
        tfKeyword.setStyle(UIStyle.customerTextFieldStyle);
        HBox hbName = new HBox(10, laKeyword, tfKeyword);

        // Create left-side spacing so that this HBox aligns with others in the layout.
        Label laPlaceHolder = new Label(  " ".repeat(15));
        Button btnSearch = new Button("Search");
        btnSearch.setStyle(UIStyle.buttonStyle);
        btnSearch.setOnAction(this::buttonClicked);
        Button btnAddToTrolley = new Button("Add to Trolley");
        btnAddToTrolley.setStyle(UIStyle.buttonStyle);
        btnAddToTrolley.setOnAction(this::buttonClicked);
        HBox hbBtns = new HBox(10, laPlaceHolder,btnSearch, btnAddToTrolley);

        // Create an ImageView for displaying the product image and a Label for showing product information
        ivProduct = new ImageView("imageHolder.jpg");
        ivProduct.setFitHeight(60);
        ivProduct.setFitWidth(60);
        // Image keeps its original shape and fits inside 60×60
        ivProduct.setPreserveRatio(true);
        // Make it smooth and nice-looking
        ivProduct.setSmooth(true);

        // Create a Label for displaying product information text
        lbProductText = new Label("Thank you for shopping with us.");
        lbProductText.setWrapText(true);
        lbProductText.setMinHeight(Label.USE_PREF_SIZE);  // Allow auto-resize
        lbProductText.setStyle(UIStyle.labelMulLineStyle);
        HBox hbSearchResult = new HBox(5, ivProduct, lbProductText);
        hbSearchResult.setAlignment(Pos.CENTER_LEFT);

        // Create a VBox to hold all the components of the search page,
        // including the title, input fields, buttons, and product display area
        VBox vbSearchPage = new VBox(15, laPageTitle, hbId, hbName, hbBtns, hbSearchResult);
        vbSearchPage.setPrefWidth(COLUMN_WIDTH);
        vbSearchPage.setAlignment(Pos.TOP_CENTER);
        vbSearchPage.setStyle("-fx-padding: 15px;");

        return vbSearchPage;
    }

    // Creates the trolley page layout with a title, text area for displaying trolley contents, and buttons for user actions
    private VBox CreateTrolleyPage() {
        // Create a title label for the trolley page
        Label laPageTitle = new Label("🛒🛒  Trolley 🛒🛒");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        // Create a text area for displaying the contents of the trolley
        taTrolley = new TextArea();
        taTrolley.setEditable(false);
        taTrolley.setPrefSize(WIDTH/2, HEIGHT-150);
        // ^^^ Changed from -50 to -150

        // Create buttons for user actions: Cancel, Check Out, and Order History
        Button btnCancel = new Button("Cancel");
        btnCancel.setMaxWidth(Double.MAX_VALUE);
        btnCancel.setOnAction(this::buttonClicked);
        btnCancel.setStyle(UIStyle.buttonStyle);

        // Create a button for checking out the trolley
        Button btnCheckout = new Button("Check Out");
        btnCheckout.setMaxWidth(Double.MAX_VALUE);
        btnCheckout.setOnAction(this::buttonClicked);
        btnCheckout.setStyle(UIStyle.buttonStyle);

        // New button for order history
        Button btnHistory = new Button("Order History");
        btnHistory.setMaxWidth(Double.MAX_VALUE);
        btnHistory.setOnAction(this::buttonClicked);
        btnHistory.setStyle(UIStyle.buttonStyle);

        // Create a VBox to hold the buttons vertically with spacing and alignment
        VBox hbBtns = new VBox(8, btnCancel,btnCheckout, btnHistory);
        // Changed from 10 to 8
        hbBtns.setStyle("-fx-padding: 10px;");
        // Changed from 15px to 10px
        hbBtns.setAlignment(Pos.CENTER);

        // Create a VBox to hold the entire trolley page layout, including the title, text area, and buttons
        vbTrolleyPage = new VBox(10, laPageTitle, taTrolley, hbBtns);
        // Changed from 15 to 10
        vbTrolleyPage.setPrefWidth(COLUMN_WIDTH);
        vbTrolleyPage.setAlignment(Pos.TOP_CENTER);
        vbTrolleyPage.setStyle("-fx-padding: 15px;");

        return vbTrolleyPage;
    }

    // Creates the receipt page layout with a title, text area for displaying the receipt,
    // and a button to close the receipt and return to the trolley page
    private VBox createReceiptPage() {
        // Create a title label for the receipt page
        Label laPageTitle = new Label("Receipt");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        // Create a text area for displaying the receipt contents
        taReceipt = new TextArea();
        taReceipt.setEditable(false);
        taReceipt.setPrefSize(WIDTH/2, HEIGHT-50);

        // Create a button for closing the receipt and returning to the trolley page
        Button btnCloseReceipt = new Button("OK & Close");
        btnCloseReceipt.setStyle(UIStyle.buttonStyle);
        btnCloseReceipt.setOnAction(this::buttonClicked);

        // Create a VBox to hold the entire receipt page layout, including the title, text area, and close button
        vbReceiptPage = new VBox(15, laPageTitle, taReceipt, btnCloseReceipt);
        vbReceiptPage.setPrefWidth(COLUMN_WIDTH);
        vbReceiptPage.setAlignment(Pos.TOP_CENTER);
        vbReceiptPage.setStyle(UIStyle.rootStyleYellow);

        return vbReceiptPage;
    }

    // Handles button click events by determining the action based on the button's text
    private void buttonClicked(ActionEvent event) {
        Button btn = (Button)event.getSource();
        String action = btn.getText();
        if(action.equals("Add to Trolley")){
            showTrolleyOrReceiptPage(vbTrolleyPage); //ensure trolleyPage shows if the last customer did not close their receiptPage
        }
        if(action.equals("OK & Close")){
            showTrolleyOrReceiptPage(vbTrolleyPage);
        }
        // Triggers the new history method
        if(action.equals("Order History")) {
            showTrolleyOrReceiptPage(vbReceiptPage);
        }
        cusController.doAction(action);
    }

    // Updates the UI stuff with the provided product image, product text information, trolley contents, and receipt
    public void update(String productImageName, String productTextInfo, String trolley, String receipt) {
        ivProduct.setImage(new Image(productImageName));
        lbProductText.setText(productTextInfo);
        taTrolley.setText(trolley);
        // If the receipt is not empty, it shows the receipt page and
        // updates the receipt text area with the provided receipt content
        if (!receipt.equals("")) {
            showTrolleyOrReceiptPage(vbReceiptPage);
            taReceipt.setText(receipt);
        }
    }

    // Replaces the last child of hbRoot with the specified page
    // The last child is either vbTrolleyPage or vbReceiptPage
    private void showTrolleyOrReceiptPage(Node pageToShow) {
        int lastIndex = hbRoot.getChildren().size() - 1;
        if (lastIndex >= 0) {
            hbRoot.getChildren().set(lastIndex, pageToShow);
        }
    }

    // Returns the current bounds of the CustomerView window, including its position and size, as a WindowBounds object.
    WindowBounds getWindowBounds() {
        return new WindowBounds(viewWindow.getX(), viewWindow.getY(),
                  viewWindow.getWidth(), viewWindow.getHeight());
    }
}
