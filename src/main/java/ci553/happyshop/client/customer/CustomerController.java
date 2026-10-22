package ci553.happyshop.client.customer;

import javafx.scene.media.AudioClip;

public class CustomerController {
    public CustomerModel cusModel;

    private AudioClip clickSound;

    public CustomerController() {
        try {
            var resource = getClass().getResource("/click1.wav");
            if (resource != null) {
                clickSound = new AudioClip(resource.toExternalForm());
            } else {
                java.io.File file = new java.io.File("src/main/resources/click1.wav");
                if (file.exists()) {
                    clickSound = new AudioClip(file.toURI().toString());
                }
            }
        } catch (Exception e) {
            System.out.println("Audio load warning: " + e.getMessage());
        }
    }

    public void doAction(String action) {
        if (clickSound != null) {
            clickSound.play();
        }

        switch (action) {
            case "Search":
                cusModel.search();
                break;
            case "Add to Trolley":
                cusModel.addToTrolley();
                break;
            case "Cancel":
                cusModel.cancel();
                break;
            case "Check Out":
                cusModel.checkOut();
                break;
            case "OK & Close":
                cusModel.closeReceipt();
                break;
            case "Order History":
                cusModel.showOrderHistory();
                break;
            // New case for order history
        }
    }
}