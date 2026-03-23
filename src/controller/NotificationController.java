package controller;

import model.Notification;

public class NotificationController {

    public void envoyerNotification(Notification n) {
        n.envoyer();
    }

}