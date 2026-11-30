package com.controllers;

import com.model.RecommendedRequest;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Request cards 
 */
public class RequestCards {

    /**
     * @param found the request and its drive time
     * @param onPreview what happens when Preview request button is clicked
     * @return the card
     */

    public static VBox buildCard(RecommendedRequest found, Runnable onPreview) {
        Label tag = new Label(found.isRecommended() ? "Matches your skill" : "Open request");
        tag.getStyleClass().add("tag");

        Label name = new Label(RequestInfo.title(found.getRequest().getCategory()));
        name.getStyleClass().add("card-title");

        int people = found.getRequest().getHouseholdSize();
        Label first = new Label(RequestInfo.join(
                people + (people == 1 ? " person" : " people"),
                "ZIP " + RequestInfo.zip(found.getRequest())));
        first.getStyleClass().add("subtitle");

        Label second = new Label(RequestInfo.join(
                RequestInfo.drive(found.getDrivingMinutes()),
                RequestInfo.urgency(found.getRequest())));
        second.getStyleClass().add("subtitle");

        Button preview = new Button("Preview request");
        preview.getStyleClass().add("secondary-button");
        preview.setOnAction(event -> onPreview.run());

        VBox card = new VBox(tag, name, first, second, preview);
        card.getStyleClass().add("card");
        return card;
    }

    /**
     * @param message the message
     * @return the card
     */
    public static VBox messageCard(String message) {
        Label text = new Label(message);
        text.getStyleClass().add("subtitle");
        text.setWrapText(true);
        VBox card = new VBox(text);
        card.getStyleClass().add("card");
        return card;
    }
}
