package com.controllers;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.hurricane.App;
import com.location.Coordinates;
import com.location.MapTools;
import com.model.HurricaneDirectory;
import com.model.ReliefApplication;
import com.model.Shelter;
import com.model.ShelterDirectory;
import com.model.ShelterStatus;
import com.model.User;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * An interactive street map of shelters
 *
 * Shelter locations come from the shelter data. Shelters without saved coordinates
 * are looked up with the map API key and saved back to shelters.json
 * 
 */
public class ShelterMap extends Region {

    private static final int TILE_SIZE = 256;
    private static final int MIN_ZOOM = 9;
    private static final int MAX_ZOOM = 17;
    /** Charleston, SC: used until the user's own location is found. */
    private static final double DEFAULT_LAT = 32.7765;
    private static final double DEFAULT_LON = -79.9311;
    private static final String TILE_URL =
            System.getProperty("map.tiles", "https://tile.openstreetmap.org/{z}/{x}/{y}.png");

    

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).followRedirects(HttpClient.Redirect.NORMAL).build();
    private static final ExecutorService LOADER = Executors.newFixedThreadPool(2, task -> {
        Thread thread = new Thread(task, "map-tiles");
        thread.setDaemon(true);
        return thread;
    });
    private static final Map<String, Image> TILES = new HashMap<>();
    private static final Set<String> LOADING = new HashSet<>();
    private static final Set<String> FAILED = new HashSet<>();
    /** Locations of user addresses already looked up*/
    private static final Map<String, Coordinates> PLACES = new HashMap<>();

    private final Pane tileLayer = new Pane();
    private final Pane pinLayer = new Pane();
    private final VBox infoCard = new VBox(6);
    private final ArrayList<Pin> pins = new ArrayList<>();

    private double centerLat = DEFAULT_LAT;
    private double centerLon = DEFAULT_LON;
    private int zoom = 12;
    private double dragX;
    private double dragY;
    private boolean dragged;

   
    private static class Pin {
        final double lat;
        final double lon;
        final Node node;

        Pin(double lat, double lon, Node node) {
            this.lat = lat;
            this.lon = lon;
            this.node = node;
        }
    }

    /**
     * Creates the map
     *
     * @param user 
     * @param startZoom how far in to start
     */
    public ShelterMap(User user, int startZoom) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, startZoom));
        setMinHeight(150);
        getStyleClass().add("shelter-map");
        setStyle("-fx-background-color: #E7EEF2;");

        Rectangle clip = new Rectangle();
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        pinLayer.setPickOnBounds(false);
        getChildren().addAll(tileLayer, pinLayer, zoomButtons(), attribution(), infoCard);
        infoCard.setVisible(false);
        infoCard.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 10 12;"
                + "-fx-effect: dropshadow(gaussian, rgba(20,48,74,0.25), 8, 0, 0, 2);");

        // Drag to move the map
        setCursor(Cursor.OPEN_HAND);
        setOnMousePressed(event -> {
            dragX = event.getX();
            dragY = event.getY();
            dragged = false;
            setCursor(Cursor.CLOSED_HAND);
        });
        setOnMouseDragged(event -> {
            moveBy(dragX - event.getX(), dragY - event.getY());
            dragged = dragged || Math.abs(event.getX() - dragX) + Math.abs(event.getY() - dragY) > 2;
            dragX = event.getX();
            dragY = event.getY();
            event.consume();
        });
        setOnMouseReleased(event -> setCursor(Cursor.OPEN_HAND));
       
        setOnMouseClicked(event -> {
            boolean onCard = false;
            for (Node node = (Node) event.getTarget(); node != null; node = node.getParent()) {
                onCard = onCard || node == infoCard;
            }
            if (!dragged && !onCard) {
                infoCard.setVisible(false);
            }
        });
        
        setOnScroll(event -> {
            if (event.getDeltaY() != 0) {
                zoomBy(event.getDeltaY() > 0 ? 1 : -1);
            }
            event.consume();
        });

        addStormPin();
        loadPins(user);
    }

    
    // Loading data from the backend
    
    /** Looks up the user's and shelters' locations in the background, then adds their pins */
    private void loadPins(User user) {
        ArrayList<Shelter> shelters = new ArrayList<>();
        for (Shelter shelter : ReliefApplication.getInstance().getAllShelters()) {
            if (shelter != null) {
                shelters.add(shelter);
            }
        }
        String home = user == null ? null : user.getHomeAddress();

        Thread worker = new Thread(() -> {
            Coordinates me = null;
            if (home != null && user.getAddress() != null) {
                me = PLACES.get(home);
                if (me == null) {
                    try {
                        me = MapTools.getInstance().getCoordinates(user.getAddress());
                        PLACES.put(home, me);
                    } catch (Exception exception) {
                        me = null;
                    }
                }
            }
            Map<Shelter, Coordinates> found = new HashMap<>();
            boolean lookedUp = false;
            for (Shelter shelter : shelters) {
                boolean saved = shelter.getLatitude() != null && shelter.getLongitude() != null;
                try {
                    Coordinates spot = shelter.getCoordinates();
                    if (spot != null) {
                        found.put(shelter, spot);
                        lookedUp = lookedUp || !saved;
                    }
                } catch (Exception exception) {
                    // No address or the map service is unavailable: leave this shelter off the map
                }
            }
            if (lookedUp) {
                ShelterDirectory.getInstance().save();
            }
            Coordinates you = me;
            Platform.runLater(() -> showPins(you, found));
        }, "map-locations");
        worker.setDaemon(true);
        worker.start();
    }
    

    private void showPins(Coordinates you, Map<Shelter, Coordinates> shelters) {
        for (Map.Entry<Shelter, Coordinates> entry : shelters.entrySet()) {
            addShelterPin(entry.getKey(), entry.getValue());
        }
        if (you != null) {
            Circle dot = new Circle(7, Color.web("#2563EB"));
            dot.setStroke(Color.WHITE);
            dot.setStrokeWidth(3);
            Label label = pinLabel("You");
            VBox pin = new VBox(1, label, dot);
            pin.setAlignment(Pos.BOTTOM_CENTER);
            pin.setMouseTransparent(true);
            addPin(you.getLatitude(), you.getLongitude(), pin);
            centerLat = you.getLatitude();
            centerLon = you.getLongitude();
        }
        requestLayout();
    }

    private void addShelterPin(Shelter shelter, Coordinates spot) {
        Color color = shelter.getStatus() == ShelterStatus.OPEN ? Color.web("#0B7F79")
                : shelter.getStatus() == ShelterStatus.FULL ? Color.web("#D97706") : Color.web("#8A9AA8");
        Circle dot = new Circle(9, color);
        dot.setStroke(Color.WHITE);
        dot.setStrokeWidth(2.5);
        dot.setCursor(Cursor.HAND);
        dot.setOnMouseClicked(event -> {
            showInfo(shelter);
            event.consume();
        });
        dot.setOnMousePressed(event -> event.consume());
        addPin(spot.getLatitude(), spot.getLongitude(), dot);
    }

    /** Shows the storm on the map if the hurricane file has its location. */
    private void addStormPin() {
        HurricaneDirectory storm = HurricaneDirectory.getInstance();
        if (storm.getLatitude() == null || storm.getLongitude() == null) {
            return;
        }
        Circle eye = new Circle(9, Color.web("#C2410C"));
        eye.setStroke(Color.WHITE);
        eye.setStrokeWidth(2.5);
        String name = storm.getName() == null || storm.getName().isEmpty() ? "STORM"
                : storm.getName().toUpperCase(java.util.Locale.US);
        VBox pin = new VBox(1, pinLabel(name), eye);
        pin.setAlignment(Pos.BOTTOM_CENTER);
        pin.setMouseTransparent(true);
        addPin(storm.getLatitude(), storm.getLongitude(), pin);
    }

    private Label pinLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-background-color: white; -fx-background-radius: 6; -fx-padding: 1 5;"
                + "-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: #14304A;");
        return label;
    }

    private void addPin(double lat, double lon, Node node) {
        pins.add(new Pin(lat, lon, node));
        pinLayer.getChildren().add(node);
    }

    /** The small card shown after clicking a shelter pin. */
    private void showInfo(Shelter shelter) {
        Label name = new Label(shelter.getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #14304A;");
        name.setWrapText(true);
        String status = shelter.getStatus() == ShelterStatus.OPEN ? "Open"
                : shelter.getStatus() == ShelterStatus.FULL ? "Full" : "Closed";
        Label detail = new Label(status + " · " + shelter.getRemainingCapacity() + " of "
                + shelter.getCapacity() + " spaces" + (shelter.acceptsDogs() ? " · Dogs allowed" : ""));
        detail.setStyle("-fx-font-size: 11px; -fx-text-fill: #5F6F7F;");
        detail.setWrapText(true);

        Button view = new Button("View shelter");
        view.setStyle("-fx-background-color: #0B7F79; -fx-text-fill: white; -fx-font-weight: bold;"
                + "-fx-font-size: 11px; -fx-background-radius: 8; -fx-padding: 5 10; -fx-cursor: hand;");
        view.setOnAction(event -> {
            ShelterListController.selectShelter(shelter.getResourceId());
            try {
                App.setRoot("shelter_detail");
            } catch (java.io.IOException exception) {
                infoCard.setVisible(false);
            }
        });
        Button close = new Button("✕");
        close.setStyle("-fx-background-color: transparent; -fx-text-fill: #5F6F7F; -fx-padding: 0 2; -fx-cursor: hand;");
        close.setOnAction(event -> infoCard.setVisible(false));

        Region gap = new Region();
        HBox.setHgrow(gap, javafx.scene.layout.Priority.ALWAYS);
        HBox top = new HBox(name, gap, close);
        infoCard.getChildren().setAll(top, detail, view);
        infoCard.setVisible(true);
        requestLayout();
    }

    // Moving and zooming
    

    private VBox zoomButtons() {
        Button in = zoomButton("+", 1);
        Button out = zoomButton("−", -1);
        VBox box = new VBox(4, in, out);
        box.setId("zoomButtons");
        return box;
    }

    private Button zoomButton(String text, int change) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: white; -fx-text-fill: #14304A; -fx-font-size: 15px;"
                + "-fx-font-weight: bold; -fx-background-radius: 8; -fx-min-width: 30; -fx-min-height: 30;"
                + "-fx-padding: 0; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(20,48,74,0.2), 4, 0, 0, 1);");
        button.setOnAction(event -> zoomBy(change));
        button.setOnMousePressed(event -> event.consume());
        return button;
    }

    private Label attribution() {
        Label label = new Label("© OpenStreetMap contributors");
        label.setId("attribution");
        label.setStyle("-fx-background-color: rgba(255,255,255,0.8); -fx-font-size: 9px;"
                + "-fx-text-fill: #46586A; -fx-padding: 1 4;");
        label.setMouseTransparent(true);
        return label;
    }

    private void zoomBy(int change) {
        zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + change));
        requestLayout();
    }

    private void moveBy(double dx, double dy) {
        double x = lonToX(centerLon, zoom) + dx;
        double y = latToY(centerLat, zoom) + dy;
        centerLon = xToLon(x, zoom);
        centerLat = yToLat(y, zoom);
        requestLayout();
    }

    

    @Override
    protected void layoutChildren() {
        double width = getWidth();
        double height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        double left = lonToX(centerLon, zoom) - width / 2;
        double top = latToY(centerLat, zoom) - height / 2;
        drawTiles(left, top, width, height);

        for (Pin pin : pins) {
            Node node = pin.node;
            node.autosize();
            double x = lonToX(pin.lon, zoom) - left;
            double y = latToY(pin.lat, zoom) - top;
            double w = node.getLayoutBounds().getWidth();
            double h = node.getLayoutBounds().getHeight();
            boolean isDot = node instanceof Circle;
            node.relocate(x - w / 2, isDot ? y - h / 2 : y - h + 9);
        }

        for (Node child : getChildren()) {
            if ("zoomButtons".equals(child.getId())) {
                child.autosize();
                child.relocate(width - child.getLayoutBounds().getWidth() - 8, 8);
            } else if ("attribution".equals(child.getId())) {
                child.autosize();
                child.relocate(width - child.getLayoutBounds().getWidth(), height - child.getLayoutBounds().getHeight());
            }
        }
        if (infoCard.isVisible()) {
            double cardWidth = Math.min(240, width - 60);
            infoCard.resize(cardWidth, infoCard.prefHeight(cardWidth));
            infoCard.relocate(8, height - infoCard.getHeight() - 18);
        }
        tileLayer.resize(width, height);
        pinLayer.resize(width, height);
    }

    private void drawTiles(double left, double top, double width, double height) {
        tileLayer.getChildren().clear();
        int count = 1 << zoom;
        int firstX = (int) Math.floor(left / TILE_SIZE);
        int lastX = (int) Math.floor((left + width) / TILE_SIZE);
        int firstY = Math.max(0, (int) Math.floor(top / TILE_SIZE));
        int lastY = Math.min(count - 1, (int) Math.floor((top + height) / TILE_SIZE));
        for (int tx = firstX; tx <= lastX; tx++) {
            for (int ty = firstY; ty <= lastY; ty++) {
                double x = tx * TILE_SIZE - left;
                double y = ty * TILE_SIZE - top;
                String key = zoom + "/" + Math.floorMod(tx, count) + "/" + ty;
                Image image = TILES.get(key);
                if (image != null) {
                    ImageView view = new ImageView(image);
                    view.relocate(x, y);
                    tileLayer.getChildren().add(view);
                } else {
                    // Plain grid square while the street image loads
                    Rectangle square = new Rectangle(TILE_SIZE, TILE_SIZE, Color.web("#E7EEF2"));
                    square.setStroke(Color.web("#D3DEE5"));
                    square.relocate(x, y);
                    tileLayer.getChildren().add(square);
                    loadTile(key);
                }
            }
        }
    }

    /** Downloads one street image in the background, then redraws the map */
    private void loadTile(String key) {
        synchronized (TILES) {
            if (LOADING.contains(key) || FAILED.contains(key)) {
                return;
            }
            LOADING.add(key);
        }
        String[] parts = key.split("/");
        String url = TILE_URL.replace("{z}", parts[0]).replace("{x}", parts[1]).replace("{y}", parts[2]);
        LOADER.submit(() -> {
            Image image = null;
            try {
        
                HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                        .header("User-Agent", "BasementCodersHurricaneTracker")
                        .timeout(Duration.ofSeconds(8)).build();
                HttpResponse<byte[]> response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
                if (response.statusCode() == 200) {
                    image = new Image(new ByteArrayInputStream(response.body()));
                }
            } catch (Exception exception) {
                image = null;
            }
            Image result = image;
            synchronized (TILES) {
                LOADING.remove(key);
                if (result == null || result.isError()) {
                    FAILED.add(key);
                } else {
                    TILES.put(key, result);
                }
            }
            if (result != null && !result.isError()) {
                Platform.runLater(this::requestLayout);
            }
        });
    }

    
    private static double lonToX(double lon, int z) {
        return (lon + 180) / 360 * TILE_SIZE * (1 << z);
    }

    private static double latToY(double lat, int z) {
        double rad = Math.toRadians(lat);
        return (1 - Math.log(Math.tan(rad) + 1 / Math.cos(rad)) / Math.PI) / 2 * TILE_SIZE * (1 << z);
    }

    private static double xToLon(double x, int z) {
        return x / (TILE_SIZE * (1 << z)) * 360 - 180;
    }

    private static double yToLat(double y, int z) {
        double n = Math.PI - 2 * Math.PI * y / (TILE_SIZE * (1 << z));
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }

    @Override
    protected double computePrefHeight(double width) {
        return 232;
    }

    /** Places the map inside a container from a screen file */
    public static ShelterMap installIn(Pane container, User user, int startZoom) {
        ShelterMap map = new ShelterMap(user, startZoom);
        container.getChildren().setAll(map);
        container.setPadding(Insets.EMPTY);
        return map;
    }
}
