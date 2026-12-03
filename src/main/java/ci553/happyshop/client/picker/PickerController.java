package ci553.happyshop.client.picker;

public class PickerController {
    public PickerModel pickerModel;

    // Handles the action of picking the next order to the PickerModel
    public void doPickNextOrder()  {
        pickerModel.doPickNextOrder();
    }
    // Handles the action of marking the current order as collected to the PickerModel
    public void doCollected()  {
        pickerModel.doCollected();
    }
}
