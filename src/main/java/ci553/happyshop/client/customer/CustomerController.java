package ci553.happyshop.client.customer;

import javafx.scene.media.AudioClip;

public class CustomerController {

    public CustomerModel cusModel;
    private AudioClip clickSound;

    // Constructor for CustomerController that loads a click sound effect
    public CustomerController() {
        try {
            var resource = getClass().getResource("/click1.wav");
            if (resource != null) {
                clickSound = new AudioClip(resource.toExternalForm());
            // If the resource is not found, it attempts to load the sound from a file path
            } else {
                java.io.File file = new java.io.File("src/main/resources/click1.wav");
                if (file.exists()) {
                    clickSound = new AudioClip(file.toURI().toString());
                }
            }
        // If any exception occurs during the loading of the sound, it prints this warning message
        } catch (Exception e) {
            System.out.println("Audio load warning: " + e.getMessage());
        }
    }

    // When an action is performed in the view, this method is called to handle it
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
            // New case for order history
            case "Order History":
                cusModel.showOrderHistory();
                break;
        }
    }
}